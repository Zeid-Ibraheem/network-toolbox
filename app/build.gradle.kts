plugins {
    alias(libs.plugins.android.application)
}

// Version de l'appli : ici et nulle part ailleurs. Changée par tools/release.sh, jamais à la main.
val versionApp = "0.0.4"

android {
    namespace = "io.github.zeid_ibraheem.networktoolbox"
    compileSdk = 36

    defaultConfig {
        applicationId = "io.github.zeid_ibraheem.networktoolbox"
        minSdk = 24          // Android 7, valeur du cours (p. 8)
        targetSdk = 36
        versionName = versionApp
        // numéro pour Android : 1.2.3 → 10203 (doit toujours augmenter)
        versionCode = versionApp.split(".").let { it[0].toInt() * 10000 + it[1].toInt() * 100 + it[2].toInt() }.coerceAtLeast(1)
    }

    // Clé de signature : variables d'environnement (secrets GitHub), jamais dans le dépôt.
    // Toujours la même clé : Android n'installe une mise à jour que si elle est signée pareil.
    // Sans KEYSTORE_PATH (sur un PC) : clé de débogage locale.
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

    // Langues de l'appli (anglais, français) déclarées à Android : depuis Android 13, on peut choisir
    // la langue de l'appli dans les réglages du téléphone, sans changer celle du téléphone.
    androidResources {
        generateLocaleConfig = true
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
    testImplementation(libs.json)   // tests qui lisent du JSON (RDAP)
}
