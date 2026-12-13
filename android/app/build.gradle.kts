plugins {
    id("com.android.application")
}

android {
    namespace = "com.globalcalc"
    compileSdk = 34

    defaultConfig {
        applicationId = "com.globalcalc"
        minSdk = 24
        targetSdk = 34
        versionCode = 1
        versionName = "1.0"
    }

    buildTypes {
        release {
            isMinifyEnabled = false
        }
    }
}
