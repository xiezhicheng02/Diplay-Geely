# 模块化改造计划（shared/common → protocol/host/app-headunit）

> 目标形态：`protocol`（协议）→ `host`（应用内核 + 平台适配）→ `app-headunit`（唯一 APK），`vehicle-bridge` 独立 APK。
> 执行方式：一个阶段一个 commit，阶段 tag 打 `mod-phase-N`，任何一步异常可单独回滚。
>
> **执行进度（2026-11-20）**：Phase 0–4、5.1、5.2 已完成并逐阶段打 tag（`pre-modular`、`mod-phase-2`…`mod-phase-5b`）；5.3、Phase 6、Phase 7 未做。下方勾选框保留为计划原貌，实际结果与偏差见文末「执行记录与偏差」。

## 0. 最终形态与不变量

```
app-headunit ──> host ──> protocol
     └──────────────────────┘
vehicle-bridge（独立 APK，不依赖任何模块，AIDL 自带一份）
```

| 模块 | 来源 | 职责 | 不允许 |
|---|---|---|---|
| `protocol` | `shared` | AirPlay/IAP2/MFi、传输、网络发现、音视频解码、HUD 帧协议 | 页面、Activity、设置持久化、车厂策略 |
| `host` | `common` | 会话编排、设置数据层、常驻服务、车况/方控/系统栏等平台适配 | Activity、launcher、主题资源 |
| `app-headunit` | `mobile` + `automotive` | 全部 Activity/页面、主题、清单、签名、产物 | 协议实现细节 |
| `vehicle-bridge` | 不变 | 厂商服务桥（独立 APK） | 依赖 host/protocol |

**五条不变量（整个改造期间不得破坏）**

1. `applicationId` 保持 `com.shihab.diplay`。改了它，`adb shell appops set com.shihab.diplay ACTIVATE_VPN allow` 全部失效、老用户必须卸载重装。
2. 签名配置、`GEELY_VERSION_NAME`、产物命名 `Diplay-Geely-25-XingYue-L-v<ver>.apk` 保持不变。
3. `versionCode` 只能单调递增（当前 `mobile` 是 44），不得回退。
4. `vehicle-bridge` 的 `targetSdk 30 / minSdk 28 / 独立 AIDL` 不动。
5. 阶段 1–3 期间不重命名任何 Kotlin 包，只改模块名与文件位置，保证 diff 可 review。

---

## Phase 0 · 基线（0.5 天）

- [ ] 打 tag `pre-modular`，确认当前 `main` 可构建
- [ ] 记录当前线上产物：APK 文件名、sha256、`versionCode/versionName`
- [ ] 在本机跑通基线命令并留档：
  ```
  ./gradlew :shared:testDebugUnitTest :common:testDebugUnitTest :home:testDebugUnitTest \
    :mobile:lintDebug :mobile:assembleDebug
  ```
- [ ] 准备一台可 `adb install` 的车机或模拟器，作为每阶段冒烟目标

**完成判据**：基线命令全绿，产物可安装、可连 CarPlay。

---

## Phase 1 · 重命名（0.5 天，零逻辑变更）

- [ ] `git mv shared protocol`、`git mv common host`
- [ ] `settings.gradle.kts`：`include(":shared")`→`include(":protocol")`，`include(":common")`→`include(":host")`
- [ ] 全仓库 `project(":shared")` → `project(":protocol")`（3 处：host、mobile、automotive）
- [ ] 全仓库 `project(":common")` → `project(":host")`（2 处：mobile、automotive）
- [ ] `.github/workflows/android.yml`：任务名 `:shared:*`→`:protocol:*`、`:common:*`→`:host:*`；**上传路径** `shared/build/reports/...`、`common/build/reports/...` 同步改
- [ ] `AGENTS.md` 的 CI 命令块同步改
- [ ] 暂不动的：模块 `namespace`（`com.shilapi.xcertplay.shared` / `.host`）、Kotlin 包名

**验证**：`./gradlew :host:testDebugUnitTest :protocol:testDebugUnitTest :mobile:assembleDebug`
**完成判据**：diff 中只有目录名与 5 个 `project(":")` 字面量变化，没有 `.kt` 改动。

---

## Phase 2 · 合并双壳为 `app-headunit`（1–1.5 天）

- [ ] `git mv mobile app-headunit`，`include(":mobile")`→`include(":app-headunit")`
- [ ] 把 `automotive` 独有内容并入：
  - [ ] `androidx.app.automotive` 依赖、`uses-feature android.hardware.type.automotive`
  - [ ] `tools:overrideLibrary="androidx.car.app.automotive"`
  - [ ] `res/xml/automotive_app_desc.xml`、`config.xml`、`keepRules/rules.keep`（与 mobile 的合并）
  - [ ] `<meta-data android:name="com.android.automotive">`
- [ ] 模块参数定稿：`applicationId = com.shihab.diplay`（**不采用** automotive 的 `com.shilapi.xcertplay`）、`minSdk = 28`、`versionCode = 45`
- [ ] 保留 mobile 的三个构建任务与产物命名逻辑：`rejectBundledCredentials`、`verifyStandaloneAuthentication`、`assembleStandaloneDebug`、`onVariants{ outputFileName }`
- [ ] `mobile/src/debug/hud/*`（3 个文件）+ `src/debug/AndroidManifest.xml` → `app-headunit/src/debug/`
- [ ] `mobile/src/main/res/values/strings.xml`、`values-ko/strings.xml`、`config.xml` → app
- [ ] 删除 `automotive/`、`mobile/` 目录，移除对应 `include`
- [ ] `gradle.properties` 注释里 "shared by DiPlay (mobile) and the vehicle bridge" 改为 app-headunit

**验证**：`./gradlew :app-headunit:assembleDebug`，产物名必须是 `Diplay-Geely-25-XingYue-L-v0.2.22.5-hud-test.apk`
**完成判据**：`adb install -r` 覆盖升级成功（签名一致、配置不丢），App 能启动、能连 CarPlay。

---

## Phase 3 · 清单归属（0.5 天，代码不动）

把“谁拥有 App”在清单层面落实，但类还留在 `host`。

**移入 `app-headunit/src/main/AndroidManifest.xml`**

- [ ] 全部权限（14 项 `<uses-permission>`）与 `<queries>`
- [ ] launcher 入口：`DiPlayActivity`（MAIN/LAUNCHER，实测确认）；`CarPlayHostActivity`、`SameTaskCarPlayHostActivity` 带各自的 intent-filter；`MainActivity` 只是 133 行 I2C/MFi 自检页（exported=false、无 launcher 入口），不在入口清单里
- [ ] 其余页面：`CarPlayVideoActivity`、`AdbClusterActivity`、`ImageCropActivity`、`SteeringControlsActivity`、`VehicleMapProjectionActivity`、`GeelyProjectionEditorActivity`
- [ ] 窗口小部件 `<receiver NavigationWidget>` 及其 `appwidget-provider`
- [ ] `android:theme`、`android:icon`、`android:localeConfig`、`android:appCategory`

**留在 `host/src/main/AndroidManifest.xml`**

- [ ] 服务：`DiPlaySessionService`、`MapEmbedService`、`WheelKeyService`、`UsbAutoConfirmService`、`SteeringProfileUploadService`
- [ ] 接收器/Provider：`BootReceiver`、`PhoneBluetoothReceiver`、`CrashRecordInstaller`、`DiagnosticReportProvider`、`UpdateApkProvider`

**验证**
```
./gradlew :app-headunit:processDebugMainManifest
```
检查 `app-headunit/build/intermediates/merged_manifests/debug/AndroidManifest.xml`：launcher 只有一处、权限无重复。
**完成判据**：`adb shell cmd package resolve-activity --brief com.shihab.diplay` 仍指向 `DiPlayActivity`；桌面图标、小部件正常。

---

## Phase 4 · 拆掉 `vehicle-probe`（1–1.5 天）

逐文件去向（实际 13 个 kt + 2 个 GD 预生成 Java stub + 2 份 AIDL + 清单条目）：

| 源文件 | 目标 |
|---|---|
| `VehicleBridgeClient.kt`、`VehicleSteeringClient.kt`、`VehicleProjectionClient.kt` | `host/.../vehicle/` |
| `VehiclePropertyProfile.kt`、`AutomaticVehicleProfile.kt`、`VehicleScanReport.kt`、`ProbeSummary.kt` | `host/.../vehicle/profile/` |
| `ProbeService.kt` | `host/.../vehicle/` |
| `DiagnosticExportStore.kt`、`DiagnosticReportUpload.kt`、`VehicleReportUploadService.kt` | `host/.../diagnostics/` |
| `VehicleProbeActivity.kt`（579 行） | `app-headunit/.../ui/vehicle/` |
| `VehicleSystemBars.kt`（32 行） | `app-headunit/.../ui/` |
| `aidl/com/geely/desktop/vehicle/properties/*.aidl` | `host/src/main/aidl/`（`vehicle-bridge` 保留自己那份） |

- [ ] 搬迁后修掉两处**拆包**：`DiagnosticReportUpload` 与 `VehicleSystemBars` 现在声明的是 `package com.shilapi.xcertplay`，改回各自模块的包
- [ ] `host/build.gradle.kts`：打开 `buildFeatures { aidl = true }`（或保留 `vehicle-probe` 里预生成的 Java stub）
- [ ] `host` 清单新增：`com.geely.desktop.permission.VEHICLE_PROPERTIES`、`FOREGROUND_SERVICE_DATA_SYNC`、`<queries><package android:name="com.geely.desktop.vehicle.bridge"/>`、`ProbeService`（`:vehicle_probe` 进程、dataSync）、`VehicleReportUploadService`（BIND_JOB_SERVICE）
- [ ] `app-headunit` 清单新增：`VehicleProbeActivity`（`:vehicle_probe` 进程、`Theme.VehicleProbe`、`android:label="车辆扫描"`）+ `res/values/styles.xml`
- [ ] `host/build.gradle.kts` 去掉 `implementation(project(":vehicle-probe"))`；`settings.gradle.kts` 删 `include(":vehicle-probe")`；删除模块目录
- [ ] 全仓 `com.shilapi.xcertplay.vehicleprobe` import 改到新包（`common` 侧 6 处）

**验证**：`./gradlew :host:testDebugUnitTest :app-headunit:assembleDebug`
**完成判据**：设置 →「车辆扫描」页能打开、状态显示 READY；车速/转速/温度在首页与 HUD 正常；无 `ClassNotFoundException`。

---

## Phase 5 · 页面搬迁与解耦（3–5 天，分两批）

### 5.1 先解耦（必须早于搬页面）

- [ ] 在 `host` 建 `ui/UiRoutes.kt`：定义 `ACTION_CARPLAY_HOST`、`ACTION_DIPLAY_MAIN` 等常量 + `EXTRA_*` 参数键
- [ ] 改 `MapEmbedService.kt:185` 的 `context.startActivity(CarPlayScreen.intent(context)...)` 为按 action 构造 Intent
- [ ] 全仓排查 `*Activity::class.java`：凡是 `host` 侧要打开页面的地方，一律改成 action 常量（实测 host 侧非页面代码引用页面类至少 10 处：`BootReceiver`、`PhoneBluetoothReceiver`、`CarPlayScreen`、`CarPlayVideo`、`MapEmbedService`、`DiPlaySessionService`、`CarPlayCallKeys`、`LauncherBubble`、`NavigationWidget`，以及 `CarPlayHostActivity`/`DiPlayActivity` 之间的互跳）
- [ ] `app-headunit` 的页面清单里补 `<intent-filter><action android:name="..."/></intent-filter>`

### 5.2 第一批：小页面（约 1.9k 行）

| 文件 | 行数 |
|---|---|
| `AdbClusterActivity.kt` | 334 |
| `CarPlayVideoActivity.kt` | 329 |
| `GeelyProjectionEditorActivity.kt` | 221 |
| `ImageCropActivity.kt` | 373 |
| `MainActivity.kt` | 133 |
| `SameTaskCarPlayHostActivity.kt` | 7 |
| `SteeringControlsActivity.kt` | 375 |
| `VehicleMapProjectionActivity.kt` | 175 |

- [ ] 逐个 `git mv` + 改 package 为 `com.shilapi.xcertplay.ui.*`（**不改包名也可，先只挪模块**，降低风险）
- [ ] 同步搬迁这些页面独占的资源（图标、布局、drawable），`common/src/main/res` 共 254 个文件，按引用逐个搬，不整目录搬

### 5.3 第二批：两个巨石（最后做）

- [ ] `CarPlayHostActivity.kt`（7270 行）
- [ ] `DiPlayActivity.kt`（10102 行）
- [ ] 这两个文件**先原样搬**，搬完再拆；不要“搬家 + 重构”同一个 commit

**验证**：`./gradlew :app-headunit:assembleDebug :host:lintDebug`
**完成判据**：所有页面可达（设置、USB 启动页、投屏页、车辆扫描、方向盘设置、图片裁剪、仪表编辑器）；`host` 内不再有 `Activity` 类。

---

## Phase 6 · 协议层清理（2–3 天，可延后）

- [ ] `protocol/.../vehicle/GeelyFactoryCarPlay.kt`、`BluetoothAudioHandoff.kt`、`VehicleAudioOutputMode.kt` → `host/.../platform/geely/`
- [ ] `protocol/src/main/aidl/com/geely/**`、`com/autolink/**` → `host/src/main/aidl/`（注意 `aidl = true`）
- [ ] `protocol/.../orchestration/*`（`CarPlayController` 3237 行，40 处引用）→ `host/.../session/`
  - 风险最高的一刀：先只为 `CarPlayController` 建一个薄接口留在 `protocol`，逐步把调用方切过去，再搬实现

**完成判据**：`protocol` 内不再出现 `com.geely`、`Context.getSharedPreferences`、页面跳转。

---

## Phase 7 · 收尾（0.5 天）

- [ ] 统一 `namespace` 与包名（`protocol` → `com.shilapi.xcertplay.protocol` 之类），单独一个 commit
- [ ] `.github/workflows/android.yml` 最终任务集：`:protocol:testDebugUnitTest :host:testDebugUnitTest :home:testDebugUnitTest :app-headunit:lintDebug :app-headunit:assembleDebug`
- [ ] `AGENTS.md` 补一条硬规则：*禁止新增 common/shared/utils/base 模块名*
- [ ] `README*.md`、`docs/BUILD.md`、`docs/GEELY-INSTALL.zh-CN.md` 中的模块名、构建命令、产物路径更新
- [ ] `CHANGELOG.md` 记录：模块重命名、`vehicle-probe` 合并、`minSdk` 24→28、`versionCode` 44→45
- [ ] `samples/home`、`samples/maphost` 无项目依赖，只需确认构建仍通过

---

## 执行记录与偏差（2026-11-20）

| 阶段 | 状态 | commit / tag |
|---|---|---|
| Phase 0 基线 | 完成 | `4b2874ae`，tag `pre-modular`（打在 `b9041b7b`） |
| Phase 1 重命名 | 完成 | `bb72fd8b`，tag `mod-phase-1` |
| Phase 2 合并双壳 | 完成 | `25fc837c`，tag `mod-phase-2` |
| Phase 3 清单归属 | 完成 | `49654769`，tag `mod-phase-3` |
| Phase 4 拆 vehicle-probe | 完成 | `cf4b530b`，tag `mod-phase-4` |
| Phase 5.1 解耦 | 完成 | `95de016c`，tag `mod-phase-5a` |
| Phase 5.2 小页面 | 部分（6/8） | `c14f894e`，tag `mod-phase-5b` |
| Phase 5.3 两个巨石 | 未做 | — |
| Phase 6 协议层清理 | 未做 | — |
| Phase 7 收尾 | 未做 | — |

**与计划的偏差（均已构建/清单验证）**

1. **`automotive` 没有并入，而是整体删除**（用户决定：只保留唯一 head-unit APK）。因此 Phase 2 里「`androidx.app.automotive` 依赖、`uses-feature`、`tools:overrideLibrary`、`automotive_app_desc.xml`、`meta-data com.android.automotive`」全部不适用；`minSdk` 24→28 按用户要求**全项目统一 28**（含 `protocol` 的 NDK `APP_PLATFORM=android-28`），`versionCode=45`。
2. **Phase 5.1 用显式组件而不是 action + `<intent-filter>`**：在 `host` 新建 `ui/UiRoutes.kt`，用 `Intent().setClassName(context.packageName, "com.shilapi.xcertplay.XxxActivity")` 打开页面；页面仍 `exported=false`，清单未加 filter。比 action 方案少改清单，且以后页面再换模块只改常量。`CarPlayVideo` 与 `CarPlayVideoActivity` 之间新增 `CarPlayVideoPlayer` 接口解耦。
3. **Phase 5.2 只搬了 6 个页面**（`CarPlayVideoActivity`、`MainActivity`、`ImageCropActivity`、`GeelyProjectionEditorActivity`、`VehicleMapProjectionActivity`、`SteeringControlsActivity`），保留原包名 `com.shilapi.xcertplay`（计划允许）。
   - `AdbClusterActivity` 留在 `host`：`ClusterActivityOutput` bridge 对象与它同文件、被 `CarPlayHostActivity`/`DiPlayActivity` 直接使用；host 的 Robolectric 测试（`ClusterActivityOutputTest`、`ClusterCalibrationRouteTest`、`CarPlayHostClusterStartupTest`）会 `buildActivity(AdbClusterActivity::class.java)`，搬走必须连带搬测试并给 app 配 Robolectric，收益低。
   - `SameTaskCarPlayHostActivity` 只有 7 行且继承 `CarPlayHostActivity`，与 5.3 一起搬。
   - 页面独占资源未搬（仍在 `host/src/main/res`），只影响资源归属，不影响构建。
   - 页面用到的 host `internal` 声明已放宽为 public（`CarPlayVideo`、`IphoneResolvingDataSource`、`AppAppearanceRuntime`、`CarPlaySessionDisplay`、`CarPlayBackgroundSession`、`CarPlayMediaKeys`、`GeelyHud*`、`GeelyProjectionLayout` 系列、`SteeringProfiles` 系列、`VehicleMap*`、`InterfaceSize` 全部成员等约 30 个声明；`app-headunit` 还补了 media3 三个依赖）。
4. **Phase 4 保留了预生成 Java stub**（没有打开 `aidl = true`），避免与已提交的 `IVehicleProperties`/`IVehicleSteeringCallback` Java 类重复；`VehicleSystemBars` 实际留在 host 的 `ui/`（host 的 `CarPlayHostActivity`/`DiPlayActivity`/`ProbeService` 都调用它，host 不能反向依赖 app）。
5. 计划里 Phase 5 的完成判据「host 内不再有 Activity」**未达成**：`CarPlayHostActivity`、`DiPlayActivity`、`SameTaskCarPlayHostActivity`、`AdbClusterActivity` 仍在 host。按计划文末建议，5.3/6 应等有车机回归手段（USB + 无线 + HUD + 方控四条链路）后再做。

**验证结果（本机 Windows）**

- 每阶段提交前均跑 `:app-headunit:assembleDebug`、`:host:compileDebugUnitTestKotlin`、`:app-headunit:lintDebug`，全部 BUILD SUCCESSFUL；Phase 4 后逐项核对 merged manifest（launcher 唯一、权限无重复、`VehicleProbeActivity`/`ProbeService`/`VehicleReportUploadService` 条目正确）。
- 完整 CI 命令在本机有两个环境性失败（与改动无关）：`AmbientWorkerOwnerLockSymlinkTest`（Windows 无 symlink 权限）、`HomeBackNavigationTest`（Robolectric 离线下载不到 android-all）。详见 `docs/MODULARIZATION-BASELINE.zh-CN.md`。
- 尚未做：车机 `adb install -r` 覆盖升级冒烟、各页面人工点检。

**下一步建议**

1. 5.3 + Phase 6 按计划各自单独 commit（先原样搬、再拆），搬完补设备冒烟。
2. Phase 7 收尾：CI 任务集、`AGENTS.md` 硬规则、README/BUILD 文档、`CHANGELOG.md`。
3. 删掉 `build/mod-tmp/` 下的临时日志。
## 风险清单

| 风险 | 触发阶段 | 处置 |
|---|---|---|
| `applicationId` 被改 → 老用户升级断链、appops 失效 | 2 | 硬性禁止，Code Review 必查 |
| `versionCode` 回退 → 无法覆盖安装 | 2 | 固定 45 起 |
| 清单重复声明 launcher / 权限 → 安装后双图标或权限异常 | 3 | 用 merged manifest 逐项核对 |
| `:vehicle_probe` 进程与主题漏搬 → 扫描页崩溃/黑屏 | 4 | 清单条目与 `Theme.VehicleProbe` 同时搬 |
| `host` 服务引用页面类 → 反向依赖编译失败 | 5.1 | 先做 `UiRoutes`，再搬页面 |
| 搬家与重构混在一个 commit → 无法二分定位 | 5.3 | 强制“搬迁 commit 不改逻辑” |
| `protocol` 残留车厂 AIDL → 模块语义失真 | 6 | 用 `rg com.geely protocol/` 做门禁 |

## 建议的执行顺序与取舍

若时间有限，**只做 Phase 0–4**（约 4 天）就能拿到 80% 的收益：目录语义清晰、`vehicle-probe` 消失、APK 归属明确、协议层不被污染。Phase 5 的页面搬迁是纯体力活，可以按周分批；Phase 6 的 `CarPlayController` 搬迁风险最高，建议等有完整回归手段（USB + 无线 + HUD + 方控四条链路）后再动。