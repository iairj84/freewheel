package app.freewheel.data

import com.flyfishxu.kadb.Kadb
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.IOException

class AdbRepository {

    suspend fun pair(host: String, port: Int, code: String) = withContext(Dispatchers.IO) {
        Kadb.pair(host, port, code)
    }

    suspend fun connect(host: String, port: Int): Kadb = withContext(Dispatchers.IO) {
        val kadb = Kadb.create(
            host = host,
            port = port,
            connectTimeout = 15_000,
            socketTimeout = 30_000
        )
        try {
            val hello = kadb.shell("echo freewheel-ready")
            if (hello.exitCode != 0 || !hello.output.contains("freewheel-ready")) {
                throw IOException("The bike answered, but did not accept this phone.")
            }
            kadb
        } catch (error: Throwable) {
            runCatching { kadb.close() }
            throw error
        }
    }

    /**
     * Asks whatever is behind an adb port who it is. Null means it answered nothing —
     * usually because this phone has not been approved on that device yet, which is not
     * the same answer as "not a Peloton".
     */
    suspend fun probe(host: String, port: Int): DeviceProbe? = withContext(Dispatchers.IO) {
        runCatching {
            val client = Kadb.create(
                host = host,
                port = port,
                connectTimeout = 3_000,
                socketTimeout = 5_000
            )
            try {
                fun prop(name: String): String = client.shell("getprop $name").output.trim()
                val probe = DeviceProbe(
                    model = prop("ro.product.model"),
                    manufacturer = "${prop("ro.product.manufacturer")} ${prop("ro.product.brand")}".trim(),
                    fingerprint = prop("ro.build.fingerprint")
                )
                if (probe.model.isBlank() && probe.fingerprint.isBlank()) null else probe
            } finally {
                runCatching { client.close() }
            }
        }.getOrNull()
    }

    suspend fun inspect(kadb: Kadb, serial: String): BikeInfo = withContext(Dispatchers.IO) {
        fun prop(name: String): String = kadb.shell("getprop $name").output.trim()

        val model = prop("ro.product.model").ifBlank { "Peloton" }
        val android = prop("ro.build.version.release").ifBlank { "Unknown" }
        val sdk = prop("ro.build.version.sdk").toIntOrNull() ?: 0
        val build = prop("ro.build.display.id").ifBlank { "Unknown build" }

        val packages = kadb.shell("pm list packages").output
            .lineSequence()
            .map { it.trim().removePrefix("package:") }
            .filter { it.isNotBlank() }
            .toSet()

        val homeApp = kadb.shell(
            "cmd package resolve-activity --brief -a android.intent.action.MAIN -c android.intent.category.HOME"
        ).output.lineSequence()
            .map { it.trim() }
            .lastOrNull { it.contains("/") }
            ?: "Unknown"

        val dfLine = kadb.shell("df -k /data").output.lineSequence()
            .map { it.trim() }
            .lastOrNull { it.startsWith("/") }

        val parts = dfLine?.split(Regex("\\s+")) ?: emptyList()
        val total = parts.getOrNull(1)?.toLongOrNull()?.let { it / 1024.0 / 1024.0 }
        val used = parts.getOrNull(2)?.toLongOrNull()?.let { it / 1024.0 / 1024.0 }

        BikeInfo(
            model = model,
            androidVersion = android,
            sdk = sdk,
            build = build,
            homeApp = homeApp,
            storageUsedGb = used?.let { Math.round(it * 10) / 10.0 },
            storageTotalGb = total?.let { Math.round(it * 10) / 10.0 },
            installed = packages,
            serial = serial
        )
    }

    suspend fun install(kadb: Kadb, apk: File) = withContext(Dispatchers.IO) {
        kadb.install(apk, "-r", "-g")
    }

    /** Kadb's install() only throws; it never says whether the package is really there. */
    suspend fun isInstalled(kadb: Kadb, packageId: String): Boolean = withContext(Dispatchers.IO) {
        kadb.shell("pm path $packageId").output.contains("package:")
    }

    suspend fun grantOverlay(kadb: Kadb) = withContext(Dispatchers.IO) {
        kadb.shell("appops set com.spop.poverlay SYSTEM_ALERT_WINDOW allow")
    }

    /** Who answers Home right now — the rider may have changed launchers since connecting. */
    suspend fun homeActivity(kadb: Kadb): String = withContext(Dispatchers.IO) {
        kadb.shell(
            "cmd package resolve-activity --brief -a android.intent.action.MAIN -c android.intent.category.HOME"
        ).output.lineSequence()
            .map { it.trim() }
            .lastOrNull { it.contains("/") }
            ?: "Unknown"
    }

    suspend fun disable(kadb: Kadb, packageId: String): Boolean = withContext(Dispatchers.IO) {
        val response = kadb.shell("pm disable-user --user 0 $packageId")
        response.exitCode == 0 &&
            !response.output.contains("Error", true) &&
            !response.output.contains("Exception", true)
    }

    suspend fun enable(kadb: Kadb, packageId: String): Boolean = withContext(Dispatchers.IO) {
        val response = kadb.shell("pm enable $packageId")
        response.exitCode == 0 &&
            !response.output.contains("Error", true) &&
            !response.output.contains("Exception", true)
    }

    suspend fun uninstall(kadb: Kadb, packageId: String) = withContext(Dispatchers.IO) {
        kadb.uninstall(packageId)
    }

    suspend fun launch(kadb: Kadb, packageId: String): Boolean = withContext(Dispatchers.IO) {
        val response = kadb.shell(
            "monkey -p $packageId -c android.intent.category.LAUNCHER 1"
        )
        response.exitCode == 0 &&
            !response.output.contains("No activities found", true) &&
            !response.output.contains("aborted", true)
    }
}
