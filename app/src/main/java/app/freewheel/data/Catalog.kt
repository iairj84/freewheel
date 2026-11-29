package app.freewheel.data

val APPS = listOf(
    CatalogApp(
        id = "openride",
        name = "OpenRide",
        role = "The ride screen",
        description = "Live cadence, resistance, power and speed, free cycling videos, ride history and games. Can become the bike's home screen.",
        packageId = "dev.digitalducktape.openride.real",
        core = true,
        minSdk = 29,
        hint = "Bike+ and newer tablets",
        repo = "digitalducktape/OpenRide",
        assetPattern = "^openride-real-\\d+\\.apk$",
        fallbackUrl = "https://github.com/digitalducktape/OpenRide/releases/download/v1.3.0/openride-real-10.apk",
        fallbackVersion = "v1.3.0"
    ),
    CatalogApp(
        id = "grupetto",
        name = "Grupetto",
        role = "Metrics over anything",
        description = "A floating overlay with your live numbers, plus a Bluetooth bridge that sends the bike to Zwift, Garmin or Wahoo.",
        packageId = "com.spop.poverlay",
        core = true,
        hint = "Works alongside OpenRide or a video app",
        repo = "doudar/grupetto",
        assetPattern = "^grupetto-.*\\.apk$",
        fallbackUrl = "https://github.com/doudar/grupetto/releases/download/v0.0.63/grupetto-v0.0.63.apk",
        fallbackVersion = "v0.0.63"
    ),
    CatalogApp(
        id = "aurora",
        name = "Aurora Store",
        role = "An app store, later",
        description = "An open-source front end to Google Play. Add apps and updates from the bike without a computer.",
        packageId = "com.aurora.store",
        pinnedUrl = "https://f-droid.org/repo/com.aurora.store_71.apk",
        pinnedVersion = "4.6.3",
        hint = "Optional"
    ),
    CatalogApp(
        id = "newpipe",
        name = "NewPipe",
        role = "YouTube, no account",
        description = "A lightweight YouTube client with no sign-in, no ads and background audio. Good for classes and music.",
        packageId = "org.schabi.newpipe",
        repo = "TeamNewPipe/NewPipe",
        assetPattern = "^NewPipe_v[\\d.]+(?:_apksigner31)?\\.apk$",
        fallbackUrl = "https://github.com/TeamNewPipe/NewPipe/releases/download/v0.29.3/NewPipe_v0.29.3.apk",
        fallbackVersion = "v0.29.3",
        hint = "Optional"
    ),
    CatalogApp(
        id = "lawnchair",
        name = "Lawnchair",
        role = "A familiar home screen",
        description = "A clean, Pixel-style Android launcher if you would rather not make OpenRide the home screen.",
        packageId = "app.lawnchair",
        pinnedUrl = "https://github.com/LawnchairLauncher/lawnchair/releases/download/v15.0.0-beta2/Lawnchair.15.0.0.Beta.2.apk",
        pinnedVersion = "15.0 beta 2",
        hint = "Optional"
    ),
    CatalogApp(
        id = "simpmusic",
        name = "SimpMusic",
        role = "Music that keeps playing",
        description = "An open-source YouTube Music client: search, playlists, offline downloads, lyrics and a sleep timer. No account needed to press play.",
        packageId = "com.maxrave.simpmusic",
        minSdk = 26,
        hint = "Android 8+",
        repo = "maxrave-dev/SimpMusic",
        assetPattern = "^SimpMusic-foss-universal-release\\.apk$",
        pinnedVersion = "v2.7.0",
        fallbackUrl = "https://github.com/maxrave-dev/SimpMusic/releases/download/v2.7.0/SimpMusic-foss-universal-release.apk"
    ),
    CatalogApp(
        id = "duckduckgo",
        name = "DuckDuckGo",
        role = "A browser with nothing to prove",
        description = "Private search, tabs and bookmarks with tracker blocking. This is the F-Droid build, so it needs no Google services on the bike.",
        packageId = "com.duckduckgo.mobile.android",
        minSdk = 28,
        pinnedUrl = "https://f-droid.org/repo/com.duckduckgo.mobile.android_53030000.apk",
        pinnedVersion = "5.303.0",
        hint = "Android 9+"
    ),
    CatalogApp(
        id = "fdroid",
        name = "F-Droid",
        role = "A store without Google",
        description = "The open-source app store: browse, install and update FOSS apps on the bike with no Google account, no Play Services and no sideloading from this phone.",
        packageId = "org.fdroid.fdroid",
        minSdk = 24,
        pinnedUrl = "https://f-droid.org/F-Droid.apk",
        // That URL always serves the newest build, so read the version from F-Droid's
        // metadata; the constant is only for when the lookup fails.
        pinnedVersion = "2.0.3",
        versionApi = "https://f-droid.org/api/v1/packages/org.fdroid.fdroid",
        hint = "Android 7+"
    )
)

val UPDATERS = listOf(
    UpdaterPackage("com.peloton.updater", "Peloton updater"),
    UpdaterPackage("com.onepeloton.OTAService", "OTA service"),
    UpdaterPackage("com.onepeloton.bgupdater", "Background updater"),
    UpdaterPackage("com.onepeloton.fwupdateservice", "Firmware update service")
)

// The stock Peloton app. On most bikes it keeps the sensor stream and draws a
// full-screen overlay, which is why OpenRide and Grupetto read zero until it is off.
val PELOTON_CORE = listOf(
    UpdaterPackage("com.peloton.activity", "Peloton app"),
    UpdaterPackage("com.peloton.main", "Peloton app (older build)")
)

val CORE_IDS = setOf("openride", "grupetto")

fun appById(id: String): CatalogApp? = APPS.firstOrNull { it.id == id }
