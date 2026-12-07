// GD vehicle bridge contract: the read-only vehicle property client for DiPlay.
// The separately installed bridge APK implements `com.geely.desktop.vehicle.properties`; this
// module owns only our side of that contract so another bridge can be swapped in later.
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