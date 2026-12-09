# Build DiPlay

Use this procedure to build the DiPlay app for an Android head unit.
Run the commands from the repository root, where `gradlew` and `settings.gradle.kts` are located.

## Select the application

This repository contains the main DiPlay Android application (`app`).

| Gradle module | Purpose | Debug APK |
| --- | --- | --- |
| `:app` | Main DiPlay app for Android head units | `app/build/outputs/apk/debug/Diplay-Geely-25-XingYue-L-v<version>-hud-test.apk` |

The `:engine`, `:vehicle-api` and `:vehicle-bridge` modules are libraries; `:app` is the only application module of the main project. `:vehicle-api` holds contracts only and is depended on by `app`, `engine` and `vehicle-bridge`; `:vehicle-bridge` produces the separate bridge APK.
The application uses these libraries.

Build `:app` and install its debug APK to install the main app.

## Prepare the build environment

Install these tools:

- JDK 25.
- Android SDK Platform 37 (`platforms;android-37.0`).
- Android SDK Build-Tools 36.0.0.
- Android SDK Platform-Tools.
- Android NDK 28.2.13676358.

Use the Gradle wrapper included in this repository.
The first build needs an internet connection to download dependencies.

1. Open the repository root in Android Studio.
2. Install the Android SDK packages with **Tools → SDK Manager**.
3. Set **Gradle JDK** to JDK 25 in the Android Studio Gradle settings.
4. Wait for Gradle sync to finish.

For a terminal build, set `JAVA_HOME` to your JDK 25 directory.
Set `ANDROID_HOME` to your Android SDK directory.
You can also specify the SDK directory in the root `local.properties` file:

```properties
sdk.dir=/absolute/path/to/Android/sdk
```

Keep `local.properties` outside Git.
Besides `sdk.dir`, it can hold the machine-local DiPlay inputs described under
[Build a release APK](#build-a-release-apk), so a terminal and Android Studio share one file.
Check the Java version before the build:

```sh
java -version
```

The output must identify Java 25.
On Windows, use `gradlew.bat` in place of `./gradlew` in the commands below.

## Build the main app

For a source build without runtime authentication assets:

```sh
./gradlew :app:assembleDebug
```

Check that this file exists:

```text
app/build/outputs/apk/debug/Diplay-Geely-25-XingYue-L-v<version>-hud-test.apk
```

The debug application ID is `com.shihab.diplay.hudtest`.
The release application ID is `com.shihab.diplay`.

The source APK contains no accessory identity unless you supply runtime authentication assets.
Standalone CarPlay needs these assets to connect to an iPhone.
Use the car-test procedure below for that purpose.
Tests generate synthetic identities at runtime.
Keep test private keys outside Git.

### Use Android Studio

1. Open **Run → Edit Configurations**.
2. Select an **Android App** configuration, or create one.
3. Set **Module** to `app`.
4. Select this configuration in the toolbar.
5. Select the Android device.
6. Click **Run** to install the main debug app.

To build an APK without installation, run `:app:assembleDebug` in the Android Studio terminal.
Select the APK from the `app` output directory.

## Check the source build

Run the unit tests, lint checks, and main debug build:

```sh
./gradlew :engine:testDebugUnitTest :app:testDebugUnitTest :app:lintDebug :app:assembleDebug
```

Check that Gradle reports `BUILD SUCCESSFUL`.
For the complete CI procedure, see [the Android workflow](../../.github/workflows/android.yml).

## Build a standalone car-test APK

Prepare an external directory with these runtime authentication files:

```text
runtime-assets/
└── offline-mfi/
    ├── identity.pk8
    └── certificate.p7b
```

Use only the intended runtime files in this directory.
Keep the directory and its private key outside Git.
The build rejects unexpected credential containers in APK assets.

1. Set `DIPLAY_AUTH_ASSETS_DIR` to the absolute directory path.
2. Run the standalone debug task.

```sh
DIPLAY_AUTH_ASSETS_DIR=/absolute/path/to/runtime-assets ./gradlew :app:assembleStandaloneDebug
```

The task stops if either required file is absent or empty.
Its APK output is `app/build/outputs/apk/debug/Diplay-Geely-25-XingYue-L-v<version>-hud-test.apk`.
Check both files in the APK against your selected local inputs:

- `assets/offline-mfi/identity.pk8`.
- `assets/offline-mfi/certificate.p7b`.

Use this APK for a standalone connection test.
Update the existing test app with the same signing key to keep its settings.
Different signing keys cannot update the same installed application.

## Build a release APK

Prepare the runtime assets as described in the car-test procedure.
Set these environment variables locally:

| Variable | Value |
| --- | --- |
| `DIPLAY_AUTH_ASSETS_DIR` | Absolute path to the runtime assets directory |
| `ANDROID_KEYSTORE_PATH` | Path to your Android signing keystore |
| `ANDROID_KEYSTORE_PASSWORD` | Keystore password |
| `ANDROID_KEY_ALIAS` | Signing key alias |
| `ANDROID_KEY_PASSWORD` | Signing key password |

Keep the keystore and passwords outside Git.
Instead of environment variables, you can put the same inputs in either local file.
The build reads each value from the first source that has it:

1. Environment variables (CI).
2. Gradle properties in `~/.gradle/gradle.properties` (machine-wide, shared by all projects).
3. The untracked `local.properties` in this repository (recommended for a single checkout).
4. The default value in the build script.

`local.properties` keys use the same names as the Gradle properties:

```properties
diplay.authAssetsDir=C:/path/to/runtime-assets
diplay.release.storeFile=C:/path/to/diplay.keystore
diplay.release.storePassword=change-me
diplay.release.keyAlias=diplay
diplay.release.keyPassword=change-me
```

Use forward slashes on Windows.
`local.properties` is ignored by Git, so a clone never receives these values.
Editing it invalidates the Gradle configuration cache, so the next build picks up a rotated key.
Run the release checks and build:

```sh
./gradlew :engine:testDebugUnitTest :app:testDebugUnitTest :app:lintRelease :app:assembleRelease
```

The output is `app/build/outputs/apk/release/Diplay-Geely-25-XingYue-L-v<version>.apk`.
The APK contains the runtime identity you supplied.
Recipients can extract that identity from the APK.
The APK excludes the Android signing key.
See [the project notices](THIRD_PARTY_NOTICES.md) for the experimental identity used in public releases.

The public source archive matches the release tag.
It excludes runtime identities, signing keys, local configuration, and build output.
The retired `build-beta.py` helper is no longer part of the build procedure.

## Correct build problems

| Symptom | Action |
| --- | --- |
| Installed app is DiPlay map host | Select `app` in Android Studio. Build and install the APK from the `app` output directory. |
| Gradle cannot find the Android SDK | Set `ANDROID_HOME` or the `sdk.dir` value in `local.properties`. |
| A required SDK or NDK package is absent | Install the listed package with SDK Manager. |
| Java or Gradle JDK version is incorrect | Set the terminal JDK and Android Studio Gradle JDK to Java 25. |
| Source APK cannot start standalone CarPlay | Supply runtime authentication assets. Use `:app:assembleStandaloneDebug`. |
| Standalone task reports missing authentication files | Check the external directory path and both required files. |
| Android rejects an app update | Use the same application ID and signing key as the installed app. |
