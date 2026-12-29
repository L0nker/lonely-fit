plugins {
    id("com.android.application")
    // Kotlin support is built into Android Gradle Plugin 9.5.
    id("org.jetbrains.kotlin.plugin.compose")
}

android {
    namespace = "com.lonelyfit.app"
    compileSdk {
        version = release(37) {
            minorApiLevel = 1
        }
    }

    defaultConfig {
        applicationId = "com.lonelyfit.app"
        minSdk = 26
        targetSdk = 36
        versionCode = 65
        versionName = "1.0.64"
    }

    // A fixed key lets a new APK update the installed app. It comes from the environment
    // (GitHub secrets in CI) and is never stored in the repository.
    val keystorePath = System.getenv("LONELYFIT_KEYSTORE")?.takeIf { it.isNotBlank() }
    if (keystorePath != null) {
        signingConfigs {
            create("fixed") {
                storeFile = file(keystorePath)
                storePassword = System.getenv("LONELYFIT_KEYSTORE_PASSWORD")
                keyAlias = "lonelyfit"
                keyPassword = System.getenv("LONELYFIT_KEYSTORE_PASSWORD")
            }
        }
        buildTypes {
            getByName("debug") { signingConfig = signingConfigs.getByName("fixed") }
            getByName("release") { signingConfig = signingConfigs.getByName("fixed") }
        }
    }

    buildFeatures {
        compose = true
        buildConfig = true
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

}


dependencies {
    val composeBom = platform("androidx.compose:compose-bom:2026.11.01")
    implementation(composeBom)
    androidTestImplementation(composeBom)

    implementation("androidx.core:core-ktx:1.17.0")
    implementation("androidx.activity:activity-compose:1.13.0")
    implementation("androidx.compose.ui:ui")
    implementation("androidx.compose.ui:ui-tooling-preview")
    implementation("androidx.compose.material3:material3")
    implementation("androidx.compose.material:material-icons-extended")

    // GIFs oficiais e quadros WebP locais de contingência, todos empacotados no app.
    implementation("io.coil-kt.coil3:coil-compose:3.3.0")
    implementation("io.coil-kt.coil3:coil-gif:3.3.0")

    debugImplementation("androidx.compose.ui:ui-tooling")
    debugImplementation("androidx.compose.ui:ui-test-manifest")
    testImplementation("junit:junit:4.13.2")
}
