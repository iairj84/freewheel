package app.pelobreak.data.usb

import java.nio.ByteBuffer
import java.nio.ByteOrder

/**
 * ADB's wire format, as adbd expects it on a cable: every message is a 24-byte
 * little-endian header followed by `data_length` bytes of payload.
 *
 * Header: command, arg0, arg1, data_length, data_check, magic — where magic is the
 * command with every bit flipped, which is how a receiver spots a broken stream.
 */
internal object AdbWire {
    const val HEADER = 24

    /** Protocol version that means "checksums are optional"; we send zero. */
    const val VERSION = 0x01000001
    const val MAX_DATA = 256 * 1024

    const val CMD_CNXN = 0x4e584e43
    const val CMD_AUTH = 0x48545541
    const val CMD_OPEN = 0x4e45504f
    const val CMD_OKAY = 0x59414b4f
    const val CMD_WRTE = 0x45545257
    const val CMD_CLSE = 0x45534c43
    const val CMD_STLS = 0x534c5453

    const val AUTH_TOKEN = 1
    const val AUTH_SIGNATURE = 2
    const val AUTH_PUBLIC_KEY = 3

    fun header(command: Int, arg0: Int, arg1: Int, dataLength: Int, checksum: Int = 0): ByteArray {
        val buffer = ByteBuffer.allocate(HEADER).order(ByteOrder.LITTLE_ENDIAN)
        buffer.putInt(command)
        buffer.putInt(arg0)
        buffer.putInt(arg1)
        buffer.putInt(dataLength)
        buffer.putInt(checksum)
        buffer.putInt(command.inv())
        return buffer.array()
    }

    fun command(header: ByteArray): Int = buffer(header).getInt(0)

    fun arg0(header: ByteArray): Int = buffer(header).getInt(4)

    fun arg1(header: ByteArray): Int = buffer(header).getInt(8)

    fun dataLength(header: ByteArray): Int = buffer(header).getInt(12)

    /** True when the magic field is the command with its bits flipped. */
    fun isSane(header: ByteArray): Boolean =
        buffer(header).getInt(20) == command(header).inv()

    private fun buffer(header: ByteArray): ByteBuffer =
        ByteBuffer.wrap(header).order(ByteOrder.LITTLE_ENDIAN)
}
