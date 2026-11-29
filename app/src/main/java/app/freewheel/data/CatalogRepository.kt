package app.freewheel.data

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.io.File
import java.io.FileOutputStream
import java.io.IOException
import java.net.HttpURLConnection
import java.net.URL

class CatalogRepository {

    private val resolved = mutableMapOf<String, ResolvedApp>()

    suspend fun resolve(app: CatalogApp): ResolvedApp = withContext(Dispatchers.IO) {
        resolved[app.id]?.let { return@withContext it }

        if (app.pinnedUrl != null) {
            return@withContext ResolvedApp(
                app = app,
                version = app.versionApi?.let { versionFromApi(it) }
                    ?: app.pinnedVersion
                    ?: "latest",
                downloadUrl = app.pinnedUrl,
                sizeBytes = null
            ).also { resolved[app.id] = it }
        }

        val repo = app.repo
        if (repo != null) {
            try {
                val connection = open("https://api.github.com/repos/$repo/releases/latest")
                connection.setRequestProperty("Accept", "application/vnd.github+json")
                val body = connection.inputStream.bufferedReader().use { it.readText() }
                connection.disconnect()

                val json = JSONObject(body)
                val tag = json.optString("tag_name", app.fallbackVersion ?: "latest")
                val assets = json.optJSONArray("assets")
                val matcher = Regex(app.assetPattern ?: ".*")

                if (assets != null) {
                    for (index in 0 until assets.length()) {
                        val asset = assets.getJSONObject(index)
                        val name = asset.optString("name")
                        if (!matcher.matches(name) || name.contains("apksigner", true)) continue
                        val result = ResolvedApp(
                            app = app,
                            version = tag,
                            downloadUrl = asset.getString("browser_download_url"),
                            sizeBytes = asset.optLong("size").takeIf { it > 0 }
                        )
                        resolved[app.id] = result
                        return@withContext result
                    }
                }
                throw IOException("No matching APK in $tag")
            } catch (_: Throwable) {
                // Fall through to the pinned build below.
            }
        }

        val fallback = app.fallbackUrl
            ?: throw IOException("Could not find a download for ${app.name}")
        ResolvedApp(
            app = app,
            version = app.fallbackVersion ?: "latest",
            downloadUrl = fallback,
            sizeBytes = null
        ).also { resolved[app.id] = it }
    }

    suspend fun download(
        app: ResolvedApp,
        directory: File,
        onProgress: (Float) -> Unit
    ): File = withContext(Dispatchers.IO) {
        directory.mkdirs()
        val safeVersion = app.version.replace(Regex("[^A-Za-z0-9._-]"), "_")
        val destination = File(directory, "${app.app.id}-$safeVersion.apk")
        if (destination.length() > 1_000_000) {
            onProgress(1f)
            return@withContext destination
        }

        val temp = File(directory, "${destination.name}.part")
        val connection = open(app.downloadUrl)
        connection.connectTimeout = 20_000
        connection.readTimeout = 120_000
        val total = connection.contentLengthLong
        if (connection.responseCode !in 200..299) {
            connection.disconnect()
            throw IOException("Download failed with HTTP ${connection.responseCode}")
        }

        var received = 0L
        var lastPercent = -1
        try {
            connection.inputStream.use { input ->
                FileOutputStream(temp).use { output ->
                    val buffer = ByteArray(64 * 1024)
                    while (true) {
                        val read = input.read(buffer)
                        if (read <= 0) break
                        output.write(buffer, 0, read)
                        received += read
                        if (total > 0) {
                            val percent = ((received * 100) / total).toInt()
                            if (percent != lastPercent) {
                                lastPercent = percent
                                onProgress((received.toFloat() / total).coerceIn(0f, 1f))
                            }
                        }
                    }
                    output.flush()
                }
            }
        } finally {
            connection.disconnect()
        }

        if (destination.exists()) destination.delete()
        if (!temp.renameTo(destination)) {
            temp.copyTo(destination, overwrite = true)
            temp.delete()
        }
        onProgress(1f)
        destination
    }

    /**
     * Some pinned URLs (F-Droid's /F-Droid.apk) always serve the newest build, so a
     * constant version would drift out of date on the card. Ask the package's own
     * metadata which build that is; fall back to the constant if it cannot be read.
     */
    private fun versionFromApi(url: String): String? = runCatching {
        val connection = open(url)
        connection.setRequestProperty("Accept", "application/json")
        val body = try {
            connection.inputStream.bufferedReader().use { it.readText() }
        } finally {
            connection.disconnect()
        }

        val json = JSONObject(body)
        val suggested = json.optInt("suggestedVersionCode", -1)
        val packages = json.optJSONArray("packages") ?: return@runCatching null
        for (index in 0 until packages.length()) {
            val entry = packages.getJSONObject(index)
            if (suggested > 0 && entry.optInt("versionCode", -1) != suggested) continue
            val name = entry.optString("versionName")
            if (name.isNotBlank()) return@runCatching name
        }
        null
    }.getOrNull()

    private fun open(url: String): HttpURLConnection {
        val connection = URL(url).openConnection() as HttpURLConnection
        connection.instanceFollowRedirects = true
        connection.connectTimeout = 15_000
        connection.readTimeout = 45_000
        connection.setRequestProperty("User-Agent", "Freewheel-Android/0.1")
        return connection
    }
}
