# DiPlay Geely · 博越L 竖屏车机 CarPlay 投屏

[English](docs/readme/README.en.md) · **简体中文** · [繁體中文](docs/readme/README.zh-TW.md)

✔ **主要目标：博越L 2023 款 · FX11 竖屏车机** · 参考验证：星越L 2025 款揽星（KX11） · v0.2.22.5 · GPL-3.0 开源 · 免越狱 · 免改装

把有线 / 无线 CarPlay 带进吉利博越L（FX11 平台）的竖屏车机：竖屏显示 CarPlay、方向盘按键直控、车速 / 续航 / 温度实时显示，并可将 CarPlay 地图投到仪表。

**在线网站**：[tianwenbro.github.io/DiPlay-GeeLy](https://tianwenbro.github.io/DiPlay-GeeLy/) · **下载**：[Releases](https://github.com/tianwenbro/DiPlay-GeeLy/releases/latest) · **问题反馈**：[Issues](https://github.com/tianwenbro/DiPlay-GeeLy/issues/new/choose)

![DiPlay home](docs/assets/home.png)

## 01 安装到博越L（三步上车）

1. **下载并安装两个 APK**：到 [Releases](https://github.com/tianwenbro/DiPlay-GeeLy/releases) 页下载，用 **U 盘**或 `adb install` 装进车机（车机浏览器无法安装）。**先装车桥，再装主应用，两包必须配套安装、缺一不可**——车桥负责读取博越L 的车速 / 续航 / 温度 / 档位等车辆属性，只装主应用会缺车况数据，只装车桥无法投屏。博越L 车机为银河OS / OneOS（Android 11），安装前需在车机设置中开启「允许安装未知来源应用」。
2. **配置车辆**：打开主应用，授予蓝牙 / 位置 / 麦克风权限；先在**设置 → 关于**连点版本号 7 次解锁开发者选项，再进入**设置 → 左侧「车辆」→ 车辆属性 → 车型属性配置**，选择 **博越L · FX11**（车桥内置 `boyue_l_fx11` profile）并**保存配置**；进入**「车辆扫描」**页点**右上角设置**，车桥连接状态显示 READY 即正常。
3. **连接 iPhone**：USB 数据线连接即插即用（首次 USB 连接前需按下方说明用 ADB 放行一次 VPN）。普通安卓会弹「VPN 连接请求」，博越L（银河OS / OneOS 车机）通常不弹这个框；无线方式先连车机内置热点、完成一次蓝牙配对，再按设置里的连接引导操作，**无线连接无需 ADB 授权**。

> ⚠ **博越L 用 USB 连接 CarPlay 必做：先用 ADB 放行 VPN（否则 USB 连不上 CarPlay）。**此操作**仅 USB 连接需要**，蓝牙/无线连接不需要这一步。首次 USB 连接之前，车机连电脑开启 ADB 调试并执行：
>
> ```
> adb shell appops set com.shihab.diplay ACTIVATE_VPN allow
> ```
>
> 如果用的是 ATV Tools 等**无线 ADB**（手机连车机），在其终端里执行（无需 adb shell 前缀）：`appops set com.shihab.diplay ACTIVATE_VPN allow`
>
> 执行一次即可长期生效。应用内连接帮助页也会显示这条命令，车桥若有车机 ADB 权限也会尝试自动授权；换装不同包名的版本后需对新包名再执行一次。

> **装过其他 DiPlay / 车桥？请先卸载再装。**本仓库主应用与上游原版 DiPlay 等改编版共用包名（`com.shihab.diplay`），签名不同，未卸载旧版会提示「应用未安装」；即使包名不同、能并存的其他版本，也会抢占 USB / 音频 / 无线连接导致冲突。卸载方法：车机「设置 → 应用管理」找到旧版逐个卸载，或用 `adb uninstall com.shihab.diplay` / `adb uninstall com.geely.desktop.vehicle.bridge`（其他版本以实际包名为准）。卸载会清除旧版配置，装好后按上面步骤重新配置一次即可；本仓库自己的版本之间可直接覆盖升级（签名一致）。

📘 **详细图文教程（含可读字段与排障表）**：[吉利安装说明（简体中文）](docs/user/GEELY-INSTALL.zh-CN.md)。博越L 与星越L 的安装步骤相同，区别在「车型属性配置」中选择的 profile 不同。

## 02 博越L 竖屏适配要点

- **竖屏渲染**：CarPlay 以竖屏窗口显示。**设置 → 显示** 可调分辨率、帧率、图标 / 文字大小与界面尺寸（界面尺寸只改 DiPlay 控件，不改 CarPlay 画面几何）。
- **旋转**：博越L 为固定竖屏，不需要「随屏幕旋转」；该选项（`carplay_rotation`）是给可转屏车机用的方形画面方案，开启后旋转时重绘而不重连，下次连接生效。
- **侧栏**：竖屏下侧栏默认位于屏幕底部，可在会话菜单中显示 / 隐藏，详见 [侧栏说明](docs/user/SIDE_PANEL.md)。
- **仪表 / HUD**：博越L 的仪表通道（DIM / 副屏）按实测机型标识（`FX11_LOW`）限定，相关开关默认关闭，需自行测试并自行对齐安全区域；详见 [兼容性说明](docs/user/COMPATIBILITY.md)。
- **无线热点**：博越L（FX11）原厂热点受 TBOX 权限隔离，无线优先使用车机自建热点；热点与连接细节见 [安装说明](docs/user/INSTALL.md) 与 [兼容性](docs/user/COMPATIBILITY.md)。
- **视图区域**：需要自定义画面安全区域时见 [视图区域](docs/user/VIEW_AREAS.md)。

## 03 下载与更新

| 文件 | 说明 |
|---|---|
| [Diplay-Geely-25-XingYue-L-v0.2.22.5.apk](https://github.com/tianwenbro/DiPlay-GeeLy/releases/download/v0.2.22.5/Diplay-Geely-25-XingYue-L-v0.2.22.5.apk) | 主应用（CarPlay 投屏） |
| [Geely-25-XingYue-L-Vehicle-Bridge-v0.2.22.5.apk](https://github.com/tianwenbro/DiPlay-GeeLy/releases/download/v0.2.22.5/Geely-25-XingYue-L-Vehicle-Bridge-v0.2.22.5.apk) | 车辆数据车桥（只读车速 / 续航 / 温度） |
| [SHA256SUMS.txt](https://github.com/tianwenbro/DiPlay-GeeLy/releases/download/v0.2.22.5/SHA256SUMS.txt) | 发布包校验和 |

> 产物名中的 `25-XingYue-L` 是历史命名（与当前目标车型无关），内容为同一套主应用；博越L 的适配在 `feat/geely-bridge` 分支继续推进。

升级直接覆盖安装即可保留配置（两包签名一致），**请勿卸载重装**（会丢配置）。历史版本与校验文件见 [Releases](https://github.com/tianwenbro/DiPlay-GeeLy/releases)。

## 04 适用范围

- **主要目标机型**：吉利博越L 2023 款（FX11 平台，约 13.2 英寸竖屏，银河OS / OneOS，Android 11）。
- **吉利车桥覆盖车型**：博越L FX11、银河 L6、星越L KX11、G636 等吉利系（车桥内置 4 份 profile，按车型自动识别或手选）。
- **参考验证机型**：星越L 2025 款揽星（KX11），v0.2.22.5 在该车机完成实车安装与验证；同平台能力可参考。
- 其他吉利 / ECARX 车机可以尝试安装，但未做完整验证；**非吉利车型请使用[上游原版 DiPlay](https://github.com/shihabal3amri/DiPlay)**。
- 不修改车机固件；首次 USB 连接需要一次 ADB 授权，无线连接不需要。

## 05 模块职责边界

主工程按「引擎 / 车辆 API / 应用壳 / 车辆桥」拆分，**依赖方向固定为 `app → engine`、`app → vehicle-api`、`engine → vehicle-api`；`vehicle-api` 不依赖任何仓内模块，`vehicle-bridge` 是唯一的实现方并依赖 `vehicle-api` 的契约**。新增代码必须落到对应层，禁止反向依赖和跨层调用。

| 模块 | 职责 | 允许依赖 | 禁止事项 |
|---|---|---|---|
| `engine/` | CarPlay / AirPlay 协议栈、IAP2 连接、USB / Wi-Fi / 蓝牙传输、音视频编解码与媒体管线、热点与无线协调、HUD 数据模型 | Android 平台、第三方库、`vehicle-api` | 不放 Activity / 页面、SharedPreferences 业务、车型判断；不引用 `app`；车型/固件差异只能经 `vehicle-api` 读取 |
| `vehicle-api/` | **不同车机固件的统一抽象**（只放契约）：车桥 AIDL（`IVehicleProperties`、`IVehicleSteeringCallback`）、typed client 门面（`VehicleBridgeClient`/`VehicleSteeringClient`/`VehicleProjectionClient`）、车型 profile 与探针 DTO | 仅 Android 平台 | 不含实现、UI、服务、资源、CarPlay；不依赖 `app` / `engine` / `vehicle-bridge` |
| `app/` | 唯一应用模块：全部页面与入口（`ui/shell/HomeShellActivity`、`ui/carplay/CarPlayHostActivity`、`ui/settings/DiPlayActivity` 等）、会话编排（`CarPlayController`）、前台 / 后台服务、车辆属性客户端、方向盘按键、诊断导出、设置持久化、全部资源、清单 / 权限、车机宿主（`androidx.car.app.projected`）、打包签名与版本 | `engine`、`vehicle-api` | 不承载协议实现；不被 `engine` / `vehicle-api` 反向依赖 |
| `vehicle-bridge/` | `vehicle-api` 契约的**唯一实现**：GD / OneOS 车辆 AIDL → 车速、续航、温度、档位等只读车辆属性；预置车型表在桥内，用来抹平不同车机固件差异 | Android 平台、`vehicle-api`（contract only） | 不含 CarPlay；不与主工程共享实现代码；只读、不写车辆设置 |
| `scripts/` | CI 与发布辅助脚本（公开树检查、下载统计、固件 action 映射） | — | 不承载应用逻辑 |
| `docs/` | 用户与开发文档；`docs/readme/` 多语言 README；`docs/assets/` 截图 | — | — |
| `.github/` | CI：`android.yml`（单测 + lint + 打包）、`release.yml`、`build-android-tv.yml`、`pages.yml`（构建 `docs/` 站点） | — | — |

**跨层约定**

- 页面之间 / 服务拉起页面统一走 `app` 内的类型化入口（`ui/nav/PageIntents.kt`，编译器可检查，不依赖 export 的 Intent filter）。
- 车辆属性只经 `vehicle-api` 的契约（车桥 AIDL `IVehicleProperties` + typed client）读取，`app` / `engine` 不绑定车桥服务、不 import `com.geely.desktop.vehicle.*`；方向盘/仪表等固件差异后续也收口到 `vehicle-api`（当前 `app` 仍保留 OneOS 方控 AIDL，待迁移，见路线图）。
- 车厂音频差异通过 `engine` 的 `FactoryAudioProfile` 接口注入，由 `app` 提供实现；`engine` 不感知车厂身份。
- 引擎层新增能力先加接口，再在 `app` 适配，最后才在页面暴露开关。
- 不要新增 `common` / `shared` / `utils` / `base` 之类的兜底模块（模块化已把这些目录合并）；新类型放哪一层必须在 PR 说明理由。
- 模块化改造（`shared → engine`、`common → app`、`vehicle-probe` 恢复为 `vehicle` 库）已于 2026-12-07 收口，`vehicle` 于 2026-12-09 更名为 `vehicle-api` 并收敛为纯契约模块，执行记录见 [模块化计划](docs/dev/MODULARIZATION-PLAN.zh-CN.md)。
- 包路径与模块边界一致：`engine` 的代码在 `com.shilapi.xcertplay.engine.*` 下（含 `media` / `hud` / `network` / `airplay` / `transport` 等子包），`vehicle-api` 的契约在 `com.shilapi.xcertplay.vehicle.api`（含 `.api.profile`），与 app 内 `com.shilapi.xcertplay.vehicle` 实现包分开，避免跨模块同包（split package）；app 保留根包 `com.shilapi.xcertplay` 作为组合根；车桥 AIDL 仍是 `com.geely.desktop.vehicle.properties`（AIDL 单一来源在 `vehicle-api`，桥模块不得再放副本）。
- `app` 内部按功能域分包（`core` / `platform` / `connection` / `session` / `cluster` / `input` / `vehicle` / `ambient` / `diagnostics` / `settings` / `integration` / `ui`），包根不再新增 .kt；`session`/`cluster`/`input` 再按职责拆子包（`core/video/media/service`、`hud/display/music/ui/service`、`wheel/carplay/steering/accessibility`），服务与纯逻辑分离；新增页面放 `ui/<域>/`，跨页跳转统一走 `ui/nav/PageIntents.kt` 的类型化入口，包表与约定见 [模块化计划](docs/dev/MODULARIZATION-PLAN.zh-CN.md#2026-12-08-app-包结构按功能域)。
- 车桥隔离（把车型差异继续从 `app` 收进车桥）仍在推进：`vehicle-api` 定义抽象、`vehicle-bridge` 实现，目标与迁移清单见 [车桥隔离改造计划](docs/dev/VEHICLE-BRIDGE-ISOLATION.md)。

## 06 构建与版本

- 本地构建（Windows 用 `.\gradlew.bat`）：

```sh
./gradlew :engine:testDebugUnitTest :app:testDebugUnitTest \
  :app:lintDebug :app:assembleDebug
```

- 版本号统一来自 [gradle.properties](gradle.properties) 的 `GEELY_VERSION_NAME`，主应用与车桥共用。
- 产物：`Diplay-Geely-25-XingYue-L-v<版本>.apk`（debug 为 `…-hud-test.apk`）与 `Geely-25-XingYue-L-Vehicle-Bridge-v<版本>.apk`。
- CarPlay 配件身份文件（`offline-mfi/identity.pk8`、`certificate.p7b`）与 release 签名密钥**不在仓库内**，需要本地自备；普通源码 / CI 构建默认不配置身份。构建细节见 [BUILD.md](docs/dev/BUILD.md)。
- 同步上游：`git fetch upstream && git merge upstream/main`。

## 07 文档

- 吉利适配：[吉利安装说明（简体中文）](docs/user/GEELY-INSTALL.zh-CN.md) · [车桥隔离改造计划](docs/dev/VEHICLE-BRIDGE-ISOLATION.md) · [模块化计划与执行记录](docs/dev/MODULARIZATION-PLAN.zh-CN.md)
- 通用（继承自上游，英文）：[安装与连接](docs/user/INSTALL.md) · [兼容性与排障](docs/user/COMPATIBILITY.md) · [隐私说明](docs/user/PRIVACY.md) · [从源码构建](docs/dev/BUILD.md) · 验证记录 · [第三方声明](docs/dev/THIRD_PARTY_NOTICES.md) · [安全策略](docs/dev/SECURITY.md)
- 显示相关：[侧栏](docs/user/SIDE_PANEL.md) · [视图区域](docs/user/VIEW_AREAS.md) · [设置说明（繁体中文）](docs/user/SETTINGS.zh-TW.md)
- 其他语言 README：[English](docs/readme/README.en.md) · [繁體中文](docs/readme/README.zh-TW.md)

## 08 来源与致谢

本项目基于 [shihabal3amri/DiPlay](https://github.com/shihabal3amri/DiPlay)（GPL-3.0），其上游源于 [xcertplay](https://github.com/shilapi/xcertplay)；主界面 / 设置与网站改编自 [DiAuto](https://github.com/shihabal3amri/DiAuto)（AGPL-3.0，许可见 `docs/licenses`）。

来源声明：吉利适配中的车辆属性读取（现 `vehicle-api` 契约 + `vehicle-bridge` 实现）、车辆地图投屏与吉利方控支持（现 `app`）、ECARX 热点读取与音频协调（现 `engine`）及方向盘配置上传接口，代码取自 [carlito12345/DiPlay](https://github.com/carlito12345/DiPlay) fork（GPL-3.0，同样基于 shihabal3amri/DiPlay），源码中的 `carlito |` 注释与车辆 profile 作者标记按许可要求予以保留。单独安装的 `vehicle-bridge` APK 为独立实现，不含该 fork 代码。

吉利相关新增：ECARX 原厂热点处理、吉利方向盘按键映射与按键识别、HUD / 仪表导航投屏及可编辑布局、全屏地图投至仪表、吉利音频路由，以及用于读取原厂车辆属性的车况桥接（契约在 `vehicle-api`、实现在 `vehicle-bridge`）。

## 09 免责声明

本项目为非官方第三方项目，与吉利汽车、亿咖通（ECARX）、苹果（Apple）无关联、未获其官方认可或授权。CarPlay 是 Apple Inc. 的商标。向车机侧载第三方应用可能影响车机稳定性、OTA 与整车质保，请自行评估。**请停车操作，行车安全第一**；应用显示的信息仅供参考，以车辆仪表与交通信号为准。软件按「现状」提供，不附带任何担保。

本项目仍非 Apple 认证产品，APK 内置从公开 Carlinkit 固件提取的实验性配件身份，详见[第三方声明](docs/dev/THIRD_PARTY_NOTICES.md)。仓库源码与公开源码包不含配件身份与 Android 签名密钥。
