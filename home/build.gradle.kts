plugins {
    id("com.android.application")
}

android {
    namespace = "app.freewheel.home"
    compileSdk = 37
    compileSdkMinor = 2

    defaultConfig {
        applicationId = "app.freewheel.home"
        // The bike runs this, not the phone: Android 9 to 11. It is never on Play, so the
        // target matches the phone app rather than whatever the store requires.
        minSdk = 26
        targetSdk = 36
        versionCode = 1
        versionName = "1.0"
    }

    signingConfigs {
        // The bike will only install a signed build, and this one has to be signed before
        // Freewheel carries it, so the same sideload key signs it here.
        create("sideload") {
            storeFile = rootProject.file("keystore/freewheel-sideload.jks")
            storePassword = System.getenv("FREEWHEEL_KEYSTORE_PASS")
            keyAlias = "freewheel"
            keyPassword = System.getenv("FREEWHEEL_KEYSTORE_PASS")
        }
    }

    buildTypes {
        release {
            isMinifyEnabled = false
            signingConfig = signingConfigs.getByName("sideload")
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
}
