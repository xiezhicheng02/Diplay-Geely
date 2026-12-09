> **2026-12-07 结构更新**：`host` 已并入 `app`，`protocol` 已改名 `engine`，`vehicle-probe` 已恢复为 `app` 侧的 `:vehicle` 库（`vehicle/src/main/...`）。
> **2026-12-09 结构更新**：`:vehicle` 已更名为 `:vehicle-api` 且只放契约；`app` / `engine` 依赖它，车桥实现移到 `vehicle-bridge`（桥也依赖 `vehicle-api`，不再自带 AIDL 副本）。下文路径是 2026-11-20 的历史快照。

> 模块化后说明（2026-11-20）：`vehicle-probe` 已并入 `host`（`host/vehicle`、`host/vehicle/profile`、`host/diagnostics`）与 `app`（`ui/vehicle/VehicleProbeActivity`）；下文路径是改造前快照，仅作历史记录。

# 车桥隔离改造计划

> 分支：`feat/geely-bridge`　状态：计划稿（未实施）
> 目标：主应用（DiPlay）不再包含任何「车型 / 固件」知识，所有车机侧能力与敏感操作经统一契约由车桥（GD Vehicle Bridge）提供；换车机 = 新增一个车桥实现 + 一份 profile，主应用零改动。

---

## 1. 现状盘点（已核实的事实）

### 1.1 体量与耦合

| 项目 | 数值 |
|---|---|
| 主应用 `common` + `shared` | 85,657 行 |
| BYD/DiLink 专属文件 | 6,190 行 |
| Geely/Ecarx 专属文件 | 2,240 行 |
| 车桥 `vehicle-bridge` 全部 | 1,515 行 |
| 车桥 profile | 4 份（`galaxy_l6` / `boyue_l_g636` / `boyue_l_fx11` / `xingyue_l_kx11`） |
| `Build.MODEL/DEVICE/PRODUCT` 判断 | 15 处 |

厂商判断在主应用各处的调用点数量（不含厂商专属文件自身）：

| 判断点 | 调用文件数 |
|---|---|
| `BydOutputSettings` | 97 |
| `DiLink51ClusterLayout` | 59 |
| `DiLinkGeneration` | 29 |
| `BydCluster*` | 15 |
| `GeelyFactoryCarPlay` | 14 |
| `DiLink4Cluster*` | 13 |
| `GeelyClusterDisplay` | 12 |
| `GeelyClusterProjection` | 7 |
| `EcarxHotspotReader` | 3 |
| `GeelyWheelKeys` | 2 |
| `GeelyHeadUnit` | 2 |

### 1.2 车桥已有的能力（v1 契约）

`vehicle-bridge/src/main/aidl/com/geely/desktop/vehicle/properties/IVehicleProperties.aidl`

```
getStatus / getModelIds / getPreset / getActiveProfile / saveProfile
readProperties / openProbeReport
registerSteeringListener / unregisterSteeringListener / getSteeringStatus
updateProjection / releaseProjection / getProjectionStatus
```

底层实现（`vehicle-bridge/src/main/java/com/geely/desktop/vehicle/bridge/`）：

| 文件 | 职责 |
|---|---|
| `Profiles.kt` | 4 个预设 + `R.raw.*_properties`，`schema=1`，`PROFILE_CHAINS = gd_vehicle_bridge / adapt_api / ecarx_service / direct_binder / ecarx_property_aidl / xui_ecarx_proxy / vhal_2_0` |
| `PropertyReader.kt` | 按 chain 读属性 |
| `SteeringBridge.kt` | OneOS `IInputManager` 租约 + binder death 回退 |
| `ProjectionLease.kt` | 仪表投屏租约（frameReady 才 entry） |
| `VehiclePropertiesService.kt` | `assertCaller()` :284 uid → 包名 → SHA-256 签名白名单 |
| `BridgeComponents.kt` | legacy `VehicleBridgeService`、`BridgeBootReceiver`、`AutoGrantPackageReceiver`、`SelfGrant` |

权限与进程：`VEHICLE_BRIDGE`(signature) / `VEHICLE_PROPERTIES`(normal)；`WRITE_SECURE_SETTINGS`、`CAR_CONTROL`、`CAR_TIRES`、`geely.oneos.permission.SERVICE`；服务跑在 `:vehicle_bridge` 进程。

主应用侧客户端：`vehicle-probe/src/main/java/com/shilapi/xcertplay/vehicleprobe/VehicleBridgeClient.kt`（`BRIDGE_PACKAGE = "com.geely.desktop.vehicle.bridge"`），当前只有 `common/src/main/java/com/shilapi/xcertplay/ProjectionVehicleReader.kt:54` 在用。
`vehicle-probe` 编译配置为 `buildFeatures { aidl = false }`，靠仓库内已生成的 `vehicle-probe/src/main/java/com/geely/desktop/vehicle/properties/IVehicleProperties.java` 编译。

### 1.3 现存问题（本次改造要消掉的）

1. **重复实现**：`common/src/main/java/com/shilapi/xcertplay/GeelyWheelKeys.kt`（150 行，自绑 `com.geely.inputservice`）与车桥 `SteeringBridge.kt` 功能重叠，两者都可能抢按键。
2. **猜显示器**：`GeelyClusterDisplay`（99 行）用 `device/product/model` 硬判 + `2880×1080` 猜；上周实车已证明 display 2 不是仪表屏，真正通道是 DIM。
3. **敏感操作留在主应用**：`SteeringKeyLogMonitor.kt:45` 跑 `logcat`、`shared/.../network/EcarxHotspotReader.kt:263` 调 `/system/bin/ip`、`shared/.../hud/BydCarPlayCall.kt:497` 用 `pidof`；manifest 仍声明 `READ_LOGS`、`WRITE_SETTINGS`、`PACKAGE_USAGE_STATS`、`SYSTEM_ALERT_WINDOW`。
4. **契约只有 properties/steering/projection**，仪表卡片、热点、launcher 图标、工厂开关都没有契约，只能在主应用里分车型写。
5. **AIDL 双份**：`vehicle-bridge/src/main/aidl/` 与 `vehicle-probe/src/main/aidl/` 各一份。**双份是既定设计**（每个车桥 APK 自带契约、互不依赖），但缺一致性校验，改一边忘另一边就会「桥连上但调用崩」。

---

## 2. 目标架构

```
┌───────────────────────────────────────────────┐
│ DiPlay 主应用（厂商无关）                       │
│  CarPlay/AirPlay 协议栈 · 解码 · 音频 · UI/浮层 │
│  ↓ 只依赖 capabilities 契约                   │
├───────────────────────────────────────────────┤
│ 能力契约层（AIDL v2，append-only）             │
├───────────────────────────────────────────────┤
│ 车桥 APK（按车型，可多实例共存）                │
│  properties · steering · cluster/hud ·         │
│  network · launcher · system                   │
└───────────────────────────────────────────────┘
```

**包名与分发**

| 车桥 APK | applicationId | 覆盖车型 |
|---|---|---|
| 吉利车桥 | `com.geely.desktop.vehicle.bridge` | 博越L FX11、银河 L6、星越L KX11、G636 等吉利系 |
| 比亚迪车桥 | `com.byd.desktop.vehicle.bridge` | DiLink 3/4/5 各车型 |

一个品牌一个 APK，内部用 `getModelIds` / `getPreset`（已有机制）按车型选 profile；权限与体积按品牌最小化，升级互不影响。

**分层原则**

- 主应用不出现 `Build.MODEL`、`ro.product.*`、车机包名、`/system/bin/*` 调用。
- 主应用不声明「只有车机能用」的权限（`WRITE_SECURE_SETTINGS`、`READ_LOGS`、`WRITE_SETTINGS` 等）。
- 车桥只做车机适配，不做 CarPlay 协议、不解码视频、不做 UI。
- 谁改车机系统状态谁持有权限：全部在车桥。

---

## 3. 契约设计（v2）

### 3.1 版本与兼容

- `contractVersion = 2`，`getStatus()` 里同时返回 `minimumApi = 28`（保留）与 `capabilities: List<String>`。
- **只加不改**：v1 的 13 个方法签名与顺序保持不变（AIDL transaction code 一旦发布不可重排；上周已因 `IDimNaviInteractioncService` 踩过这个坑）。
- 主应用按 `capabilities` 决定走桥还是本地降级；老桥（v1）连上后 capability 为空 → 主应用整条降级到本地实现。

### 3.2 能力分组（新增接口，均放 `com.geely.desktop.vehicle`）

| 接口 | 方法（草案） | 替代的主应用代码 |
|---|---|---|
| `IVehicleSteering` | `registerSteeringListener` / `unregister` / `getSteeringStatus` / `injectMediaKey(mediaKey:int)` | `GeelyWheelKeys.kt`、`GeelySteeringKeys.kt`、`CarPlayMediaKeys.kt` |
| `IVehicleCluster` | `getDisplays(): List<VehicleDisplay{role, w, h, fps, flags}>` / `showTurnCard(card)` / `clearTurnCard()` / `setClusterMode(mode)` | `GeelyClusterDisplay.kt`、`GeelyClusterProjection.kt`、`hud/DimNaviClient.kt`、`ClusterMapPresentation.findDisplay` |
| `IVehicleNetwork` | `getHotspotState()` / `setHotspotMode(mode)` / `getWifiP2pState()` | `network/EcarxHotspotReader.kt`、`WirelessHotspotMode` 分支 |
| `IVehicleLauncher` | `pinShortcut(package, activity, label)` | oneOS `shortcutEntity` 方案 / `requestPinShortcut` |
| `IVehicleSystem` | `setFactoryCarPlay(enabled)` / `setSystemBars(mode)` / `getDeviceInfo()` | `GeelyFactoryCarPlay.kt`、`VehicleSystemBars.kt`、`GeelyHeadUnit.kt` |

`VehicleDisplay.role` 取值：`MAIN` / `INSTRUMENT` / `HUD` / `PASSENGER` / `UNKNOWN`——由车桥判断，主应用不再按分辨率猜。

### 3.3 权限

- 保持 `VEHICLE_BRIDGE`(signature) + 运行时 SHA-256 白名单（`VehiclePropertiesService.assertCaller()`）。
- 新增能力**只加方法不加权限**，避免装车时又要 `pm grant`。
- 车桥新申请的权限（`WRITE_SECURE_SETTINGS`、`READ_LOGS` 等）在 `BridgeComponents.kt` 的 `SelfGrant` 里统一申请，主应用 manifest 相应删除。

---

## 4. 迁移清单

> 每项都可独立合入、独立回滚。`P` 列对应第 5 节阶段。

| 编号 | 迁移内容 | 当前位置 | 目标 | 调用点 | 风险 | 验收 |
|---|---|---|---|---|---|---|
| M1 | 车型识别 | `shared/src/main/java/com/shilapi/xcertplay/network/GeelyHeadUnit.kt`（36 行）+ 15 处 `Build.*` | 桥 `getStatus().model` + `capabilities` | Geely/Y 系列共 4 文件 | 老桥无 model → 降级 | 装桥后主应用无 `Build.MODEL` 判断 |
| M2 | 方向盘按键 | `common/src/main/java/com/shilapi/xcertplay/GeelyWheelKeys.kt`（150）+ `shared/.../GeelySteeringKeys.kt`（52）+ `common/.../CarPlayMediaKeys.kt:126` | `IVehicleSteering`，复用桥 `SteeringBridge.kt` | 3 文件 | 双实现抢按键 | 实车按键逐键验证；桥未装时本地实现生效 |
| M3 | 仪表导航卡片 | `common/.../GeelyClusterDisplay.kt`（99）、`GeelyClusterProjection.kt`（168）、`shared/.../hud/DimNaviClient.kt`（166）、`ClusterTurnCardView.glyphResOf/arrowBitmap` | `IVehicleCluster.showTurnCard`，DIM 推送整体移入桥 | 12 + 7 + 4 文件 | DIM AIDL transaction code | 实车仪表出现转向卡 + 剩余距离 |
| M4 | 显示器发现 | `common/.../ClusterMapPresentation.kt findDisplay`（分辨率硬判） | `IVehicleCluster.getDisplays()` | 3 文件 | 别把 display 2 当仪表 | `role=INSTRUMENT` 由桥给出，主应用不再比对 2880×1080 |
| M5 | 热点 / 无线 | `shared/.../network/EcarxHotspotReader.kt`（397）、`shared/src/main/java/com/shilapi/xcertplay/orchestration/CarPlayRuntimeConfig.kt:21`（`WirelessHotspotMode`）、`shared/src/main/java/com/shilapi/xcertplay/network/WifiScanPause.kt` | `IVehicleNetwork` | 5 文件 | 热点被固件锁 2.4G | 手机连车机热点成功 |
| M6 | 桌面图标 | 无（上周临时插 `launcher_oneos.db.shortcutEntity`，不持久） | `IVehicleLauncher.pinShortcut` | 新 | oneOS 不认 pinned shortcut | 重启后图标仍在 |
| M7 | 工厂 CarPlay 开关 | `shared/.../vehicle/GeelyFactoryCarPlay.kt`（109） | `IVehicleSystem.setFactoryCarPlay` | 7 文件 | 写 secure settings 权限 | 关闭后原厂 CarPlay 不起 |
| M8 | 系统栏 / 沉浸 | `vehicle-probe/src/main/java/com/shilapi/xcertplay/VehicleSystemBars.kt` | `IVehicleSystem.setSystemBars` | 4 文件 | 状态栏被遮挡 | 主屏/仪表各角色显示正常 |
| M9 | 敏感命令 | `SteeringKeyLogMonitor.kt:45`(logcat)、`EcarxHotspotReader.kt:263`(ip)、`BydCarPlayCall.kt:497`(pidof) | 桥内执行，主应用只收结果 | 3 文件 | 权限申请失败 | 主应用 manifest 无 READ_LOGS |
| M10 | 主应用权限收缩 | `common/src/main/AndroidManifest.xml` | 除 `SYSTEM_ALERT_WINDOW` 外，`READ_LOGS`/`WRITE_SETTINGS`/`PACKAGE_USAGE_STATS` 移交车桥 | — | 漏删导致安装后权限缺失 | `aapt2 dump permissions` 只剩媒体/网络/蓝牙类 + 悬浮窗 |
| M11 | 探针/诊断 | `vehicle-probe/.../ProbeService.kt`、`VehicleScanReport.kt`、`DiagnosticExportStore.kt` | 车桥采集，主应用展示 | 6 文件 | 报告格式变化 | 诊断页数据不丢 |
| M12 | BYD/DiLink 拆分（大件） | 6,190 行（`DiLink51ClusterLayout`、`DiLink4Cluster*`、`BydOutputSettings`、`BydCluster*`） | 独立 `bridge-byd` 变体，或维持本地但走同一契约 | 97+59+29+13+15 | 无实车可测 | 仅编译通过 + 已有 BYD 用户不回归（放到最后） |

### 不迁移的内容

- CarPlay / AirPlay 协议栈、iAP2 通道、媒体解码与音频管线（`AndroidMediaSink.kt`、`MediaAudioBuffer.kt`）。
- UI 层：`CarPlayHostActivity`、`ClusterMapPresentation` 的绘制、设置页。
- `maphost` / `home` 两个 sample 模块。
- 车辆属性**读取**已有契约，保持；只迁移新增的「写」类能力。

---

## 5. 分阶段实施

### P0 基础设施（不改任何行为）

1. **AIDL 保持「每个车桥模块各自一份」**（不抽公共模块）：
   - 主应用侧：`vehicle-probe/src/main/aidl/com/geely/desktop/vehicle/`（客户端）
   - 车桥侧：`vehicle-bridge/src/main/aidl/com/geely/desktop/vehicle/`（服务端）
   - 两边的 `IVehicleProperties.aidl` / `IVehicleSteeringCallback.aidl` / 新增能力 AIDL 必须**逐字节一致**（包名、方法、顺序）。
   - P0 增加校验：`./gradlew checkAidlParity`（Gradle task）或 `scripts/check-aidl-parity.sh`，对两份文件做 `diff`，CI/提交前跑。
   - 理由：车桥是独立 APK，不该依赖主应用模块；每个桥自带契约，换桥/多品牌桥互不影响。
2. 新增 `shared/src/main/java/com/shilapi/xcertplay/bridge/`：
   - `VehicleBridgeGateway`（门面：`capability(name)`、`steering()`、`cluster()`、`network()`、`launcher()`、`system()`）
   - `VehicleCapabilities`（bitmask + 名称常量）
   - `LocalFallback*`（把现有 `GeelyWheelKeys` / `GeelyClusterDisplay` 等包成「本地实现」）
3. 所有厂商入口改成 `gateway.x() ?: LocalFallback.x()`，行为与现在完全一致。
4. 开关：pref `bridge_impl = auto | local | bridge`（默认 `auto`）。

**验收**：`./gradlew :common:compileReleaseKotlin :mobile:assembleRelease` 通过；实车功能与改造前一致（方向盘、仪表卡片、热点）。

### P1 方向盘迁移（M2、M1）

- 桥实现 `IVehicleSteering`，主应用 `GeelyWheelKeys` 退化为 `LocalFallback`。
- 保证同一时刻只有一个实现消费按键（gateway 里加互斥 + 租约）。
- **验收**：上一曲/下一曲/播放暂停/音量/语音，逐键验证；桥被 `force-stop` 后自动回到本地实现。

### P2 仪表通道迁移（M3、M4）

- `DimNaviClient` 整体移入桥（AIDL 顺序原样保留），主应用只调 `showTurnCard(card)`。
- `getDisplays()` 返回 `role`，主应用删除 `GeelyClusterDisplay.matches()` 的分辨率判断。
- **验收**：实车仪表出现 57 米 / 进入海浦路 / 剩余里程卡；断开重连后自动恢复。

### P3 网络 / launcher / 系统类（M5、M6、M7、M8、M9、M10）

- 热点探测与切换、图标固定、工厂开关、系统栏、logcat/ip/pidof 全部搬进桥。
- 主应用 manifest 删权限。
- **验收**：手机连车机热点出 CarPlay 画面；桌面图标冷启动仍在；`aapt2 dump permissions` 只剩必需项。

### P4 清理与文档（M11）

- 探针迁到桥，文档收尾。

### P5 BYD 迁移（M12，**独立分支，不在本分支做**）

- 单独开一个分支（建议 `feat/bridge-byd`），把 6,190 行 BYD/DiLink 代码整体迁进 `com.byd.desktop.vehicle.bridge`。
- 前置：P0 契约稳定后再开，否则两边同时改契约容易冲突。
- 验收：有 BYD 实车前只做编译 + 单元测试，不做实车承诺。
- 更新 `docs/COMPATIBILITY.md`、`docs/INSTALL.md`、`docs/BUILD.md`：新增「车桥与主应用版本对应表」。

---

## 6. 兼容与灰度

| 场景 | 行为 |
|---|---|
| 桥未安装 | gateway 检测 bind 失败 → 全量 `LocalFallback`，功能不退化 |
| 桥是 v1（无 capabilities） | 只启用 properties/steering/projection，其余走本地 |
| 桥多装（Geely + BYD） | 按 `getStatus().model` 与当前车机属性匹配，只绑定一个 |
| 改造期双实现 | `bridge_impl` 开关切 `local` 即回到旧路径，无需回滚代码 |

灰度顺序：FX11 实车 → G636/KX11 → BYD（有实车再动）。

---

## 7. 测试与验收

**编译**

```bash
./gradlew :shared:compileReleaseAidl :common:compileReleaseKotlin
./gradlew :mobile:assembleRelease
./gradlew :vehicle-bridge:assembleRelease
```

**实车脚本**（沿用 `~/car-adb/` 里现有脚本）

```bash
adb -s 97060cc8 shell dumpsys activity services com.geely.desktop.vehicle.bridge   # 桥是否被绑
adb -s 97060cc8 logcat -s DiPlay-Bridge DiPlay-DimNavi DiPlay-WheelKeys            # 通道日志
adb -s 97060cc8 exec-out screencap -d <N> > /tmp/shot.png                          # 仪表/主屏
```

**回归清单**：无线 CarPlay 连接、音频 5 分钟无 rebuffer、方向盘全键、仪表卡片、倒车影像、HUD 抬头显示、桌面图标。

---

## 8. 风险与对策

| 风险 | 对策 |
|---|---|
| AIDL transaction code 重排导致老桥崩溃 | 只 append；CI 加 `aidl` 方法顺序 diff 检查 |
| 双实现同时消费按键 | gateway 租约 + 单实现开关；迁移期先关本地实现再开桥 |
| 桥进程被系统杀 | `VehiclePropertiesService` 已有 binder death 回调；主应用监听到 `onServiceDisconnected` 立即切本地 |
| 签名白名单导致绑定失败 | `assertCaller()` 失败时桥记日志并返回空，主应用降级；装车脚本校验 SHA-256 |
| 车桥权限申请失败 | `SelfGrant` 失败不阻塞，能力降级并在诊断页标红 |
| 迁移期两套代码双写状态 | 明确「写操作只有一处」，gateway 内做断言 |

---

## 9. 回滚

- 每个阶段一个独立 commit（`refactor(bridge): Pn ...`），可单点 revert。
- 运行期回滚：`bridge_impl=local`，无需重装。
- 车桥可保持安装不影响主应用。

---

## 10. 文件落位

| 路径 | 内容 |
|---|---|
| `docs/VEHICLE-BRIDGE-ISOLATION.md` | 本计划 |
| `vehicle-probe/src/main/aidl/...`、`vehicle-bridge/src/main/aidl/...` | 契约副本（各自一份，P0 加 parity 校验） |
| `shared/src/main/java/com/shilapi/xcertplay/bridge/` | 门面 + 本地实现 + 能力协商 |
| `vehicle-bridge/src/main/java/.../bridge/` | 各能力实现 |

---

## 11. 决策记录

| 决策 | 结论 | 日期 |
|---|---|---|
| BYD 是否走桥 | **走桥**，但**不在本分支**；后续新建 `feat/bridge-byd` 专门迁移 | 2026-12-05 |
| AIDL 归属 | **不抽公共模块**：每个车桥模块各自一份 AIDL，两边内容保持一致；P0 加 parity 校验脚本 | 2026-12-05 |
| 车桥包名 | 按品牌划分，同品牌多车型合一个 APK：`com.geely.desktop.vehicle.bridge` / `com.byd.desktop.vehicle.bridge` | 2026-12-05 |
| `SYSTEM_ALERT_WINDOW` | **方案 A**：留在主应用（悬浮窗属 UI 能力，不搬进车桥），见 §12 | 2026-12-05 |

## 12. `SYSTEM_ALERT_WINDOW`：已决策方案 A（留在主应用）

### 它是什么

Android 的「特殊权限」之一，中文名**显示在其他应用上层**。有了它，应用可以用 `WindowManager` + `TYPE_APPLICATION_OVERLAY` 在**别人（包括桌面、导航、原厂 UI）之上**画自己的窗口。它不是运行时权限，用户要去系统设置里手动开；adb 可代开：

```bash
adb shell appops set com.shihab.diplay SYSTEM_ALERT_WINDOW allow
```

### 主应用现在用它做什么

| 功能 | 位置 | 说明 |
|---|---|---|
| HUD 抬头显示投影 | `common/src/main/java/com/shilapi/xcertplay/GeelyHudProjection.kt:251` | 往风挡 HUD 区域画导航箭头/距离 |
| 车辆地图投影卡 | `common/src/main/java/com/shilapi/xcertplay/VehicleMapProjection.kt:205` | 桌面/仪表浮动地图卡 |
| 中控地图悬浮卡 | `common/src/main/java/com/shilapi/xcertplay/CenterMapOverlay.kt:100` | 覆盖在原厂 UI 上的小地图 |
| 桌面快捷气泡 | `common/src/main/java/com/shilapi/xcertplay/LauncherBubble.kt:278` | 常驻悬浮入口 |
| 权限引导 | `UsbPermissionSetup.kt:22`、`CarHotspotSetup.kt:25` | 检查并引导开权限 |

### 三种处理方式

| 方案 | 做法 | 代价 |
|---|---|---|
| **A. 留在主应用（已采用）** | 悬浮窗是 UI 能力，不是车机适配，仍由主应用持有 | 主应用保留这一条权限 |
| B. 完全交给车桥 | 车桥画浮层 | 车桥无法画主应用的 View/视频 Surface；内容只能降级成纯文字卡片，或跨进程传 Surface/Bitmap（性能差） |
| C. 拆开 | 简单信息卡由车桥画，复杂内容留主应用 | 两套窗口管理并存，层级与遮挡关系容易乱 |

**决策：A。** 界线是「车桥管车机有什么、能给什么；主应用管画什么、怎么画」。`READ_LOGS` / `WRITE_SETTINGS` / `PACKAGE_USAGE_STATS` / `CAR_CONTROL` 属于前者，继续迁往车桥；`SYSTEM_ALERT_WINDOW` 属于后者，留在主应用。

**因此主应用最终保留的权限**：`SYSTEM_ALERT_WINDOW` + 媒体/网络/蓝牙类常规权限；不再保留 `READ_LOGS`、`WRITE_SETTINGS`、`PACKAGE_USAGE_STATS`、`WRITE_SECURE_SETTINGS`。

验收命令：

```bash
adb -s 97060cc8 shell appops get com.shihab.diplay SYSTEM_ALERT_WINDOW
adb -s 97060cc8 shell dumpsys window windows | grep -i "TYPE_APPLICATION_OVERLAY"
```

M10（主应用权限收缩）据此执行：只删去车桥接手的那几项，**`SYSTEM_ALERT_WINDOW` 不动**。
