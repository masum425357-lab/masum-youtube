plugins {
    id("com.android.application")
}

android {
    namespace = "com.masum.youtube"
    compileSdk = 37

    defaultConfig {
        applicationId = "com.masum.voice"
        minSdk = 24
        targetSdk = 37
        versionCode = 8
        versionName = "3.0.0"
    }

    buildFeatures {
        buildConfig = true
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

dependencies {
    implementation("androidx.appcompat:appcompat:1.7.0")
    implementation("androidx.core:core-ktx:1.13.1")
    implementation("com.github.bumptech.glide:glide:4.16.0")
}
