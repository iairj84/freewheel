package app.pelobreak.data

import android.content.Context
import android.content.pm.PackageManager
import java.io.File
import java.security.MessageDigest

/**
 * What an .apk says about itself, read from the file rather than trusted from the URL it came
 * from. A download can be mirrored, redirected or swapped, and a package that landed on the
 * bike proves nothing about who signed it. Pinning the name and the certificate is what makes
 * "this is OpenRide" mean something.
 */
object ApkIdentity {

    data class Signer(val packageId: String, val sha256: String?)

    /** Package name and signing-certificate digest, or null when the file is not an app. */
    @Suppress("DEPRECATION")
    fun read(context: Context, file: File): Signer? {
        val info = runCatching {
            context.packageManager.getPackageArchiveInfo(
                file.absolutePath,
                PackageManager.GET_SIGNATURES
            )
        }.getOrNull() ?: return null
        val certificate = info.signatures?.firstOrNull()?.toByteArray()
        val digest = certificate?.let { bytes ->
            MessageDigest.getInstance("SHA-256").digest(bytes)
                .joinToString("") { byte -> "%02x".format(byte) }
        }
        return Signer(info.packageName ?: "", digest)
    }
}
