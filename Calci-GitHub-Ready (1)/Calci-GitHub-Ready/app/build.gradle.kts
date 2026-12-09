plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
}

android {
    namespace = "com.joshika.calci"
    compileSdk = 35

    defaultConfig {
        applicationId = "com.joshika.calci"
        minSdk = 23
        targetSdk = 35
        versionCode = 1
        versionName = "1.0"
    }
}
