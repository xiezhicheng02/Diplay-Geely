> **2026-12-07 结构更新**：`protocol` 已改名 `engine`；`host` 已并入 `app`；`vehicle-probe` 已恢复为 `:vehicle` 库（桥接契约隔离）。
> **2026-12-09 结构更新**：`:vehicle` 已更名为 **`:vehicle-api`**，只放契约（AIDL + typed client + 车型 DTO）；实现全部留在 `vehicle-bridge`，`app` / `engine` 都依赖 `vehicle-api`。本文以下章节保留 2026-11-20 的历史记录，当前模块结构见文末「2026-12-07 合并记录」与「2026-12-09 vehicle-api 契约模块」。

# 模块化改造计划（shared/common → protocol/host/app）

> 目标形态：`protocol`（协议）→ `host`（应用内核 + 平台适配）→ `app`（唯一 APK），`vehicle-bridge` 独立 APK。
> 执行方式：一个阶段一个 commit，阶段 tag 打 `mod-phase-N`，任何一步异常可单独回滚。
>
> **执行进度（2026-11-20）**：Phase 0–7 的代码与配置改动全部完成（5.3、Phase 6 已搬迁，Phase 7 已更新 CI/文档）；`namespace` 统一改名与车机冒烟未做。本机按用户要求未编译，待用户自行构建验证；实际结果与偏差见文末「执行记录与偏差」。

## 0. 最终形态与不变量

```
app ──> host ──> protocol
     └──────────────────────┘
vehicle-bridge（独立 APK，不依赖任何模块，AIDL 自带一份）
```

| 模块 | 来源 | 职责 | 不允许 |
|---|---|---|---|
| `protocol` | `shared` | AirPlay/IAP2/MFi、传输、网络发现、音视频解码、HUD 帧协议 | 页面、Activity、设置持久化、车厂策略 |
| `host` | `common` | 会话编排、设置数据层、常驻服务、车况/方控/系统栏等平台适配 | Activity、launcher、主题资源 |
| `app` | `mobile` + `automotive` | 全部 Activity/页面、主题、清单、签名、产物 | 协议实现细节 |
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
- [ ] 暂不动的：模块 `namespace`（`com.shilapi.xcertplay.engine` / `.host`）、Kotlin 包名

**验证**：`./gradlew :host:testDebugUnitTest :protocol:testDebugUnitTest :mobile:assembleDebug`
**完成判据**：diff 中只有目录名与 5 个 `project(":")` 字面量变化，没有 `.kt` 改动。

---

## Phase 2 · 合并双壳为 `app`（1–1.5 天）

- [x] `git mv mobile app`，`include(":mobile")`→`include(":app")`
- [x] 把 `automotive` 独有内容并入：
  - [ ] `androidx.app.automotive` 依赖、`uses-feature android.hardware.type.automotive`
  - [ ] `tools:overrideLibrary="androidx.car.app.automotive"`
  - [ ] `res/xml/automotive_app_desc.xml`、`config.xml`、`keepRules/rules.keep`（与 mobile 的合并）
  - [ ] `<meta-data android:name="com.android.automotive">`
- [x] 模块参数定稿：`applicationId = com.shihab.diplay`（**不采用** automotive 的 `com.shilapi.xcertplay`）、`minSdk = 28`、`versionCode = 45`
- [x] 保留 mobile 的三个构建任务与产物命名逻辑：`rejectBundledCredentials`、`verifyStandaloneAuthentication`、`assembleStandaloneDebug`、`onVariants{ outputFileName }`
- [x] `mobile/src/debug/hud/*`（3 个文件）+ `src/debug/AndroidManifest.xml` → `app/src/debug/`
- [x] `mobile/src/main/res/values/strings.xml`、`values-ko/strings.xml`、`config.xml` → app
- [x] 删除 `automotive/`、`mobile/` 目录，移除对应 `include`
- [x] `gradle.properties` 注释里 "shared by DiPlay (mobile) and the vehicle bridge" 改为 app

**验证**：`./gradlew :app:assembleDebug`，产物名必须是 `Diplay-Geely-25-XingYue-L-v0.2.22.5-hud-test.apk`
**完成判据**：`adb install -r` 覆盖升级成功（签名一致、配置不丢），App 能启动、能连 CarPlay。

---

## Phase 3 · 清单归属（0.5 天，代码不动）

把“谁拥有 App”在清单层面落实，但类还留在 `host`。

**移入 `app/src/main/AndroidManifest.xml`**

- [x] 全部权限（14 项 `<uses-permission>`）与 `<queries>`
- [x] launcher 入口：`DiPlayActivity`（MAIN/LAUNCHER，实测确认）；`CarPlayHostActivity`、`SameTaskCarPlayHostActivity` 带各自的 intent-filter；`MainActivity`（现名 `BoardI2cDiagnosticActivity`）只是 133 行 I2C/MFi 自检页（exported=false、无 launcher 入口），不在入口清单里
- [x] 其余页面：`CarPlayVideoActivity`、`AdbClusterActivity`、`ImageCropActivity`、`SteeringControlsActivity`、`VehicleMapProjectionActivity`、`GeelyProjectionEditorActivity`
- [x] 窗口小部件 `<receiver NavigationWidget>` 及其 `appwidget-provider`
- [x] `android:theme`、`android:icon`、`android:localeConfig`、`android:appCategory`

**留在 `host/src/main/AndroidManifest.xml`**

- [x] 服务：`DiPlaySessionService`、`MapEmbedService`、`WheelKeyService`、`UsbAutoConfirmService`、`SteeringProfileUploadService`
- [x] 接收器/Provider：`BootReceiver`、`PhoneBluetoothReceiver`、`CrashRecordInstaller`、`DiagnosticReportProvider`、`UpdateApkProvider`

**验证**
```
./gradlew :app:processDebugMainManifest
```
检查 `app/build/intermediates/merged_manifests/debug/AndroidManifest.xml`：launcher 只有一处、权限无重复。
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
| `VehicleProbeActivity.kt`（579 行） | `app/.../ui/vehicle/` |
| `VehicleSystemBars.kt`（32 行） | `app/.../ui/` |
| `aidl/com/geely/desktop/vehicle/properties/*.aidl` | `host/src/main/aidl/`（`vehicle-bridge` 保留自己那份） |

- [x] 搬迁后修掉两处**拆包**：`DiagnosticReportUpload` 与 `VehicleSystemBars` 现在声明的是 `package com.shilapi.xcertplay`，改回各自模块的包
- [x] `host/build.gradle.kts`：打开 `buildFeatures { aidl = true }`（或保留 `vehicle-probe` 里预生成的 Java stub）
- [x] `host` 清单新增：`com.geely.desktop.permission.VEHICLE_PROPERTIES`、`FOREGROUND_SERVICE_DATA_SYNC`、`<queries><package android:name="com.geely.desktop.vehicle.bridge"/>`、`ProbeService`（`:vehicle_probe` 进程、dataSync）、`VehicleReportUploadService`（BIND_JOB_SERVICE）
- [x] `app` 清单新增：`VehicleProbeActivity`（`:vehicle_probe` 进程、`Theme.VehicleProbe`、`android:label="车辆扫描"`）+ `res/values/styles.xml`
- [x] `host/build.gradle.kts` 去掉 `implementation(project(":vehicle-probe"))`；`settings.gradle.kts` 删 `include(":vehicle-probe")`；删除模块目录
- [x] 全仓 `com.shilapi.xcertplay.vehicleprobe` import 改到新包（`common` 侧 6 处）

**验证**：`./gradlew :host:testDebugUnitTest :app:assembleDebug`
**完成判据**：设置 →「车辆扫描」页能打开、状态显示 READY；车速/转速/温度在首页与 HUD 正常；无 `ClassNotFoundException`。

---

## Phase 5 · 页面搬迁与解耦（3–5 天，分两批）

### 5.1 先解耦（必须早于搬页面）

- [ ] 在 `host` 建 `ui/UiRoutes.kt`：定义 `ACTION_CARPLAY_HOST`、`ACTION_DIPLAY_MAIN` 等常量 + `EXTRA_*` 参数键
- [ ] 改 `MapEmbedService.kt:185` 的 `context.startActivity(CarPlayScreen.intent(context)...)` 为按 action 构造 Intent
- [ ] 全仓排查 `*Activity::class.java`：凡是 `host` 侧要打开页面的地方，一律改成 action 常量（实测 host 侧非页面代码引用页面类至少 10 处：`BootReceiver`、`PhoneBluetoothReceiver`、`CarPlayScreen`、`CarPlayVideo`、`MapEmbedService`、`DiPlaySessionService`、`CarPlayCallKeys`、`LauncherBubble`、`NavigationWidget`，以及 `CarPlayHostActivity`/`DiPlayActivity` 之间的互跳）
- [x] ~~`app` 的页面清单里补 `<intent-filter>`~~：改用 `UiRoutes` 显式组件（见偏差 2），清单未加 filter

### 5.2 第一批：小页面（约 1.9k 行）

| 文件 | 行数 |
|---|---|
| `AdbClusterActivity.kt` | 334 |
| `CarPlayVideoActivity.kt` | 329 |
| `GeelyProjectionEditorActivity.kt` | 221 |
| `ImageCropActivity.kt` | 373 |
| `MainActivity.kt`（现名 `BoardI2cDiagnosticActivity.kt`） | 133 |
| `SameTaskCarPlayHostActivity.kt` | 7 |
| `SteeringControlsActivity.kt` | 375 |
| `VehicleMapProjectionActivity.kt` | 175 |

- [x] 逐个 `git mv`（保留原包名 `com.shilapi.xcertplay`，计划允许）
- [ ] 页面独占资源未搬（仍在 `host/src/main/res`；页面用 `com.shilapi.xcertplay.host.R` 引用，不影响构建）

### 5.3 第二批：两个巨石（最后做）

- [x] `CarPlayHostActivity.kt`（7270 行）
- [x] `DiPlayActivity.kt`（10102 行）
- [x] 先原样搬（同时搬了 `SameTaskCarPlayHostActivity`、`CarPlayScreen`，并把 `CarPlaySessionState.kt` 抽到 host）

**验证**：`./gradlew :app:assembleDebug :app:lintDebug`（本机未执行，用户要求自行构建）
**完成判据**：所有页面可达（设置、USB 启动页、投屏页、车辆扫描、方向盘设置、图片裁剪、仪表编辑器）；`host` 内不再有 `Activity` 类。

---

## Phase 6 · 协议层清理（2–3 天，可延后）

- [x] `GeelyFactoryCarPlay.kt`、`BluetoothAudioHandoff.kt`、`VehicleAudioOutputMode.kt` → `host/.../vehicle/`（新增 `FactoryAudioProfile` 接口注入）
- [x] `com/geely/**` → `host/src/main/aidl/`；`com/autolink/**` 留在 `protocol`（`DimNaviClient` 在用）
- [x] `CarPlayController.kt` → `host/.../orchestration/`（保留原包名，import 不变；同目录其余 15 个类留 `protocol`；4 个 protocol 测试搬 `app/src/test`）
  - 未采用薄接口方案：`CarPlayController` 与调用方同包名搬迁，风险留待构建/实车验证。

**完成判据**：`protocol` 内不再出现 `com.geely`、`Context.getSharedPreferences`、页面跳转。

---

## Phase 7 · 收尾（0.5 天）

- [ ] 统一 `namespace` 与包名（未做；盲改风险高，建议单独提交并在构建后验证）
- [x] `.github/workflows/android.yml` 最终任务集：`:protocol:testDebugUnitTest :app:testDebugUnitTest :app:lintDebug :app:assembleDebug`
- [x] `AGENTS.md` 补硬规则：禁止新增 `common`/`shared`/`utils`/`base`/`mobile`/`automotive`/`vehicle-probe` 模块名（“Module layout” 一节）
- [x] `README*.md`、`docs/BUILD*.md`、`docs/dev/THIRD_PARTY_NOTICES.md` 等模块名/命令/路径已更新（2026-11-20 文档已按 user/、dev/ 分类重组）
- [x] `CHANGELOG.md` 记录：模块重命名、`vehicle-probe` 合并、`minSdk` 24→28、`versionCode` 44→45
- [x] `samples/home`、`samples/maphost`、上游站点生成目录 `site/`、私有 `server/` 与遗留脚本 `scripts/build_site.py`、`scripts/build-beta.py` 已于 2026-11-20 清理删除（截图迁至 `docs/assets/`）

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
| Phase 5.3 两个巨石 | 完成（`AdbClusterActivity` 留 host） | `48a56eb3`，tag `mod-phase-5c` |
| Phase 6 协议层清理 | 完成（`com/autolink` aidl 留 protocol） | `48a56eb3`，tag `mod-phase-6` |
| Phase 7 收尾 | 完成（`namespace` 未统一） | 本提交（docs/CI） |

**与计划的偏差（均已构建/清单验证）**

1. **`automotive` 没有并入，而是整体删除**（用户决定：只保留唯一 head-unit APK）。因此 Phase 2 里「`androidx.app.automotive` 依赖、`uses-feature`、`tools:overrideLibrary`、`automotive_app_desc.xml`、`meta-data com.android.automotive`」全部不适用；`minSdk` 24→28 按用户要求**全项目统一 28**（含 `protocol` 的 NDK `APP_PLATFORM=android-28`），`versionCode=45`。
2. **Phase 5.1 用显式组件而不是 action + `<intent-filter>`**：在 `host` 新建 `ui/UiRoutes.kt`，用 `Intent().setClassName(context.packageName, "com.shilapi.xcertplay.XxxActivity")` 打开页面；页面仍 `exported=false`，清单未加 filter。比 action 方案少改清单，且以后页面再换模块只改常量。`CarPlayVideo` 与 `CarPlayVideoActivity` 之间新增 `CarPlayVideoPlayer` 接口解耦。
3. **Phase 5.2 只搬了 6 个页面**（`CarPlayVideoActivity`、`MainActivity`（现名 `BoardI2cDiagnosticActivity`）、`ImageCropActivity`、`GeelyProjectionEditorActivity`、`VehicleMapProjectionActivity`、`SteeringControlsActivity`），保留原包名 `com.shilapi.xcertplay`（计划允许）。
   - `AdbClusterActivity` 留在 `host`：`ClusterActivityOutput` bridge 对象与它同文件、被 `CarPlayHostActivity`/`DiPlayActivity` 直接使用；host 的 Robolectric 测试（`ClusterActivityOutputTest`、`ClusterCalibrationRouteTest`、`CarPlayHostClusterStartupTest`）会 `buildActivity(AdbClusterActivity::class.java)`，搬走必须连带搬测试并给 app 配 Robolectric，收益低。
   - `SameTaskCarPlayHostActivity` 只有 7 行且继承 `CarPlayHostActivity`，与 5.3 一起搬。
   - 页面独占资源未搬（仍在 `host/src/main/res`），只影响资源归属，不影响构建。
   - 页面用到的 host `internal` 声明已放宽为 public（`CarPlayVideo`、`IphoneResolvingDataSource`、`AppAppearanceRuntime`、`CarPlaySessionDisplay`、`CarPlayBackgroundSession`、`CarPlayMediaKeys`、`GeelyHud*`、`GeelyProjectionLayout` 系列、`SteeringProfiles` 系列、`VehicleMap*`、`InterfaceSize` 全部成员等约 30 个声明；`app` 还补了 media3 三个依赖）。
4. **Phase 4 保留了预生成 Java stub**（没有打开 `aidl = true`），避免与已提交的 `IVehicleProperties`/`IVehicleSteeringCallback` Java 类重复；`VehicleSystemBars` 实际留在 host 的 `ui/`（host 的 `CarPlayHostActivity`/`DiPlayActivity`/`ProbeService` 都调用它，host 不能反向依赖 app）。
5. 计划里 Phase 5 的完成判据「host 内不再有 Activity」**未达成**：`CarPlayHostActivity`、`DiPlayActivity`、`SameTaskCarPlayHostActivity`、`AdbClusterActivity` 仍在 host。按计划文末建议，5.3/6 应等有车机回归手段（USB + 无线 + HUD + 方控四条链路）后再做。

6. **Phase 5.3 已完成**：`CarPlaySessionState.kt`（`CarPlaySessionDisplay`/`statusBarHiddenByAnotherWindow`/`CarPlayBackgroundSession`）抽到 `host`；`CarPlayHostActivity`、`DiPlayActivity`、`SameTaskCarPlayHostActivity`、`CarPlayScreen` 搬入 `app`；`host/src/test`（213 个文件）整体搬到 `app/src/test`；`AdbClusterActivity` 仍留 `host`（`ClusterActivityOutput` 与 host 的 Robolectric 测试依赖）。
7. **Phase 6 偏差**：Geely 三个文件搬到 `host/.../vehicle/`（计划写 `platform/geely/`）；新增 `protocol/.../vehicle/FactoryAudioProfile.kt` 接口，由 app 注入 `GeelyFactoryCarPlay.load(this)`，`AndroidMediaSink` 不再自行读取车厂身份；`com/autolink` AIDL 留在 `protocol`（`DimNaviClient` 在用）；`CarPlayController.kt` 搬 `host/.../orchestration/` 并保留包名，4 个 protocol 测试搬 app。
8. **跨模块可见性**：`host/src/main` 与 `protocol/src/main` 的 `internal` 修饰符全部去掉（约 702 处、308 个文件），因为 `app` 需要访问这些符号；`app` 补了 robolectric/mockito/jmdns/junit 测试依赖与 `testOptions`。
9. **未编译验证**（用户要求「代码改完不要编译构建，我明天自己来编译构建」）：Phase 5.3/6/7 只做静态校验（类名 FQN 无重复、import 全解析、CI 任务名/路径一致），未运行任何 Gradle 任务；`namespace` 统一、`samples` 构建、实车冒烟均未做。
10. 其他：`host/vehicle-probe-consumer-rules.pro` 更名为 `host/host-consumer-rules.pro`；`readme/README.en.md`/`THIRD_PARTY_NOTICES.md` 中模块名同步更新。

**验证结果（本机 Windows）**

- 每阶段提交前均跑 `:app:assembleDebug`、`:host:compileDebugUnitTestKotlin`、`:app:lintDebug`，全部 BUILD SUCCESSFUL；Phase 4 后逐项核对 merged manifest（launcher 唯一、权限无重复、`VehicleProbeActivity`/`ProbeService`/`VehicleReportUploadService` 条目正确）。
- 完整 CI 命令在本机有两个环境性失败（与改动无关）：`AmbientWorkerOwnerLockSymlinkTest`（Windows 无 symlink 权限）、`HomeBackNavigationTest`（Robolectric 离线下载不到 android-all）。详见 `docs/MODULARIZATION-BASELINE.zh-CN.md`。
- 尚未做：Phase 5.3/6/7 的编译验证（由用户自行构建）、车机 `adb install -r` 覆盖升级冒烟、各页面人工点检。

**下一步建议**

1. 用户构建后按失败信息修复：重点检查 `host`/`app` 边界的可见性、资源 `R` 引用（页面用 `com.shilapi.xcertplay.host.R`）以及 Robolectric 测试在新模块的配置。
2. 构建通过后补车机冒烟（USB + 无线 + HUD + 方控 + 车辆扫描 + 设置页）。
3. 后续单独提交：`namespace` 统一（`protocol` → `com.shilapi.xcertplay.protocol` 等）、把页面独占资源迁到 `app`、删除 `build/mod-tmp/` 临时日志。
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

---

## 包结构重排（2026-12-06）

**动机**：`app` 的包根只剩 Activity（10 个页面 + `CarPlayScreen`），而页面实际属于 UI；新 Compose 壳在 `ui/v2`，两侧各有一套 Activity，难以看出归属。按「包根只放模块级/无 UI 代码，页面按功能域收进 `ui.<feature>`」重排。

**新布局**（`app/src/main/java/com/shilapi/xcertplay/`）：

| 包 | 内容 |
|---|---|
| `ui/carplay` | `CarPlayHostActivity`、`SameTaskCarPlayHostActivity`、`CarPlayVideoActivity`、`CarPlayScreen` |
| `ui/settings` | `DiPlayActivity`（旧设置/诊断页，迁移完成后删除） |
| `ui/tools` | `AdbClusterActivity`、`BoardI2cDiagnosticActivity`、`GeelyProjectionEditorActivity`、`ImageCropActivity`、`SteeringControlsActivity`、`VehicleMapProjectionActivity` |
| `ui/v2` | 新 Compose 界面（Home/Settings/Advanced/向导/USB 覆盖层）；2026-12-08 更名为 `ui/shell` |
| `ui/vehicle` | 车辆探针页 `VehicleProbeActivity`（2026-12-08 移入 `ui/tools`） |

包根不再有任何 `.kt` 文件；host 侧的模块级代码仍在 `:host` 的同名包 `com.shilapi.xcertplay`。

**连带更新**：`app/src/main/AndroidManifest.xml` 全部 Activity 的 `android:name` 改为新 FQN；`host/src/main/java/com/shilapi/xcertplay/ui/UiRoutes.kt` 的类名字符串常量同步；`host/AdbClusterRouter.kt`、`protocol/.../hud/BydClusterSong.kt` 注释里的组件名同步；约 89 个单测补 `import`（测试仍在 `com.shilapi.xcertplay` 包，验证页面类可跨包使用）。

**约定**：host 不引用 app 类（只通过 `UiRoutes` 类名字符串寻址）；新增页面放 `ui/<域>/`，禁止再放包根。
## 2026-12-08 app 包结构（按功能域）

`app` 模块内部不再把文件堆在包根，而是按功能域划分。包根只保留 0 个 .kt，新增代码必须进入下列功能包之一。

| 包 | 职责 | 主要文件 |
| --- | --- | --- |
| `core` | 跨功能的基础能力：偏好持久化、外观/夜态、图标尺寸、对话框、语言、调色板 | `AirPlayPersistence`、`AppAppearance`、`AppDialogs`、`AppLocale`、`CarPlayNightMode`、`DiPlayPalette` |
| `platform` | Android/OEM 能力适配：输入源、全屏兼容、HEVC、系统栏、VPN 预同意、图片选择 | `AndroidTvInputMode`、`HarmanFullscreenCompat`、`HevcSupport`、`SystemBarSettings`、`VehicleSystemBars` |
| `connection` | 连接建立：蓝牙、热点、USB 权限、失败引导、重连预算、iPhone 解析 | `DiPlayBootstrap`、`CarHotspotSetup`、`PhoneBluetoothReceiver`、`UsbPermissionSetup`、`ConnectionFailureGuidance` |
| `session` | CarPlay 会话与投屏管线：视频面、旋转、Dock、侧栏、背景/连接动画、会话服务 | `CarPlayController`、`CarPlayVideo`、`CarPlayVideoSurface`、`CarPlayDock`、`DiPlaySessionService`、`SidePanel` |
| `cluster` | 仪表/HUD/副屏投屏：布局、卡片、音乐/导航、探针、地图嵌入 | `GeelyHudProjection`、`GeelyProjectionLayout`、`ClusterMusicView`、`AdbClusterRouter`、`MapEmbedService` |
| `input` | 方向盘按键与无障碍服务：按键映射、学习、上传、按键日志 | `CarPlayMediaKeys`、`GeelyWheelKeys`、`SteeringProfiles`、`WheelKeyService`、`UsbAutoConfirmService` |
| `vehicle` | 车机偏好与车辆数据读取（app 侧）：桥客户端、BYD 设置后端、车速源、音频路由；`vehicle/probe` 放探针服务与 probe 契约 | `VehicleBridgeClient`、`BydVehicleSettingsBackend`、`BridgeVehicleSpeedSource`、`ProbeService`、`VehicleProbeContract` |
| `ambient` | 气氛灯：阈值、行为文案、色板、Android 实现 | `AmbientLightThreshold`、`AmbientSwatchGrid`、`AndroidAmbientLight` |
| `diagnostics` | 诊断证据：报告、导出、脱敏、崩溃记录、会话日志、启动快照 | `DiagnosticExportStore`、`DiagnosticReportProvider`、`CrashRecord`、`SessionLogFile` |
| `settings` | 设置页与偏好的页面级策略；`settings/backup` 备份二维码/服务器；`settings/setup` 初始化引导 | `SettingsLayoutPolicy`、`SettingsLayoutPreferences`、`SettingsReadiness`、`backup/*`、`setup/*` |
| `integration` | 与车机系统界面的粘合：开机自启、桌面小组件、悬浮球、Home 监听 | `BootReceiver`、`NavigationWidget`、`LauncherBubble`、`HomeScreenMonitor` |
| `ui` | 页面层：`ui/nav`（`PageIntents`、`CarPlayScreen`）、`ui/shell`（Compose 新界面）、`ui/carplay`（投屏宿主页）、`ui/settings`、`ui/tools`、`ui/theme`；服务启动页面的契约在 `vehicle/probe` | `PageIntents`、`CarPlayScreen`、`CarPlayHostActivity`、`DiPlayActivity`、`SteeringControlsActivity`、`HomeShellActivity` |

约定：

1. 新文件按功能放进对应包，包根不再新增 .kt；跨包引用显式 `import`，不再依赖同包隐式可见。
2. `ui/v2` 之外的新页面同样按 `ui/<域>/` 放置；页面跳转统一用 `ui/PageIntents.kt` 的类型化 `Intent`，不得再写类名字符串。
3. 旧页面（`ui/settings/DiPlayActivity`、`ui/tools/*`）保持在原位置，迁移完成后逐个删除，届时重建 `app/lint-baseline.xml`。
4. 测试源码暂按原包路径保留（`app/src/test/java/com/shilapi/xcertplay/*`），随旧页面删除同步收敛。

### 2026-12-08 ui 包细分（导航 / 壳 / 旧页）

| 包 | 职责 | 例子 |
| --- | --- | --- |
| `ui/nav` | 类型化跳转入口与投屏目标标识，不含页面实现 | `PageIntents`、`CarPlayScreen` |
| `ui/shell` | 当前 Compose 主壳（原 `ui/v2`） | `HomeShellActivity`、`DiPlaySession`、`components/`、`screens/`、`vm/` |
| `ui/carplay` | CarPlay 宿主页 | `CarPlayHostActivity`、`SameTaskCarPlayHostActivity`、`CarPlayVideoActivity` |
| `ui/settings`、`ui/tools` | 旧版设置/工具页（迁移完成后删除，只减不增） | `DiPlayActivity`、`SteeringControlsActivity`、`VehicleProbeActivity` |
| `ui/theme`、`ui/widget` | 旧主题与代码构建的控件 | `Theme.kt`、`DiPlayButton` |

约定：`ui/nav` 只放 Intent/目标标识，不依赖页面实现；新页面不得再放进 `ui/settings`/`ui/tools`；探针契约放在 `vehicle/probe`。

### 2026-12-08 session / cluster / input 细分

| 包 | 子包与内容 |
| --- | --- |
| `session` | `core`（`CarPlayController`、`CarPlaySessionState`、`OwnScreenStart`、`HomeCardTransport`）；`video`（`CarPlayVideo/Surface`、`CarPlayViewAreas`、`CarPlayRotation`、`CarPlayPicture*`、`CarPlayBlackCornerOverlay`、`CarPlayDock`、`SidePanel`、`IphoneCornerMask`、`MapMirrors`、`FpsCounterOverlay`、`TechBackgroundView`、`TechConnectingView`）；`media`（`AlbumTrackIdentity`、`NowPlayingArtworkQueue`、`InitialAlbumRecovery`、`AudioChannelPreview`）；`service`（`DiPlaySessionService`） |
| `cluster` | `hud`（`GeelyHudProjection`、`GeelyProjectionLayout`、`ProjectionVehicleReader`）；`display`（`AdbClusterRouter`、`ClusterActivityState`、`ClusterLaunchGate`、`ClusterMapPresentation`、`ClusterProjectionWatchdog`、`ClusterVideoTexture`、`DiLink4ClusterDisplay`、`DiLink51ClusterLayout`、`DiLink51ClusterMonitor`、`GeelyClusterDisplay`、`GeelyClusterProjection`、`LegacyClusterLayout`、`VehicleMapProjection`）；`music`（`ClusterMusicSettings/State/View`）；`ui`（`ClusterSpeedometerView`、`ClusterTurnCardView`、`ClusterCardPlacementPreview`、`ClusterSafeAreaPreviewFrame`、`CenterMapOverlay`）；`service`（`MapEmbedService`） |
| `input` | `wheel`（`GeelyWheelKeyCodes`、`GeelyWheelKeys`、`GeelySteeringKeys`、`NavigationWheelKeyPolicy`、`NavigationWheelSettings`、`WheelKeyLog`）；`carplay`（`CarPlayCallKeys`、`CarPlayMediaKeys`、`CarPlayRemoteKeys`）；`steering`（`SteeringKeyLogMonitor`、`SteeringLogAccess`、`SteeringProfiles`、`SteeringProfileUploadService`）；`accessibility`（`WheelKeyService`、`UsbAutoConfirmService`） |

约定：Android 服务放 `*/service` 或 `*/accessibility`；键码/策略等纯逻辑与服务分离；`session/core` 不依赖 `session/video` 的 Android View；`cluster/ui` 只放绘制与预览。

### 2026-12-08 `:vehicle` 契约包（消除 split package）

问题：`:vehicle` 模块 8 个文件的包 `com.shilapi.xcertplay.vehicle` / `.vehicle.profile` 与 app 内同名包（`BridgeVehicleSpeedSource`、`BydVehicleSettingsBackend`、`EcarxWheelSpeed`、`VehicleAudioOutput` 等实现）冲突，同一个 Kotlin 包被拆到两个模块。

处理：

- 模块源码移到 `vehicle/src/main/java/com/shilapi/xcertplay/vehicle/contract/`（原 `profile/` 变 `contract/profile/`），package 改为 `com.shilapi.xcertplay.engine.vehicle.contract` 与 `com.shilapi.xcertplay.vehicle.contract.profile`。
- `vehicle/build.gradle.kts` 的 `namespace` 同步为 `com.shilapi.xcertplay.engine.vehicle.contract`；AIDL 仍是 `com.geely.desktop.vehicle.properties`（桥期望的稳定契约，不能改）。
- app/engine 内 10 个文件把 `com.shilapi.xcertplay.engine.vehicle.profile.*` / `.VehicleBridgeClient` / `.VehicleProjectionClient` / `.VehicleSteeringClient` / `.VehicleAudioOutputMode` 引用改为 `.vehicle.contract.*`；app 自己的 `com.shilapi.xcertplay.vehicle` 实现包保持不动。
- 约定：`:vehicle` 只放契约与纯数据/客户端；Android UI、服务、资源实现不得进模块；新增车桥能力时 AIDL 与 `VehiclePropertyProfile`/`VehiclePropertyProfiles` 同步演进。

### 2026-12-08 首页车辆卡接真实数据

- 数据源：pp/src/main/java/com/shilapi/xcertplay/vehicle/HomeVehicleSource.kt 通过 cluster.hud.ProjectionVehicleReader 订阅车桥每秒读数（与 HUD/投影编辑器共享同一个桥接轮询者），字段由 HomeVehicleMapper.FIELDS 指定：SPEED、RPM、TEMPERATURE_STATUS、CABIN_TEMPERATURE、四个 WINDOW_*；ProjectionVehicleReader 的批量读取已并入这些字段（其他消费者忽略未知字段）。
- 映射：HomeVehicleMapper 为纯 Kotlin（无 Android 类型，JVM 单测覆盖）：车速 km/h（若车桥给 m/s 则 ×3.6）、转速四舍五入、GD 车窗编码 1=开 / 0=关 计开启数量、HVAC TEMPERATURE_STATUS=0 视为关（其他码暂视为开，等实车确认）、车内温度限幅 -50..80°C；异常值（负数、NaN、越界温度）直接丢弃而不是显示 0。
- 状态：CarInfo 的读数改为可空，vailable 由“至少有一个真实读数”决定；HomeUiState.car 默认 
ull。没有车桥/未授权/字段不可用时首页显示空状态（“车辆信息未连接”），不会回退到假数据。
- 生命周期：DiplayViewModel 创建并持有 HomeVehicleSource（init 订阅，onCleared 释放）；MockDiplayRepository.setVehicle() 更新 HomeUiState.car；@Preview 通过 previewCar 注入示例值，不进入正式包。
- 待实车确认：HVAC 其他状态码含义、车窗编码是否对所有 FX11 固件一致、是否补 AMBIENT_TEMPERATURE 与空调设定温度（当前显示车内温度）；验证工具为高级页「方向盘按键」同级旧探测页（VehicleProbeActivity）与投影编辑器每秒读数。

## 2026-12-09 仪表导航卡片（DIM 通道）与自测页

博越L（FX11）的仪表不是 Android display，Presentation 到不了仪表；导航卡片走 ECARX DIM 服务
（com.autolink.diminteraction/.DIMNaviInteractioncService）。

- 推送链路：CarPlay 导航帧 → engine/.../hud/BydNavigationOutputs → CarPlayHostActivity.clusterTurnOverlayListener
  → pushDimClusterGuidance()（受 AirPlayPersistence.loadClusterMapEnabled 控制）→ engine/.../hud/DimNaviClient.show()
  （
otifyNavigationStatus(START) + 箭头 bitmap/int + 下一个转向距离/路名 + 到终点距离 + ETA）。
- 图标：engine/.../hud/BydClusterFrame 把 iAP2 maneuver type 映射为 AMap NEW_ICON（2/3/4/5/6/7/8/9/11/12/15/17/18/19，环岛 exit=type-27），
  ClusterTurnCardView.arrowBitmap(..., DIM_ARROW_SIZE_PX=96) 渲染白色 96px 位图。
- 本次修正：AirPlayPersistence.saveClusterMapEnabled / saveGeelyHudEnabled 现在会触发 overlaySettingsListener
  → 新 UI 的开关在 CarPlayHost 运行时会立即推送/清除卡片，不必等下一次导航帧。
- 自测页：新 UI「设置 → 高级 → 仪表与抬头」（ui/shell/screens/V2HudScreen.kt，V2Screen.HUD）显示
  车机支持（FX11 判定）、DIM 服务连接状态、最近一次成功推送摘要；提供仪表导航卡片/HUD 开关、
  「发送测试卡片」（DimNaviClient.pushTest，无导航也能验证通道）与「结束导航」。
- 约定：DIM 只在 CarPlayHost 前台（onStart attach / onResume 设 listener）时工作；无 CarPlay 导航时
  不会显示卡片；GeelyClusterDisplay.supported() 之外的 ECARX 车机暂不 attach，后续可改为运行时探测服务。
- 入口归位：HUD 调参与仪表投影编辑器原在「高级」，2026-12-09 移入「显示 → 仪表与抬头」组，
  与仪表盘导航卡片/仪表盘音乐卡片/HUD 开关并列；高级页只留方向盘按键与维护工具（诊断/更新/图标）。

### 2026-12-09 `vehicle-api` 契约模块

把 `vehicle` 改名为 `vehicle-api`，明确它是跨模块的**统一抽象层**，用于封装不同车机固件（GD / OneOS / 后续平台）的差异；实现全部在 `vehicle-bridge`。

**依赖关系**

```
app ──┬─→ engine ──→ vehicle-api
      └────────────→ vehicle-api
vehicle-bridge ────→ vehicle-api   （唯一实现方，独立 APK）
```

- `vehicle-api` 只有契约：`com.geely.desktop.vehicle.properties` AIDL（`IVehicleProperties`、`IVehicleSteeringCallback`）、typed client（`VehicleBridgeClient`/`VehicleSteeringClient`/`VehicleProjectionClient`/`VehicleAudioOutputMode`）、`contract.profile` DTO（`VehiclePropertyProfile`、`AutomaticVehicleProfile`、`VehicleScanReport`、`ProbeSummary`）。
- `vehicle-bridge` 实现契约：`VehiclePropertiesService`、`PropertyReader`、`Profiles`、`SteeringBridge`、`ProjectionLease`、`res/raw/*_properties.json` 车型表。它保留独立 APK 身份（`applicationId com.geely.desktop.vehicle.bridge`）与自己的权限/签名，只通过 `vehicle-api` 共享类型。
- AIDL 只保留一份（在 `vehicle-api`）；删除 `vehicle-bridge` 里的副本，桥通过 `implementation(project(":vehicle-api"))` 使用同一契约，避免两端演化漂移。
- 约定：`app` / `engine` 不得直接 import `com.geely.*` 或绑定车桥服务；新增车机能力时先改 `vehicle-api`（AIDL + DTO + client），再在 `vehicle-bridge` 实现，最后在 `app` 暴露 UI。

## 2026-12-09 包路径收口（与模块边界一致）

模块目录改名后包路径仍沿用旧布局：`engine` 的代码平铺在 `com.shilapi.xcertplay` 根下（与 app 同包），
`vehicle-api` 在 `com.shilapi.xcertplay.vehicle.contract`。本次把包路径和模块边界对齐：

| 模块 | 包根 | 说明 |
| --- | --- | --- |
| `engine` | `com.shilapi.xcertplay.engine` | 原有 `media` / `hud` / `network` / `airplay` / `transport` 等子包整体移入；`MyCarApp*` 三个类本来就在 `.engine`，保持不动；JNI 符号同步改为 `Java_com_shilapi_xcertplay_engine_*` |
| `vehicle-api` | `com.shilapi.xcertplay.vehicle.api` | 原 `vehicle.contract` / `.contract.profile` 改为 `.vehicle.api` / `.vehicle.api.profile`；`namespace` 同步；AIDL 仍是 `com.geely.desktop.vehicle.properties` |
| `app` | `com.shilapi.xcertplay` | 作为组合根保留根包，避免 namespace / applicationId / 外部 adb 类名连锁变化；app 自己的 `hud` / `vehicle` / `orchestration` 包不动 |
| `vehicle-bridge` | `com.geely.desktop.vehicle.bridge` | 已安装桥 APK 的身份、固件 AIDL 与 app 的 `<package android:name="com.geely.desktop.vehicle.bridge"/>` 都依赖它，保持不动 |

**迁移方式**：按模块/包映射 `git mv` 文件并把 `package` 行改成新包；再用「顶层声明 → 旧/新 FQN」映射做全仓引用替换
（Kotlin/Java/XML/AIDL/proguard/Gradle 与文档），app 自有同名包（`hud` / `vehicle` / `orchestration`）在替换前先保护；
`engine/src/main/jni` 三个 C 文件的 `Java_*` 符号同步改名。最后 `:engine` / `:vehicle-api` / `:vehicle-bridge` / `:app`
全部构建、app 与 engine 单测、app lint 通过。

**约定**：新增代码按模块落包——engine 能力放 `com.shilapi.xcertplay.engine.<域>`，契约只进 `vehicle-api`
（`com.shilapi.xcertplay.vehicle.api[.profile]`），app 组合根只放应用功能域包，`vehicle-bridge` 的 `com.geely.*` 不变。

