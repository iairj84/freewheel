package app.pelobreak.home

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.pm.PackageInstaller
import android.os.Handler
import android.os.Looper

/**
 * Android's answer to an install the launcher started. Two things come back: its own
 * confirmation screen for the rider to tap, and then whether the bike took the build.
 */
class InstallResult : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        val name = intent.getStringExtra(EXTRA_LABEL).orEmpty().ifBlank { "The app" }
        val status = intent.getIntExtra(PackageInstaller.EXTRA_STATUS, PackageInstaller.STATUS_FAILURE)

        when (status) {
            PackageInstaller.STATUS_PENDING_USER_ACTION -> {
                // Nothing is installed yet: Android hands over the screen that asks the
                // rider to confirm, and only that screen can finish the job.
                @Suppress("DEPRECATION")
                val confirm = intent.getParcelableExtra(Intent.EXTRA_INTENT) as? Intent ?: return
                confirm.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                val opened = runCatching { context.startActivity(confirm) }
                UpdateStatus.message = opened.exceptionOrNull()?.let {
                    "Android would not open its install screen, so $name was not installed."
                }
            }

            PackageInstaller.STATUS_SUCCESS -> {
                UpdateStatus.message = null
                UpdateStatus.finished = true
            }

            else -> {
                UpdateStatus.message = reason(
                    status,
                    intent.getStringExtra(PackageInstaller.EXTRA_STATUS_MESSAGE),
                    name
                )
                UpdateStatus.finished = true
            }
        }

        // The installer's screen closes before this lands, so the launcher is usually
        // already in front of the rider: without this the card would sit on "installing"
        // until the next time Home is opened.
        Handler(Looper.getMainLooper()).post { UpdateStatus.onAnswered?.invoke() }
    }

    private fun reason(status: Int, detail: String?, name: String): String = when (status) {
        PackageInstaller.STATUS_FAILURE_BLOCKED ->
            "$name was not installed: the bike has not allowed this screen to install " +
                "apps. Send PeloBreak Home to the bike again from the phone."
        PackageInstaller.STATUS_FAILURE_CONFLICT ->
            "A copy of $name from somewhere else is on the bike, so this one was left alone."
        PackageInstaller.STATUS_FAILURE_INCOMPATIBLE ->
            "This build of $name does not fit this bike."
        PackageInstaller.STATUS_FAILURE_STORAGE ->
            "The bike ran out of room for $name."
        PackageInstaller.STATUS_FAILURE_ABORTED, PackageInstaller.STATUS_FAILURE_INVALID ->
            "$name was not installed. Try again in a moment."
        else -> "$name was not installed." +
            (detail?.takeIf { it.isNotBlank() }?.let { " $it" } ?: "")
    }

    companion object {
        const val EXTRA_LABEL = "label"
    }
}

/**
 * The installer and the card live in the same process, so a plain holder is enough to
 * carry "that one worked" back to the launcher without a service or a database.
 */
object UpdateStatus {
    @Volatile var message: String? = null
    @Volatile var finished: Boolean = false

    /** The card asks to be told the moment there is an answer, not on the next resume. */
    @Volatile var onAnswered: (() -> Unit)? = null
}
