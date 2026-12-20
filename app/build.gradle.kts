plugins {
    id("com.android.application")
}

// Optional Play Store upload signing.
// Set these as GitHub Actions Secrets (KEYSTORE_BASE64, KEYSTORE_PASSWORD, KEY_ALIAS, KEY_PASSWORD);
// the workflow decodes KEYSTORE_BASE64 to a file and exports KEYSTORE_FILE.
// When KEYSTORE_FILE is empty/absent the release .aab is built unsigned.
val releaseKeystorePath: String? = System.getenv("KEYSTORE_FILE")

android {
    namespace = "com.susim.fishing"
    compileSdk = 36
    buildToolsVersion = "36.0.0"

    defaultConfig {
        // Identical identity to the original APK
        applicationId = "com.susim.fishing"
        minSdk = 21
        targetSdk = 36
        versionCode = 21
        versionName = "1.8"
        // Release keeps the original label; debug overrides it below so the test build
        // is easy to tell apart on the home screen.
        manifestPlaceholders["appLabel"] = "水深"
    }

    signingConfigs {
        if (!releaseKeystorePath.isNullOrBlank()) {
            create("release") {
                storeFile = file(releaseKeystorePath)
                storePassword = System.getenv("KEYSTORE_PASSWORD")
                keyAlias = System.getenv("KEY_ALIAS")
                keyPassword = System.getenv("KEY_PASSWORD")
            }
        }
    }

    buildTypes {
        getByName("release") {
            isMinifyEnabled = false
            isShrinkResources = false
            // Keep the original ic_launcher.png byte-for-byte inside the .aab
            // (no PNG re-compression by aapt2 crunching).
            isCrunchPngs = false
            if (!releaseKeystorePath.isNullOrBlank()) {
                signingConfig = signingConfigs.getByName("release")
            }
        }
        getByName("debug") {
            // Signed with the default Android debug key, for phone testing.
            // Separate package so the test APK installs side-by-side with com.susim.fishing.
            applicationIdSuffix = ".test"
            manifestPlaceholders["appLabel"] = "수심(테스트)"
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    lint {
        abortOnError = false
        checkReleaseBuilds = false
    }
}
