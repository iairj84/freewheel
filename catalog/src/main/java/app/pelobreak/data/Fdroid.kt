package app.pelobreak.data

import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

/**
 * F-Droid's own metadata: the newest build it publishes for a package, and where that build
 * lives. The per-package endpoint lists every version with its version code, and the
 * repository names each file `<package>_<versionCode>.apk`, so a build can be fetched by
 * number instead of from a URL that was only correct the day it was pinned.
 *
 * Shared by the phone's installer and the bike's home screen, so both hand over the same
 * build and check it against the same pinned certificate.
 */
object Fdroid {

    private const val REPO = "https://f-droid.org/repo"

    data class Release(val versionName: String, val versionCode: Int, val url: String)

    fun latest(apiUrl: String, packageId: String): Release? = runCatching {
        val connection = (URL(apiUrl).openConnection() as HttpURLConnection).apply {
            instanceFollowRedirects = true
            connectTimeout = 10_000
            readTimeout = 20_000
            setRequestProperty("Accept", "application/json")
            setRequestProperty("User-Agent", "PeloBreak-Android")
        }
        val body = try {
            if (connection.responseCode !in 200..299) return@runCatching null
            connection.inputStream.bufferedReader().use { it.readText() }
        } finally {
            connection.disconnect()
        }

        val json = JSONObject(body)
        val suggested = json.optInt("suggestedVersionCode", -1)
        val packages = json.optJSONArray("packages") ?: return@runCatching null

        var best: Release? = null
        var bestCode = -1
        for (index in 0 until packages.length()) {
            val entry = packages.getJSONObject(index)
            val code = entry.optInt("versionCode", -1)
            val name = entry.optString("versionName")
            if (code <= 0 || name.isBlank()) continue
            // F-Droid marks the build it recommends; everything else is history.
            if (suggested > 0 && code != suggested) continue
            if (code > bestCode) {
                bestCode = code
                best = Release(name, code, "$REPO/${packageId}_$code.apk")
            }
        }
        best
    }.getOrNull()
}
