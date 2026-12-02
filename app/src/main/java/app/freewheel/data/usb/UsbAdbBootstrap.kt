package app.freewheel.data.usb

import android.content.Context
import android.content.pm.PackageManager
import android.hardware.usb.UsbConstants
import android.hardware.usb.UsbDevice
import android.hardware.usb.UsbDeviceConnection
import android.hardware.usb.UsbEndpoint
import android.hardware.usb.UsbManager
import android.os.Build
import android.util.Base64
import app.freewheel.data.UsbStage
import com.flyfishxu.kadb.cert.KadbCert
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.ByteArrayInputStream
import java.io.IOException
import java.math.BigInteger
import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.security.KeyFactory
import java.security.PrivateKey
import java.security.Signature
import java.security.cert.CertificateFactory
import java.security.interfaces.RSAPrivateCrtKey
import java.security.interfaces.RSAPublicKey
import java.security.spec.PKCS8EncodedKeySpec
import java.security.spec.RSAPublicKeySpec

class UsbBootstrapException(message: String, val code: String = "USB") : IOException(message)

/**
 * The one-time cable step, done from the phone.
 *
 * Older tablets have no wireless-debugging pairing screen, so `adb tcpip` is the only
 * way in. kadb keeps its USB transport internal (`UsbPacketChannel`, `createWithTransport`),
 * so this speaks the small part of the protocol that step needs — CNXN, AUTH, OPEN
 * `tcpip:` — over the phone's USB host controller. It deliberately signs with kadb's
 * own key via [KadbCert], so the bike approves this phone once and the later Wi-Fi
 * connection is the same identity, with no second prompt.
 *
 * It does nothing else over the cable: no shell, no install, no file access.
 */
class UsbAdbBootstrap(private val context: Context) {

    fun hasHostSupport(): Boolean =
        context.packageManager.hasSystemFeature(PackageManager.FEATURE_USB_HOST)

    /**
     * What Android will admit about the cable, for the two failures that look identical
     * from the outside: nothing plugged in at all (a charge-only cable), or something
     * plugged in that is not offering debugging (the switch on the bike).
     *
     * Blank means the list is empty — the phone is not even seeing a device.
     */
    fun describeAttached(manager: UsbManager): String {
        val devices = manager.deviceList.values
        if (devices.isEmpty()) return ""
        return devices.joinToString("; ") { device ->
            val interfaces = (0 until device.interfaceCount).joinToString(",") { index ->
                val candidate = device.getInterface(index)
                String.format(
                    "%02x/%02x/%02x",
                    candidate.interfaceClass,
                    candidate.interfaceSubclass,
                    candidate.interfaceProtocol
                )
            }
            String.format(
                "%04x:%04x [%s]",
                device.vendorId,
                device.productId,
                interfaces.ifBlank { "no interfaces" }
            )
        }
    }

    /** The ADB interface is class 0xFF, subclass 0x42, protocol 0x01. */
    fun findDevice(manager: UsbManager): UsbDevice? =
        manager.deviceList.values.firstOrNull { device ->
            (0 until device.interfaceCount).any { index ->
                val candidate = device.getInterface(index)
                candidate.interfaceClass == 0xFF &&
                    candidate.interfaceSubclass == 0x42 &&
                    candidate.interfaceProtocol == 0x01
            }
        }

    suspend fun enableWifiMode(
        manager: UsbManager,
        device: UsbDevice,
        onStage: (UsbStage) -> Unit
    ) = withContext(Dispatchers.IO) {
        onStage(UsbStage.CONNECTING)

        val index = (0 until device.interfaceCount).firstOrNull { position ->
            val candidate = device.getInterface(position)
            candidate.interfaceClass == 0xFF &&
                candidate.interfaceSubclass == 0x42 &&
                candidate.interfaceProtocol == 0x01
        } ?: throw UsbBootstrapException(
            "This device does not offer Android debugging over USB. Check that USB debugging is switched on, on the bike.",
            "USB_IFACE"
        )

        val connection = manager.openDevice(device)
            ?: throw UsbBootstrapException(
                "Android would not open the cable. Unplug it, plug it back in, and try again.",
                "USB_OPEN"
            )

        val usbInterface = device.getInterface(index)
        if (!connection.claimInterface(usbInterface, true)) {
            connection.close()
            throw UsbBootstrapException(
                "Another app is using the bike's USB connection. Close it and try again.",
                "USB_CLAIM"
            )
        }

        var input: UsbEndpoint? = null
        var output: UsbEndpoint? = null
        for (position in 0 until usbInterface.endpointCount) {
            val endpoint = usbInterface.getEndpoint(position)
            if (endpoint.type != UsbConstants.USB_ENDPOINT_XFER_BULK) continue
            if (endpoint.direction == UsbConstants.USB_DIR_IN) input = endpoint else output = endpoint
        }

        try {
            if (input == null || output == null) {
                throw UsbBootstrapException(
                    "The bike's USB debugging connection has no data channel. Try another USB-C to micro-B cable.",
                    "USB_ENDPOINTS"
                )
            }
            AdbUsbSession(connection, input, output).run(onStage)
        } finally {
            runCatching { connection.releaseInterface(usbInterface) }
            runCatching { connection.close() }
        }
    }
}

/** One CNXN/AUTH handshake, then a single OPEN of `tcpip:5555`, then the link dies. */
private class AdbUsbSession(
    private val connection: UsbDeviceConnection,
    private val input: UsbEndpoint,
    private val output: UsbEndpoint
) {
    private val inputPacket = input.maxPacketSize.coerceAtLeast(64)
    private val outputPacket = output.maxPacketSize.coerceAtLeast(64)
    private var maxPayload = AdbWire.MAX_DATA

    fun run(onStage: (UsbStage) -> Unit) {
        handshake(onStage)
        onStage(UsbStage.ENABLING_TCP)
        enableTcpip()
    }

    private fun handshake(onStage: (UsbStage) -> Unit) {
        val identity = identity()
        writeFrame(AdbWire.CMD_CNXN, AdbWire.VERSION, AdbWire.MAX_DATA, "host::\u0000".toByteArray())

        var stale = 0
        var signed = false
        var published = false
        while (true) {
            // The bike may be showing "Allow USB debugging?" and waiting for a human.
            val frame = readFrame(if (published) 60_000 else 8_000)
            when (frame.command) {
                AdbWire.CMD_CNXN -> {
                    maxPayload = frame.arg1.takeIf { it > 0 }?.coerceAtMost(AdbWire.MAX_DATA) ?: 4096
                    return
                }

                AdbWire.CMD_AUTH -> {
                    when {
                        frame.arg0 != AdbWire.AUTH_TOKEN -> throw UsbBootstrapException(
                            "The bike asked for an approval Freewheel does not recognise (${frame.arg0}).",
                            "AUTH_MODE"
                        )
                        !signed -> {
                            writeFrame(AdbWire.CMD_AUTH, AdbWire.AUTH_SIGNATURE, 0, sign(identity.privateKey, frame.payload))
                            signed = true
                        }
                        !published -> {
                            onStage(UsbStage.WAITING_FOR_APPROVAL)
                            writeFrame(AdbWire.CMD_AUTH, AdbWire.AUTH_PUBLIC_KEY, 0, identity.publicKey)
                            published = true
                        }
                        else -> throw UsbBootstrapException(
                            "The bike did not accept this phone's key. On the bike, check the “Allow USB debugging?” dialog and tap Allow with “Always allow” ticked.",
                            "AUTH_REFUSED"
                        )
                    }
                }

                AdbWire.CMD_STLS -> throw UsbBootstrapException(
                    "This bike wants a TLS handshake that is not used on a cable. Unplug, then try again.",
                    "TLS"
                )

                // A reclaimed USB interface can replay old stream replies.
                else -> if (++stale > 64) {
                    throw UsbBootstrapException(
                        "The bike sent an unexpected message (0x${frame.command.toString(16)}). Unplug the cable and try again.",
                        "PROTOCOL"
                    )
                }
            }
        }
    }

    private fun enableTcpip() {
        val localId = 1
        writeFrame(AdbWire.CMD_OPEN, localId, 0, "tcpip:5555\u0000".toByteArray())

        var opened = false
        val deadline = System.currentTimeMillis() + 20_000
        while (System.currentTimeMillis() < deadline) {
            val frame = try {
                readFrame(8_000)
            } catch (error: UsbBootstrapException) {
                // Switching to TCP mode restarts adbd and drops the USB link. Once the
                // request was accepted, that disconnect is the success signal.
                if (opened) return
                throw error
            }

            when (frame.command) {
                AdbWire.CMD_OKAY -> opened = true
                AdbWire.CMD_WRTE -> {
                    if (opened) {
                        runCatching { writeFrame(AdbWire.CMD_OKAY, frame.arg1, frame.arg0, ByteArray(0)) }
                        return
                    }
                }
                AdbWire.CMD_CLSE -> {
                    if (opened) return
                    throw UsbBootstrapException(
                        "The bike closed the request before switching to Wi-Fi mode. Wake its screen and try again.",
                        "TCP_CLOSED"
                    )
                }
                else -> Unit
            }
        }

        if (!opened) {
            throw UsbBootstrapException(
                "The bike did not answer the Wi-Fi mode request. Wake its screen and try again.",
                "TCP_TIMEOUT"
            )
        }
    }

    // --- wire plumbing ---------------------------------------------------------

    private class Frame(
        val command: Int,
        val arg0: Int,
        val arg1: Int,
        val payload: ByteArray
    )

    private fun writeFrame(command: Int, arg0: Int, arg1: Int, payload: ByteArray) {
        send(AdbWire.header(command, arg0, arg1, payload.size))
        if (payload.isNotEmpty()) send(payload)
    }

    private fun send(bytes: ByteArray) {
        var offset = 0
        while (offset < bytes.size) {
            val length = minOf(CHUNK, bytes.size - offset)
            val sent = connection.bulkTransfer(output, bytes, offset, length, 5_000)
            if (sent != length) {
                throw UsbBootstrapException(
                    "The cable stopped mid-write. Try another USB-C to micro-B data cable.",
                    "USB_WRITE"
                )
            }
            offset += length
        }
        // A transfer that ends exactly on a packet boundary needs a zero-length packet
        // so the bike knows the message is complete.
        if (bytes.isNotEmpty() && bytes.size % outputPacket == 0) {
            runCatching { connection.bulkTransfer(output, ByteArray(0), 0, 0, 5_000) }
        }
    }

    private fun readFrame(timeoutMs: Int): Frame {
        val headerBuffer = ByteArray(maxOf(AdbWire.HEADER, inputPacket))
        val count = connection.bulkTransfer(input, headerBuffer, headerBuffer.size, timeoutMs)
        if (count < AdbWire.HEADER) {
            throw UsbBootstrapException(
                "The bike stopped answering over the cable. Unplug it and try again.",
                "USB_READ"
            )
        }

        val header = headerBuffer.copyOf(AdbWire.HEADER)
        if (!AdbWire.isSane(header)) {
            throw UsbBootstrapException("The cable returned garbled data. Try another cable.", "PROTOCOL")
        }

        val length = AdbWire.dataLength(header)
        if (length < 0 || length > maxPayload) {
            throw UsbBootstrapException("The bike sent a packet of the wrong size ($length).", "PROTOCOL")
        }

        val payload = ByteArray(length)
        var offset = 0
        while (offset < length) {
            val remaining = length - offset
            // adbd sends no zero-length packet after an aligned payload, so never ask
            // for more than the rounded-up remainder.
            val want = minOf(CHUNK, roundUp(remaining, inputPacket))
            val chunk = ByteArray(want)
            val read = connection.bulkTransfer(input, chunk, want, timeoutMs)
            if (read <= 0 || read > remaining) {
                throw UsbBootstrapException(
                    "The cable dropped while reading from the bike.",
                    "USB_READ"
                )
            }
            chunk.copyInto(payload, offset, 0, read)
            offset += read
        }

        return Frame(AdbWire.command(header), AdbWire.arg0(header), AdbWire.arg1(header), payload)
    }

    private fun roundUp(size: Int, packet: Int): Int = ((size + packet - 1) / packet) * packet

    // --- identity --------------------------------------------------------------

    private class Identity(val privateKey: PrivateKey, val publicKey: ByteArray)

    /**
     * The key has to be the one the Wi-Fi connection uses, or the bike shows the
     * approval dialog a second time. [KadbCert] owns it; ask it rather than generating
     * a new pair here.
     */
    private fun identity(): Identity {
        val snapshot = runCatching { KadbCert.ensureReady() }.getOrElse {
            throw UsbBootstrapException(
                "Freewheel could not prepare its ADB key. Restart the app and try again.",
                "KEY"
            )
        }

        val privateKey = runCatching {
            val der = pemBody(snapshot.privateKeyPem)
            KeyFactory.getInstance("RSA").generatePrivate(PKCS8EncodedKeySpec(der))
        }.getOrElse {
            throw UsbBootstrapException(
                "Freewheel's ADB key could not be read. Restart the app and try again.",
                "KEY"
            )
        }

        val publicKey = runCatching {
            val der = pemBody(snapshot.certificatePem)
            val certificate = CertificateFactory.getInstance("X.509")
                .generateCertificate(ByteArrayInputStream(der))
            certificate.publicKey as RSAPublicKey
        }.getOrNull() ?: when (privateKey) {
            is RSAPrivateCrtKey -> KeyFactory.getInstance("RSA").generatePublic(
                RSAPublicKeySpec(privateKey.modulus, privateKey.publicExponent)
            ) as RSAPublicKey
            else -> throw UsbBootstrapException(
                "Freewheel's ADB key is not an RSA key, which the bike requires.",
                "KEY"
            )
        }

        val name = "freewheel@${Build.MODEL.take(24).ifBlank { "phone" }}"
        val encoded = runCatching { encodePublicKeyWithName(publicKey, name) }.getOrElse {
            throw UsbBootstrapException(
                "Freewheel could not encode its ADB key for the bike.",
                "KEY"
            )
        }
        return Identity(privateKey, encoded)
    }

    private fun pemBody(pem: ByteArray): ByteArray {
        val body = String(pem, Charsets.US_ASCII)
            .lineSequence()
            .filterNot { it.trim().startsWith("-----") }
            .joinToString("")
        return Base64.decode(body, Base64.DEFAULT)
    }

    /**
     * Android's `RSAPublicKey` struct, base64'd and followed by " name\0": the exact
     * shape adbd expects in an AUTH(3) payload. The struct is fixed at 2048 bits:
     *
     *   modulus_size_words, n0inv, modulus[256] (little-endian), rr[256], exponent
     */
    private fun encodePublicKeyWithName(key: RSAPublicKey, name: String): ByteArray {
        val modulusSize = 256
        val r32 = BigInteger.ZERO.setBit(32)
        var n0inv = key.modulus.mod(r32).modInverse(r32)
        n0inv = r32.subtract(n0inv)
        val rr = BigInteger.ZERO.setBit(modulusSize * 8)
            .modPow(BigInteger.valueOf(2), key.modulus)

        val struct = ByteBuffer.allocate(8 + modulusSize + modulusSize + 4)
            .order(ByteOrder.LITTLE_ENDIAN)
        struct.putInt(modulusSize / 4)
        struct.putInt(n0inv.toInt())
        struct.put(littleEndianPadded(modulusSize, key.modulus))
        struct.put(littleEndianPadded(modulusSize, rr))
        struct.putInt(key.publicExponent.toInt())

        val base64 = Base64.encodeToString(struct.array(), Base64.NO_WRAP)
        return "$base64 $name\u0000".toByteArray(Charsets.UTF_8)
    }

    private fun littleEndianPadded(size: Int, value: BigInteger): ByteArray {
        val bigEndian = value.toByteArray()
        val out = ByteArray(size)
        var index = 0
        while (index < bigEndian.size && index < size) {
            out[index] = bigEndian[bigEndian.size - 1 - index]
            index += 1
        }
        return out
    }

    /** RSA PKCS#1 v1.5 over the bike's 20-byte token, which it treats as a SHA-1 digest. */
    private fun sign(key: PrivateKey, token: ByteArray): ByteArray = runCatching {
        val signature = Signature.getInstance("NONEwithRSA")
        signature.initSign(key)
        signature.update(SHA1_DIGEST_INFO)
        signature.update(token)
        signature.sign()
    }.getOrElse {
        throw UsbBootstrapException("This phone could not sign the bike's challenge.", "SIGN")
    }

    private companion object {
        const val CHUNK = 16 * 1024

        /** DER prefix for SHA-1, prepended because the token is already the digest. */
        val SHA1_DIGEST_INFO = byteArrayOf(
            0x30, 0x21, 0x30, 0x09, 0x06, 0x05, 0x2b, 0x0e, 0x03, 0x02, 0x1a, 0x05, 0x00, 0x04, 0x14
        )
    }
}
