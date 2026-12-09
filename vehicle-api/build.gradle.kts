// GD vehicle bridge API: the firmware-agnostic vehicle abstraction consumed by app and engine.
// This module is contracts only - AIDL (`com.geely.desktop.vehicle.properties`), the typed
// client facade and the profile DTOs. The implementation lives in the `vehicle-bridge` APK, so a
// different bridge/firmware can be swapped in without touching app or engine.
plugins {
    id("com.android.library")
}

android {
    namespace = "com.shilapi.xcertplay.vehicle.contract"
    compileSdk {
        version = release(37)
    }

    defaultConfig {
        minSdk = 28
        consumerProguardFiles("consumer-rules.pro")
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }

    buildFeatures {
        aidl = true
    }
}

dependencies {
    implementation(libs.androidx.core.ktx)
}