plugins {
    id("com.android.application")
}

val proxyUrl = providers.gradleProperty("PROXY_URL").orElse("").get()
val proxyToken = providers.gradleProperty("PROXY_TOKEN").orElse("").get()

android {
    namespace = "com.masum.youtube"
    compileSdk = 37

    defaultConfig {
        applicationId = "com.masum.voice"
        minSdk = 24
        targetSdk = 37
        versionCode = 10
        versionName = "3.2.0"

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
    implementation("com.github.bumptech.glide:glide:4.16.0")
    implementation("com.squareup.okhttp3:okhttp:4.12.0")
}
