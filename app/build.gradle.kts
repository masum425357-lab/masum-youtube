plugins {
    id("com.android.application")
}

android {
    namespace = "com.masum.apkbackup"
    compileSdk = 36

    defaultConfig {
        applicationId = "com.masum.apkbackup"
        minSdk = 24
        targetSdk = 36
        versionCode = 6
        versionName = "2.4.0"
    }

    sourceSets {
        getByName("main") {
            manifest.srcFile("src/backup/AndroidManifest.xml")
            java.setSrcDirs(listOf("src/backup/java"))
            res.setSrcDirs(listOf("src/backup/res"))
        }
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

    packaging {
        resources {
            excludes += setOf(
                "META-INF/DEPENDENCIES",
                "META-INF/LICENSE",
                "META-INF/LICENSE.txt",
                "META-INF/NOTICE",
                "META-INF/NOTICE.txt",
                "META-INF/*.kotlin_module"
            )
        }
    }
}

dependencies {
    implementation("androidx.core:core-ktx:1.12.0")
    implementation("androidx.appcompat:appcompat:1.6.1")
    implementation("com.google.android.material:material:1.11.0")
    implementation("androidx.recyclerview:recyclerview:1.3.2")
    implementation("com.github.REAndroid:APKEditor:V1.4.9")
    implementation("com.android.tools.build:apksig:8.2.2")
    implementation("org.bouncycastle:bcpkix-jdk18on:1.77")
}
