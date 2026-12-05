# DiPlay Geely · CarPlay for Boyue L portrait head units

[English] · [简体中文](../../README.md) · [繁體中文](README.zh-TW.md)

✔ **Primary target: Geely Boyue L 2023 · FX11 portrait head unit** · Reference vehicle: Xingyue L 2025 Lanxing (KX11) · v0.2.22.5 · GPL-3.0 · no jailbreak · no hardware modification

Bring wired and wireless CarPlay to the portrait head unit of the Geely Boyue L (FX11 platform): CarPlay shown in portrait, steering-wheel keys controlling the session, live speed / range / temperature readouts, and the CarPlay map projected to the instrument cluster.

**Website**: [tianwenbro.github.io/DiPlay-GeeLy](https://tianwenbro.github.io/DiPlay-GeeLy/) · **Download**: [Releases](https://github.com/tianwenbro/DiPlay-GeeLy/releases/latest) · **Report a problem**: [Issues](https://github.com/tianwenbro/DiPlay-GeeLy/issues/new/choose)

![DiPlay home](../assets/home.png)

## 01 Install on the Boyue L (three steps)

1. **Download and install both APKs**: get them from [Releases](https://github.com/tianwenbro/DiPlay-GeeLy/releases) and install with a **USB drive** or `adb install` (the car's browser cannot install APKs). **Install the vehicle bridge first, then the main app — both packages must be installed together.** The bridge reads the Boyue L's vehicle properties (speed / range / temperature / gear); the app alone shows no vehicle data, and the bridge alone cannot project CarPlay. The Boyue L head unit runs Galaxy OS / OneOS (Android 11); enable "install from unknown sources" on the unit before installing.
2. **Configure the car**: open the app and grant Bluetooth / location / microphone permissions. In **Settings → About**, tap the version number seven times to unlock developer options, then go to **Settings → Vehicle → Vehicle properties → Model profile**, choose **Boyue L · FX11** (the bridge ships a `boyue_l_fx11` profile) and **save**. Open **Vehicle scan** and check that the bridge status reads READY.
3. **Connect the iPhone**: USB works plug-and-play (a one-time ADB grant for VPN is required before the first USB connection, see below). A regular Android device would show a VPN request dialog; the Boyue L (Galaxy OS / OneOS) usually does not. For wireless, join the head unit's own hotspot, pair over Bluetooth once, and follow the in-app guide. **Wireless needs no ADB.**

> ⚠ **USB CarPlay on the Boyue L requires an ADB grant for VPN first.** This is needed **for USB only**; Bluetooth and wireless do not need it. Before the first USB connection, enable ADB debugging on the unit and run:
>
> ```
> adb shell appops set com.shihab.diplay ACTIVATE_VPN allow
> ```
>
> With wireless ADB tools (for example ATV Tools, phone to head unit), run `appops set com.shihab.diplay ACTIVATE_VPN allow` in their terminal (no `adb shell` prefix). The grant persists; the in-app connection help shows the same command, and the bridge tries to grant it automatically when it has ADB access. Re-run it for a different package name.

> **Previously installed another DiPlay or bridge? Uninstall it first.** This app shares the package name `com.shihab.diplay` with the upstream DiPlay and other adaptations but uses a different signing key, so installing over them fails with "app not installed". Even different package names that can coexist may fight over USB / audio / wireless. Uninstall from the unit's app settings, or run `adb uninstall com.shihab.diplay` / `adb uninstall com.geely.desktop.vehicle.bridge`. Uninstalling clears old settings; reconfigure after installing. Versions from this repository upgrade in place (same key).

📘 **Detailed illustrated guide (Simplified Chinese)**: [Geely install guide](../user/GEELY-INSTALL.zh-CN.md). Installation steps are the same as on the Xingyue L; only the model profile selected in step 2 differs.

## 02 Portrait display notes

- **Portrait rendering**: CarPlay is drawn in a portrait window. **Settings → Display** adjusts resolution, frame rate, icon / text size and interface size (interface size changes DiPlay controls, not CarPlay geometry).
- **Rotation**: the Boyue L has a fixed portrait screen, so the "rotate with the screen" option (`carplay_rotation`) is not needed; it is a square-picture scheme for head units whose screen turns, redrawing instead of reconnecting, applied at the next connection.
- **Side panel**: in portrait the side panel sits at the bottom of the screen; show or hide it from the in-session menu. See [side panel](../user/SIDE_PANEL.md).
- **Cluster / HUD**: the Boyue L cluster route is gated to the measured model identifiers (`FX11_LOW`) and its switches are off by default — test and align the safe area on your own car. See [compatibility](../user/COMPATIBILITY.md).
- **Wireless hotspot**: the Boyue L (FX11) factory hotspot is isolated by TBOX permissions; prefer the head unit's own hotspot. See [install](../user/INSTALL.md) and [compatibility](../user/COMPATIBILITY.md).
- **View areas**: custom safe areas are described in [view areas](../user/VIEW_AREAS.md).

## 03 Download and update

| File | Purpose |
|---|---|
| [Diplay-Geely-25-XingYue-L-v0.2.22.5.apk](https://github.com/tianwenbro/DiPlay-GeeLy/releases/download/v0.2.22.5/Diplay-Geely-25-XingYue-L-v0.2.22.5.apk) | Main app (CarPlay projection) |
| [Geely-25-XingYue-L-Vehicle-Bridge-v0.2.22.5.apk](https://github.com/tianwenbro/DiPlay-GeeLy/releases/download/v0.2.22.5/Geely-25-XingYue-L-Vehicle-Bridge-v0.2.22.5.apk) | Vehicle bridge (read-only speed / range / temperature) |
| [SHA256SUMS.txt](https://github.com/tianwenbro/DiPlay-GeeLy/releases/download/v0.2.22.5/SHA256SUMS.txt) | Release checksums |

> `25-XingYue-L` in file names is historical naming and does not describe the current target model; the APKs contain the same main app. Boyue L adaptation continues on the `feat/geely-bridge` branch.

Upgrading in place keeps settings (both packages share the signing key); **do not uninstall** or you lose the configuration.

## 04 Scope

- **Primary target**: Geely Boyue L 2023 (FX11 platform, ~13.2-inch portrait screen, Galaxy OS / OneOS, Android 11).
- **Geely bridge coverage**: Boyue L FX11, Galaxy L6, Xingyue L KX11, G636 and other Geely-family head units (four profiles inside the bridge; detected by model or selected manually).
- **Reference vehicle**: Xingyue L 2025 Lanxing (KX11) — v0.2.22.5 was installed and validated on that car; same-platform capabilities may transfer.
- Other Geely / ECARX head units may work but are not fully verified. **For non-Geely cars use the [upstream DiPlay](https://github.com/shihabal3amri/DiPlay)**.
- The head unit firmware is never modified. USB needs one ADB grant; wireless does not.

## 05 Module boundaries

The project is split into four layers — protocol, Android integration, application shell and vehicle bridge. **Dependencies always point `app-headunit → host → protocol`; `vehicle-bridge` is independent.** New code belongs to one of these layers; reverse dependencies and cross-layer calls are forbidden.

| Module | Responsibility | May depend on | Must not |
|---|---|---|---|
| `protocol/` | CarPlay / AirPlay protocol stack, IAP2 connection, USB / Wi-Fi / Bluetooth transport, audio and video codecs and media pipeline, hotspot / wireless coordination, HUD data model | Android platform and third-party libraries | No Activities / pages, no settings business logic, no model detection; no `host` / `app-headunit` references |
| `host/` | Android integration layer: `CarPlayController` session orchestration, foreground / background services, audio focus and factory audio injection (`FactoryAudioProfile`), vehicle properties and bridge client, steering-wheel keys, diagnostics, settings persistence, shared strings and icons | `protocol` | No Activities (all pages live in `app-headunit`); no references to `app-headunit` classes |
| `app-headunit/` | The single application shell: all pages and entry points (`DiPlayActivity`, `CarPlayHostActivity`, `CarPlayScreen`, `AdbClusterActivity`, …), manifest / permissions / components, application resources, automotive host (`androidx.car.app.projected`), signing and version | `host`, `protocol` | No protocol implementation; must not be referenced by `host` / `protocol` |
| `vehicle-bridge/` | Standalone **read-only** vehicle property bridge: GD / OneOS vehicle AIDL → speed, range, temperature, gear and other properties; model preset tables live inside the bridge | Independent, no in-repo module dependencies | No CarPlay; no shared code with the main app; read-only, never writes vehicle settings |
| `scripts/` | CI and release helpers (public tree check, download statistics, firmware action mapping) | — | No application logic |
| `docs/` | User and developer documentation; `docs/readme/` localised READMEs; `docs/assets/` screenshots | — | — |
| `.github/` | CI: `android.yml` (unit tests + lint + assemble), `release.yml`, `build-android-tv.yml`, `pages.yml` (builds the `docs/` site) | — | — |

**Cross-layer rules**

- Pages are started through `UiRoutes` in `host` (explicit components, not exported intent filters).
- Vehicle properties are read only through the bridge AIDL (`IVehicleProperties`); the main app never touches vendor services directly.
- Factory audio differences are injected through `protocol`'s `FactoryAudioProfile`; the implementation lives in `app-headunit`, so `protocol` never detects the brand.
- New protocol capabilities: add the interface first, adapt in `host`, then expose a setting in the UI.
- Do not add catch-all modules such as `common` / `shared` / `utils` / `base` (the modularisation removed them). Explain in the pull request why a new type belongs to a given layer.
- The modularisation (`shared → protocol`, `common → host`, two app shells merged into `app-headunit`, `vehicle-probe` folded into `host` / `app-headunit`) was completed on 2026-11-20; see the [modularisation plan](../dev/MODULARIZATION-PLAN.zh-CN.md).
- Bridge isolation — moving the remaining model knowledge out of `host` into the bridge — is still in progress; see the [bridge isolation plan](../dev/VEHICLE-BRIDGE-ISOLATION.md).

## 06 Build and version

- Build (use `.\gradlew.bat` on Windows):

```sh
./gradlew :protocol:testDebugUnitTest :app-headunit:testDebugUnitTest \
  :app-headunit:lintDebug :app-headunit:assembleDebug
```

- The version comes from `GEELY_VERSION_NAME` in [gradle.properties](../../gradle.properties) and is shared by the app and the bridge.
- Outputs: `Diplay-Geely-25-XingYue-L-v<version>.apk` (debug: `…-hud-test.apk`) and `Geely-25-XingYue-L-Vehicle-Bridge-v<version>.apk`.
- The CarPlay accessory identity (`offline-mfi/identity.pk8`, `certificate.p7b`) and the release signing keys are **not** in the repository; supply them locally. Plain source / CI builds ship no identity. Details: [BUILD.md](../dev/BUILD.md).
- Sync upstream with `git fetch upstream && git merge upstream/main`.

## 07 Documentation

- Geely adaptation: [Geely install guide (Simplified Chinese)](../user/GEELY-INSTALL.zh-CN.md) · [bridge isolation plan](../dev/VEHICLE-BRIDGE-ISOLATION.md) · [modularisation plan and record](../dev/MODULARIZATION-PLAN.zh-CN.md)
- Inherited upstream docs (English): [install and connect](../user/INSTALL.md) · [compatibility and troubleshooting](../user/COMPATIBILITY.md) · [privacy](../user/PRIVACY.md) · [build from source](../dev/BUILD.md) · validation · [third-party notices](../dev/THIRD_PARTY_NOTICES.md) · [security policy](../dev/SECURITY.md)
- Display: [side panel](../user/SIDE_PANEL.md) · [view areas](../user/VIEW_AREAS.md) · [Traditional Chinese settings guide](../user/SETTINGS.zh-TW.md)
- Other languages: [简体中文](../../README.md) · [繁體中文](README.zh-TW.md)

## 08 Source and credits

Based on [shihabal3amri/DiPlay](https://github.com/shihabal3amri/DiPlay) (GPL-3.0), itself derived from [xcertplay](https://github.com/shilapi/xcertplay). The home / settings UI and the website adapt [DiAuto](https://github.com/shihabal3amri/DiAuto) (AGPL-3.0; licence in `docs/licenses`).

Geely integration credits: the `host/vehicle` vehicle property reader, the vehicle map projection and the Geely steering-key support (`host`), the ECARX hotspot reader and audio coordination helpers (`protocol`), and the steering-profile upload interface incorporate code from the [carlito12345/DiPlay](https://github.com/carlito12345/DiPlay) fork (GPL-3.0, also based on shihabal3amri/DiPlay). `carlito |` source comments and vehicle-profile attributions are kept as the licence requires. The separately installed `vehicle-bridge` APK is an independent implementation and contains no code from that fork.

Geely-specific additions: factory ECARX hotspot handling, Geely steering-wheel key mapping and learning, HUD / cluster navigation projection with an editable layout, full-map projection to the cluster, Geely audio routing, and the vehicle-property bridge for factory data (now part of `host/vehicle`).

## 09 Disclaimer

This is an independent third-party project, not affiliated with, endorsed by or connected to Geely, ECARX or Apple. CarPlay is a trademark of Apple Inc. Sideloading third-party apps may affect head unit stability, OTA updates and the vehicle warranty — proceed at your own risk. **Operate only while parked**; information shown by the app is for reference only and the vehicle cluster and traffic signs always take precedence. The software is provided "as is", without warranty of any kind.

This is not an Apple-certified product. The APK bundles an experimental accessory identity recovered from public Carlinkit firmware; see the [third-party notices](../dev/THIRD_PARTY_NOTICES.md). Repository sources and public source archives exclude accessory identities and Android signing keys.
