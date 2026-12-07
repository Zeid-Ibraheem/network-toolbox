plugins {
    alias(libs.plugins.android.application)
}

android {
    namespace = "io.github.zeid_ibraheem.networktoolbox"
    compileSdk = 36

    defaultConfig {
        applicationId = "io.github.zeid_ibraheem.networktoolbox"
        minSdk = 24          // Android 7, valeur du cours (p. 8)
        targetSdk = 36
        // Version de l'appli : ici et nulle part ailleurs.
        versionCode = 1
        versionName = "0.1.0-dev"
    }

    // Clé de signature : variables d'environnement (secrets GitHub), jamais dans le dépôt.
    // Sans KEYSTORE_PATH : clé de débogage locale.
    signingConfigs {
        create("release") {
            val chemin = System.getenv("KEYSTORE_PATH")
            if (chemin != null) {
                storeFile = file(chemin)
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
        buildConfig = true   // BuildConfig.VERSION_NAME, envoyé aux API
    }
}

dependencies {
    implementation(libs.androidx.appcompat)
    implementation(libs.androidx.constraintlayout)
    implementation(libs.androidx.recyclerview)   // liste de l'historique (cours p. 32-35)
    testImplementation(libs.junit)
}
