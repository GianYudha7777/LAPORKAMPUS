
plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.compose)

    // Aktifkan setelah google-services.json tersedia.
    id("com.google.gms.google-services")
}

android {
    namespace = "com.example.laporkampus"

    compileSdk {
        version = release(37)
    }

    defaultConfig {
        applicationId = "com.example.laporkampus"
        minSdk = 26
        targetSdk = 37

        versionCode = 1
        versionName = "1.0"

        testInstrumentationRunner =
            "androidx.test.runner.AndroidJUnitRunner"
    }

    buildTypes {
        release {
            optimization {
                enable = false
            }
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }

    buildFeatures {
        compose = true
    }
}

dependencies {

    // ==================================
    // JETPACK COMPOSE
    // Menggunakan BOM dari Version Catalog.
    // ==================================

    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.compose.material3)
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.ui.graphics)
    implementation(libs.androidx.compose.ui.tooling.preview)
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.lifecycle.runtime.ktx)

    implementation(
        "androidx.compose.material:material-icons-extended"
    )

    // ==================================
    // NAVIGATION
    // ==================================

    implementation(
        "androidx.navigation:navigation-compose:2.10.2"
    )

    // ==================================
    // VIEWMODEL
    // ==================================

    implementation(
        "androidx.lifecycle:lifecycle-viewmodel-compose:2.11.0"
    )

    implementation(
        "androidx.lifecycle:lifecycle-runtime-compose:2.11.0"
    )

    // ==================================
    // FIREBASE
    // ==================================

    implementation(
        platform("com.google.firebase:firebase-bom:35.1.0")
    )

    implementation("com.google.firebase:firebase-auth")
    implementation("com.google.firebase:firebase-firestore")

    // ==================================
    // COIL IMAGE LOADING
    // ==================================

    implementation("io.coil-kt:coil-compose:2.7.0")

    // Coroutine untuk Firebase await()
    implementation(
        "org.jetbrains.kotlinx:kotlinx-coroutines-play-services:1.10.2"
    )

    // ==================================
    // MAPLIBRE & LOCATION
    // ==================================

    implementation("org.maplibre.gl:android-sdk:13.7.1")
    implementation("com.google.android.gms:play-services-location:21.4.0")

    // ==================================
    // UNIT TEST & INSTRUMENTATION TEST
    // ==================================

    testImplementation(libs.junit)

    androidTestImplementation(
        platform(libs.androidx.compose.bom)
    )

    androidTestImplementation(
        libs.androidx.compose.ui.test.junit4
    )

    androidTestImplementation(
        libs.androidx.espresso.core
    )

    androidTestImplementation(libs.androidx.junit)

    // ==================================
    // DEBUGGING
    // ==================================

    debugImplementation(
        libs.androidx.compose.ui.test.manifest
    )

    debugImplementation(
        libs.androidx.compose.ui.tooling
    )
}
