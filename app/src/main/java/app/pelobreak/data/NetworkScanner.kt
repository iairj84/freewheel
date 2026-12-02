package app.pelobreak.data

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.withContext
import kotlinx.coroutines.sync.Semaphore
import kotlinx.coroutines.sync.withPermit
import java.net.Inet4Address
import java.net.InetSocketAddress
import java.net.NetworkInterface
import java.net.Socket
import java.util.Collections

object NetworkScanner {

    /**
     * Looks for the common adb TCP port on the /24 around this phone.
     * This finds older bikes that were already switched to Wi-Fi debugging.
     */
    suspend fun scan(onFound: (String) -> Unit): List<String> = coroutineScope {
        val local = localIpv4() ?: return@coroutineScope emptyList()
        val prefix = local.substringBeforeLast('.', "")
        if (prefix.isBlank()) return@coroutineScope emptyList()

        val found = Collections.synchronizedList(mutableListOf<String>())
        val gate = Semaphore(48)

        (1..254).map { host ->
            async(Dispatchers.IO) {
                gate.withPermit {
                    val ip = "$prefix.$host"
                    if (adbPortOpen(ip)) {
                        found.add(ip)
                        onFound(ip)
                    }
                }
            }
        }.awaitAll()

        found.sortedBy { it.substringAfterLast('.').toIntOrNull() ?: 0 }
    }

    /**
     * Whether one address answers on the plain network-debugging port. Cheap enough to
     * ask about every address discovery finds, so the no-code route is never missed
     * because the sweep was a little too quick for this Wi-Fi.
     */
    suspend fun classicPortOpen(ip: String): Boolean = withContext(Dispatchers.IO) { adbPortOpen(ip) }

    private fun adbPortOpen(ip: String): Boolean = runCatching {
        Socket().use { socket ->
            socket.connect(InetSocketAddress(ip, 5555), 400)
        }
    }.isSuccess

    private fun localIpv4(): String? {
        val interfaces = NetworkInterface.getNetworkInterfaces() ?: return null
        for (iface in Collections.list(interfaces)) {
            if (!iface.isUp || iface.isLoopback) continue
            for (address in Collections.list(iface.inetAddresses)) {
                if (address is Inet4Address && !address.isLoopbackAddress && !address.isLinkLocalAddress) {
                    return address.hostAddress
                }
            }
        }
        return null
    }
}
