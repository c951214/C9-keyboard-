plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
}

android {
    namespace = "com.c9keyboard.app"
    compileSdk = 35

    defaultConfig {
        applicationId = "com.c9keyboard.app"
        minSdk = 23
        targetSdk = 35
        versionCode = 1
        versionName = "1.0"
    }
}
