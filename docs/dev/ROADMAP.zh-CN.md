# DiPlay 后续功能计划（2026-12-08 起）

> 背景：模块合并（app/engine/vehicle-api/vehicle-bridge）与界面重做已收尾，首页车辆卡已接车桥真实数据（9a99bb00）；`vehicle-api` 只放契约、实现全在 `vehicle-bridge`。
> 本计划按「上车可用 → 功能完整 → 干净可维护」排序，每个阶段都有可验收的产物。
> 状态标记：[ ] 未开始，[~] 进行中，[x] 已完成。

## 总览

| 优先级 | 工作流 | 目标 | 预估 | 依赖 |
| --- | --- | --- | --- | --- |
| P0 | 实车验证收尾 | 车辆卡字段确认、升级不丢配置 | 1 天 | 真车 + 车桥 |
| P0 | 设置项真实接线 | 所有设置项读写真实生效、重启保留 | 4 天 | CarPlayPicture/AirPlayPersistence/AudioChannel |
| P0 | 高级页剩余三件 | HUD 调参、诊断报告、在线更新迁到新 UI | 3 天 | 旧 DiPlayActivity 现有实现 |
| P0 | 删除旧 UI | 去掉 ui/settings/DiPlayActivity 与旧页 | 2 天 | 上两项完成 |
| P1 | engine 模块拆包 | :engine 按域拆包，保持 JNI 不变 | 2 天 | 无 |
| P1 | 连接与投屏可靠性 | 真 iPhone 无线/有线全流程稳定 | 4 天 | 真车 + iPhone |
| P2 | 体验与质量 | 翻译/大字体/无障碍/性能/测试 | 2 天 | P0 完成 |
| P2 | 发布流程 | release 校验脚本、回滚说明、CI | 1 天 | P0 完成 |

## 阶段 0：实车验证收尾（P0，1 天）

- [x] 首页车辆卡接车桥真实数据（`9a99bb00`）：`HomeVehicleSource` + `ProjectionVehicleReader` 推送，读不到时显示「车辆信息未连接」。
- [x] DIM 仪表导航卡片：开关实时生效 + 自测页（`1b3691de`，设置 → 显示 → 仪表与抬头 → HUD 抬头调参，可「发送测试卡片」）。
- [x] HUD 调参/仪表投影编辑器入口从「高级」移入「显示 → 仪表与抬头」（`fc69a6c9`）。
- [ ] 明天实车：确认 DIM 服务「已连接」并能收到测试卡片；CarPlay 导航时看转向/距离/路名/ETA 是否更新；**若只出文字不出箭头，记录 icon 编号**。
- [~] 车上验证首页车辆卡：车速、转速、空调、车内温度、车窗。
- [ ] 确认 HVAC TEMPERATURE_STATUS 其他状态码含义（当前仅 0=关，其余暂视为开）。
- [ ] 确认四个车窗编码是否统一 1=开（不同 FX11 固件可能不同）。
- [ ] 决定是否补字段：AMBIENT_TEMPERATURE（车外温度）、GEAR、MILEAGE、空调设定温度。
- [ ] 若字段不可读：用投影编辑器/VehicleProbeActivity 现场生成 binding（saveProfile），不改 APK。
- [ ] 升级验证：旧版本→新 release 覆盖安装后，配对/热点/主题/语言/缩放/HUD/方控/投影布局是否保留。
- [ ] 修 CarPlayControllerUsbServiceTest 的 `awaitClosed(2_000)` flake（改 5s 或轮询），恢复全量测试绿。

**验收**：车辆卡在真车显示真实数据；升级后配置不丢；全量单测绿。

## 阶段 1：设置项真实接线（P0，4 天）

目标：去掉“看起来能保存”的假设置，读写统一走持久层。

### 1.1 架构收敛（0.5 天）
- [ ] SettingsBackend 增加 setProgress(rowId, value)，并把 setChecked/setSegment/setValue/setProgress 的 Boolean 返回值接入 repository：失败时回滚 UI 并 toast。
- [ ] MockDiplayRepository 改名 DefaultDiplayRepository，把「读写偏好」拆到 SettingsStore、「连接编排」拆到 ConnectionCoordinator、「首页状态」拆到 HomeStateSource；Mock 仅留 test/debug。
- [ ] 单测：设置失败回滚、重启后保留。

### 1.2 显示 Tab（1 天，复用旧能力）✅ 2026-12-09

> 已完成：页面结构（画面 + 仪表与抬头）与 HUD/DIM 入口（fc69a6c9、1b3691de）；参数接线已完成。
- [x] 夜间亮度、白天亮度 → 新偏好 night_brightness/day_brightness（0..100），按主题应用到窗口 screenBrightness；
  不改 CarPlayPicture.BRIGHTNESS（投屏画面亮度归 CarPlayHost 的画面面板，避免两套百分比互相覆盖）。
- [x] 对比度 → CarPlayPicture.CONTRAST（0..200，默认 100，滑块按 /200 映射）；色温 → CarPlayPicture.WARMTH（暖 +40 / 标准 0 / 冷 -40）。
- [x] 屏幕方向 → Activity.requestedOrientation（自动/横屏/竖屏，存 ui_orientation）。
- [x] 息屏时间 → 页面自身定时（screen_sleep_minutes，默认 5 分钟；0=从不），到点把窗口亮度降到 0，触摸恢复。
- [x] 仪表盘音乐卡 dashMusic → ClusterMusicSettings.saveEnabled。

### 1.3 系统 Tab（0.5 天）✅ 2026-12-09
- [x] 24 小时制 → 状态栏时间格式（clock_24h；V2HomeScreen.clockText 之前恒 24h 的 bug 已修）。
- [x] 设备名称 → device_name（弹窗编辑，空值回退 Build.MODEL）；仅内部称谓，尚未同步蓝牙/热点广播名。
- [x] 存储空间 → StatFs 实时值（已用/总量），不再写死。
- [x] 恢复出厂设置 → AirPlayPersistence.resetAllLocalPreferences() 清空 xcertplay_airplay/carplay_picture/diplay 三个 prefs 并回默认首页与显示 Tab。

### 1.4 网络 Tab（0.5 天）
- [ ] 已接入设备数：热点模式读系统热点客户端数；P2P 用 WifiP2pManager.requestGroupInfo。
- [ ] 网关地址：WifiManager.dhcpInfo。
- [ ] P2P 名称/密码：WifiP2pManager 真实配置（需动态权限与失败回退）。

### 1.5 蓝牙 Tab（0.5 天）
- [ ] 蓝牙开关：BluetoothAdapter.enable/disable（无权限时跳系统设置）。
- [ ] 设备名/已配对数量：真实 BluetoothAdapter 数据；未授权时显示“需要权限”。

### 1.6 声音 Tab（0.5 天）
- [ ] 媒体/导航音频通道：AirPlayPersistence.load/saveMediaAudioChannel + load/saveNavigationAudioChannel + AudioChannelPreview 试听。
- [ ] 音量：AudioManager 媒体流（或现有车机音量桥接）。
- [ ] 开机音/按键音/UI 音效：接现有播放入口（若没有则先做开关+偏好，播放路径另立任务）。

### 1.7 连接 Tab（0.5 天）
- [ ] backHome（断开后返回首页）接入真实断开流程。
- [ ] defaultLink 影响首页主按钮与自动连接方式（USB/无线）。

**验收**：每个设置项改完重启仍在；UI 状态与真实行为一致；失败有提示且不假装成功。

## 阶段 2：高级页剩余两件（P0，2 天）

> HUD 调参基础版已完成（`1b3691de`，含 DIM 状态/发送测试卡片），入口已并入显示 tab（`fc69a6c9`）；
> 剩余增强（HUD 高度/纵向位置滑杆）随后并入同一页。

### 2.2 诊断报告（1 天）
- [ ] 迁移旧流程：收集 logcat/dumpsys/车辆/设置快照 → 预览 → 导出（SAF/Downloads）→ 上传（loadDiagnosticUploadEndpoint）→ 清理。
- [ ] 复用 DiagnosticExportStore、DiagnosticRedactor、诊断快照类；显示上传状态/失败原因。
- [ ] 验收：导出可分享、上传成功后服务端可查、日志脱敏。

### 2.3 在线更新（1 天）
- [ ] 检查更新（复用 latestRelease/checkForUpdates）、展示版本与更新说明。
- [ ] 下载（DownloadManager/FileProvider）→ sha256 校验 → 系统安装器（ACTION_VIEW）→ 失败/降级提示。
- [ ] 验收：真车可完成一次升级，配置保留（覆盖安装）。

## 阶段 3：删除旧 UI（P0，2 天）

- [ ] 盘点旧页：ui/settings/DiPlayActivity（约 9700 行）、ui/tools/{AdbCluster,BoardI2c,GeelyProjectionEditor,ImageCrop,SafeAreaEditor,SteeringControls,VehicleMapProjection,VehicleProbe}。
- [ ] 保留隐藏入口：AdbCluster（hidden，PageIntents）、BoardI2c（hidden，仅内核调试）、VehicleProbe（hidden）。
- [ ] 删除已被 Compose 页替代的旧页与其 strings（settings_* 等）、drawable/layout；同步移除 PageIntents 中不再需要的入口与 manifest 组件。
- [ ] 重建 app/lint-baseline.xml（旧页告警应大幅减少）；删除仅测旧页的 Robolectric 测试，保留行为测试并迁移到 Repository/VM 测试。
- [ ] 验收：:app:assembleDebug、:app:lintDebug、:app:testDebugUnitTest 全绿；无旧类引用；APK 体积下降。

## 阶段 4：engine 模块拆包（P1，2 天）

- [ ] 按域拆 :engine（当前 293 个 .kt 全在包根）：engine/airplay、engine/network、engine/transport、engine/media、engine/bluetooth、engine/internal。
- [ ] 保持 JNI 类包名 com.shilapi.xcertplay.{media,network,transport} 不变（native 符号绑定），只移动其余。
- [ ] 编译 + :engine:testDebugUnitTest（271 tests）绿；更新 CI/文档路径。
- [ ] 修 protocol → engine 历史命名后的文档与注释残留。

## 阶段 5：连接与投屏可靠性（P1，4 天）

- [ ] 真 iPhone 联调无线向导：真实蓝牙列表、车机热点模式、Wi-Fi Direct 模式、第 3 步会话启动。
- [ ] 状态机：正在连接/已连接/断开/失败原因在首页与设置页一致；CarPlayBackgroundSession 与 HomeUiState 同步。
- [ ] 自动重连：autoReconnect 生效，断连后重试预算与退避（WirelessStartupRetryBudget）。
- [ ] 异常路径：USB 拔插、权限拒绝、热点切换、蓝牙关闭、iPhone 锁屏/信任提示。
- [ ] 投屏体验：旋转、侧栏、多窗口、画面安全区在真车验证；LastConnectionProblem 展示与重试按钮。
- [ ] 验收：真车+真 iPhone 无线/有线均能连、断、重连；异常有明确提示。

## 阶段 6：体验与质量（P2，2 天）

- [ ] 翻译：lint MissingTranslation 清理（随旧页删除重扫），补 ja/zh-rTW 等；SettingsTranslationsTest 恢复强校验。
- [ ] 大字体/横屏/1:1/1440×1920 全页回归截图（首页、设置 6 Tab、高级、方向盘、投影、向导、USB、确认框）。
- [ ] 无障碍：TalkBack 标签、点击热区 ≥48dp、对比度检查。
- [ ] 性能：首页/设置每秒重组检查、车辆数据 1s 刷新不影响 60fps、冷启动时间。
- [ ] 测试补强：DefaultDiplayRepository/VM 单测覆盖向导分支与设置回滚；修 USB flake；测试包按新包结构重组。

## 阶段 7：发布流程（P2，1 天）

- [ ] assembleRelease 校验脚本：包名、versionCode/Name、签名证书、权限、sha256。
- [ ] release notes 模板与上车回滚说明（旧 APK、备份 diplay-settings.json）。
- [ ] CI：构建 release 并归档（可选，需签名密钥 secret 管理）。
- [ ] 更新 README.md 的发布段与 docs/dev/BUILD.md。

## 本周最小可交付（按 2026-12-09 进度更新）

1. 实车验证：车辆卡、DIM 导航卡片、HUD 测试卡片、升级后配置保留。
2. 显示 Tab 剩余项接真实持久化（亮度/对比度/色温/方向/息屏/音乐卡）。
3. 系统/网络/蓝牙/声音/连接 Tab 的真实读写（失败回滚 + toast）。
4. 修 USB 测试 flake，恢复全量测试绿；之后做诊断报告与在线更新，再删旧 UI。

## 风险与依赖

- 车桥授权（VEHICLE_BRIDGE 签名级）与 FX11 字段编码差异 → 需实车 + scanReport 现场确认。
- 部分设置无现成 API（息屏时间、热点设备数、P2P 配置、声音路由），需新增系统 API 调用与权限，存在车机 ROM 差异。
- 删除旧页时需同步清理 strings/drawable 与测试，lint baseline 会一次大改。
- 真 iPhone 联调依赖车辆与手机同时在场，安排整段时间。
- 发布升级必须同签名、versionCode 递增；debug 包不能用于车桥授权。
