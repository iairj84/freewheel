package app.pelobreak.data

/**
 * The bike's home screen: a second, tiny app this phone carries inside its own APK and
 * installs over adb. It draws a clock and one tile per app on the bike, so the bike boots
 * into something usable instead of a black page with nothing to press.
 */
object HomeApp {
    const val PACKAGE = "app.pelobreak.home"
    const val ACTIVITY = ".LauncherActivity"
    const val LABEL = "PeloBreak Home"
    const val ASSET = "pelobreak-home.apk"

    /**
     * The id this app shipped under before the name change. A bike set up then still has
     * it on disk, and may still start on it, so "is the home screen ours?" has to answer
     * yes for both — otherwise the app offers to install a home screen the bike already
     * runs, and Undo cannot tell which launcher is its own.
     */
    const val LEGACY_PACKAGE = "app.freewheel.home"

    val ids: Set<String> = setOf(PACKAGE, LEGACY_PACKAGE)

    fun isOurs(packageId: String?): Boolean = packageId != null && packageId in ids
}
