package app.freewheel.data

/**
 * The bike's home screen: a second, tiny app this phone carries inside its own APK and
 * installs over adb. It draws a clock and one tile per app on the bike, so the bike boots
 * into something usable instead of a black page with nothing to press.
 */
object HomeApp {
    const val PACKAGE = "app.freewheel.home"
    const val ACTIVITY = ".LauncherActivity"
    const val LABEL = "Freewheel Home"
    const val ASSET = "freewheel-home.apk"
}
