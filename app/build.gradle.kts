plugins {
    id("com.android.application")
}

val proxyUrl = ((findProperty("PROXY_URL") as String?) ?: "").replace("\"", "\\\"")
val proxyToken = ((findProperty("PROXY_TOKEN") as String?) ?: "").replace("\"", "\\\"")

android {
    namespace = "com.masum.youtube"
    compileSdk = 37

    defaultConfig {
        applicationId = "com.masum.voice"
        minSdk = 26
        targetSdk = 37
        versionCode = 12
        versionName = "3.4.0"
        buildConfigField("String", "PROXY_URL", "\"$proxyUrl\"")
        buildConfigField("String", "PROXY_TOKEN", "\"$proxyToken\"")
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
}
