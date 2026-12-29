plugins {
    id("com.android.application")
}

android {
    namespace = "com.masum.batterysaver"
    compileSdk = 36

    defaultConfig {
        applicationId = "com.masum.batterysaver"
        minSdk = 26
        targetSdk = 33
        versionCode = 2
        versionName = "1.0.1"
    }

    buildTypes {
        release {
            isMinifyEnabled = false
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro")
            signingConfig = signingConfigs.getByName("debug")
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
}
