plugins {
    id("com.android.library")
}

android {
    namespace = "app.pelobreak.data"
    compileSdk = 37
    compileSdkMinor = 2

    defaultConfig {
        // Compiled into the phone app and into the bike's home screen, so it has to fit
        // the older of the two.
        minSdk = 26
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
}
