import java.io.StringReader
import java.util.Properties

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.compose)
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

// Optional local-only input. CI and ordinary source builds contain no accessory identity.
val localAuthenticationAssets = providers.environmentVariable("DIPLAY_AUTH_ASSETS_DIR")
    .orElse(providers.gradleProperty("diplay.authAssetsDir"))
    .orElse(localProperty("diplay.authAssetsDir"))
    .orNull?.let { file(it).canonicalFile }

// tianwen | Build the Geely package under a name that is distinguishable from the upstream build.
// The release version comes from gradle.properties, shared with the vehicle bridge.
val geelyVersionName = providers.gradleProperty("GEELY_VERSION_NAME").get()

android {
    namespace = "com.shilapi.xcertplay"
    compileSdk {
        version = release(37)
    }

    defaultConfig {
        applicationId = "com.shihab.diplay"
        minSdk = 28
        targetSdk = 37
        versionCode = 45
        versionName = geelyVersionName

    }


    localAuthenticationAssets?.let { sourceSets.getByName("main").assets.srcDir(it) }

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
        debug {
            applicationIdSuffix = ".hudtest"
            versionNameSuffix = "-hud-test"
        }
        release {
            optimization {
                enable = false
            }
            signingConfig = signingConfigs.getByName("release")
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }

    lint {
        // Legacy screens carried over from the host module keep their historical lint
        // findings; the baseline is regenerated when those screens are removed.
        baseline = file("lint-baseline.xml")
    }

    buildFeatures {
        aidl = true
        compose = true
    }

    testOptions {
        unitTests.isIncludeAndroidResources = true
        unitTests.all { it.maxHeapSize = "2g" }
    }

    packaging {
        resources {
            // Bouncy Castle ships PQC test vectors and X.509 reviewer messages we never read.
            excludes += "org/bouncycastle/pqc/**"
            excludes += "org/bouncycastle/x509/CertPathReviewerMessages*.properties"
        }
    }
}

// tianwen | Always publish the APK as Diplay-Geely-25-XingYue-L-v<version>[-hud-test].apk.
androidComponents {
    onVariants { variant ->
        val suffix = if (variant.buildType == "debug") "-hud-test" else ""
        variant.outputs.forEach { output ->
            output.outputFileName.set("Diplay-Geely-25-XingYue-L-v$geelyVersionName$suffix.apk")
        }
    }
}

dependencies {
    implementation(platform(libs.androidx.compose.bom))
        implementation(project(":engine"))
    implementation(project(":vehicle-api"))
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.app.projected)
    implementation(libs.androidx.compose.material3)
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.ui.graphics)
    implementation(libs.androidx.compose.ui.tooling.preview)
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation(libs.androidx.lifecycle.viewmodel.compose)
    implementation(libs.androidx.lifecycle.viewmodel.ktx)
    implementation(libs.androidx.work.runtime)
    implementation(libs.androidx.media3.exoplayer)
    implementation(libs.androidx.media3.exoplayer.hls)
    implementation(libs.androidx.media3.ui)
    implementation(libs.zxing.core)
    debugImplementation(libs.androidx.compose.ui.tooling)
    testImplementation(libs.junit)
    testImplementation("org.robolectric:robolectric:4.17")
    testImplementation("org.mockito:mockito-core:5.20.0")
    testImplementation(libs.jmdns)
}

// No implicit import. Only the two explicitly selected local runtime assets are allowed.
val credentialAssets = files(android.sourceSets.flatMap { source ->
    source.assets.directories.map { directory ->
        fileTree(directory) {
            include(
                "**/offline-mfi/**", "**/*.pk8", "**/*.p7b", "**/*.key",
                "**/*.pem", "**/*.p12", "**/*.pfx", "**/*.jks", "**/*.keystore"
            )
        }
    }
})
val rejectBundledCredentials by tasks.registering {
    group = "verification"
    description = "Reject unexpected credential files in APK assets."
    val filesToCheck = credentialAssets
    val allowed = localAuthenticationAssets?.let { dir ->
        listOf(
            "identity.pk8",
            "certificate.p7b"
        ).map { dir.resolve("offline-mfi/$it").canonicalFile }.toSet()
    } ?: emptySet()
    inputs.files(filesToCheck)
    doLast {
        check(allowed.all { it.isFile }) { "Explicit local authentication assets are incomplete" }
        val unexpected = filesToCheck.files.filter { it.canonicalFile !in allowed }
        check(unexpected.isEmpty()) { "Unexpected credential files in APK assets" }
    }
}
tasks.named("preBuild") { dependsOn(rejectBundledCredentials) }

// Car-test packages must be standalone. Keep ordinary source/CI builds identity-free.
val verifyStandaloneAuthentication by tasks.registering {
    group = "verification"
    description = "Require the explicit runtime authentication input for a standalone car-test APK."
    val directory = localAuthenticationAssets
    doLast {
        check(directory != null) {
            "Standalone car builds require DIPLAY_AUTH_ASSETS_DIR; assembleDebug alone is source-only."
        }
        check(listOf("identity.pk8", "certificate.p7b").all {
            directory.resolve("offline-mfi/$it").let { file -> file.isFile && file.length() > 0 }
        }) { "Standalone CarPlay authentication files are missing or empty" }
    }
}
tasks.named("preBuild") { mustRunAfter(verifyStandaloneAuthentication) }
tasks.register("assembleStandaloneDebug") {
    group = "build"
    description = "Build a standalone car-test APK with explicitly provisioned authentication."
    dependsOn(verifyStandaloneAuthentication, "assembleDebug")
}
