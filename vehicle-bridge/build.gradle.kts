import java.io.StringReader
import java.util.Properties

// GD vehicle bridge: the separately installed read-only vehicle property provider for DiPlay.
plugins {
    alias(libs.plugins.android.application)
}

// Machine-local inputs live in the untracked local.properties file next to settings.gradle.kts.
// Environment variables still win (CI); then the user-level Gradle properties; then this file.
// fileContents keeps the file a tracked configuration-cache input, so editing it invalidates the cache.
fun localProperty(name: String) = providers
    .fileContents(rootProject.layout.projectDirectory.file("local.properties"))
    .asText
    .orElse(providers.provider { "" })
    .map { text ->
        Properties()
            .apply { StringReader(text).use { load(it) } }
            .getProperty(name)
    }

// Same versionName as the DiPlay app, from gradle.properties, so the pair stays in sync.
val bridgeVersionName = providers.gradleProperty("GEELY_VERSION_NAME").get()

android {
    namespace = "com.geely.desktop.vehicle.bridge"
    compileSdk {
        version = release(37)
    }

    defaultConfig {
        applicationId = "com.geely.desktop.vehicle.bridge"
        // Matches the head unit: the bridge talks to vendor services that require Android 9.
        minSdk = 28
        targetSdk = 30
        versionCode = 49
        versionName = bridgeVersionName
    }

    // The release key comes from env, ~/.gradle/gradle.properties or local.properties (all local),
    // so no credential lives in this file.
    signingConfigs {
        create("release") {
            // Env vars win (CI); then the user-level Gradle properties; then local.properties.
            storeFile = file(
                providers.environmentVariable("ANDROID_KEYSTORE_PATH")
                    .orElse(providers.gradleProperty("diplay.release.storeFile"))
                    .orElse(localProperty("diplay.release.storeFile"))
                    .getOrElse("missing-release-keystore.jks"),
            )
            storePassword = providers.environmentVariable("ANDROID_KEYSTORE_PASSWORD")
                .orElse(providers.gradleProperty("diplay.release.storePassword"))
                .orElse(localProperty("diplay.release.storePassword"))
                .getOrElse("")
            keyAlias = providers.environmentVariable("ANDROID_KEY_ALIAS")
                .orElse(providers.gradleProperty("diplay.release.keyAlias"))
                .orElse(localProperty("diplay.release.keyAlias"))
                .getOrElse("")
            keyPassword = providers.environmentVariable("ANDROID_KEY_PASSWORD")
                .orElse(providers.gradleProperty("diplay.release.keyPassword"))
                .orElse(localProperty("diplay.release.keyPassword"))
                .getOrElse("")
        }
    }

    buildTypes {
        release {
            signingConfig = signingConfigs.getByName("release")
            isMinifyEnabled = false
        }
    }

    buildFeatures {
        aidl = true
        buildConfig = true
    }

    lint {
        // The bridge matches the head unit's platform target (Android 11), not Play requirements.
        disable += "ExpiredTargetSdkVersion"
    }

    lint {
        // Keep the installed bridge module buildable while legacy findings are cleaned up.
        baseline = file("lint-baseline.xml")
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
}

dependencies {
    // The AIDL contract and typed client are shared, not copied: the bridge implements the API.
    implementation(project(":vehicle-api"))
}

androidComponents {
    onVariants { variant ->
        variant.outputs.forEach { output ->
            output.outputFileName.set("Geely-25-XingYue-L-Vehicle-Bridge-v$bridgeVersionName.apk")
        }
    }
}
