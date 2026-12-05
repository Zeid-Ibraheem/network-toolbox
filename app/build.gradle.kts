plugins {
    alias(libs.plugins.android.application)
}

android {
    namespace = "io.github.zeid_ibraheem.networktoolbox"
    compileSdk = 36

    defaultConfig {
        applicationId = "io.github.zeid_ibraheem.networktoolbox"
        minSdk = 24
        targetSdk = 36
        // The app version lives here and nowhere else.
        versionCode = 1
        versionName = "0.1.0-dev"
    }

    // Release key from the environment (GitHub secrets), never from the repo.
    // Without KEYSTORE_PATH, release builds fall back to the local debug key.
    signingConfigs {
        create("release") {
            val path = System.getenv("KEYSTORE_PATH")
            if (path != null) {
                storeFile = file(path)
                storePassword = System.getenv("KEYSTORE_PASSWORD")
                keyAlias = System.getenv("KEY_ALIAS")
                keyPassword = System.getenv("KEY_PASSWORD")
            }
        }
    }

    buildTypes {
        release {
            isMinifyEnabled = false
            signingConfig = if (System.getenv("KEYSTORE_PATH") != null)
                signingConfigs.getByName("release") else signingConfigs.getByName("debug")
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    buildFeatures {
        buildConfig = true
    }

    androidResources {
        // Per-app language (Settings > language) for English and French.
        generateLocaleConfig = true
    }
}

dependencies {
    implementation(libs.androidx.appcompat)
    implementation(libs.androidx.constraintlayout)
    testImplementation(libs.junit)
}
