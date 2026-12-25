plugins {
    id("com.android.application")
}

android {
    namespace = "id.edunusa.pasarlembur"
    compileSdk = 36

    defaultConfig {
        applicationId = "id.edunusa.pasarlembur"
        minSdk = 24
        targetSdk = 36
        versionCode = 1
        versionName = "1.0"
    }

    // Release signing is optional and read only from environment variables.
    // Never write a keystore path password or alias password into this file,
    // the README, or the repository. See README.md for the keystore steps.
    val keystorePath = System.getenv("PASAR_LEMBUR_KEYSTORE")
    signingConfigs {
        if (!keystorePath.isNullOrBlank()) {
            create("release") {
                storeFile = file(keystorePath)
                storePassword = System.getenv("PASAR_LEMBUR_KEYSTORE_PASSWORD")
                keyAlias = System.getenv("PASAR_LEMBUR_KEY_ALIAS")
                keyPassword = System.getenv("PASAR_LEMBUR_KEY_PASSWORD")
            }
        }
    }

    buildTypes {
        release {
            isMinifyEnabled = false
            if (!keystorePath.isNullOrBlank()) {
                signingConfig = signingConfigs.getByName("release")
            }
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
}
