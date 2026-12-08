# DiPlay 文档索引

本目录是项目文档与 GitHub Pages 站点的根目录。文档按用途分组，**使用者文档**面向装车用户，**开发者文档**面向构建与维护者。

## 使用者文档 · [`user/`](user/)

| 文档 | 内容 |
| --- | --- |
| [吉利适配版安装指南（简体中文）](user/GEELY-INSTALL.zh-CN.md) | 博越 L / 星越 L 的下载、安装、车辆属性配置、竖屏适配与排障 |
| [安装与连接](user/INSTALL.md) · [繁體中文](user/INSTALL.zh-TW.md) | 通用安装、连接与常见问题（上游文档，适用于所有车型） |
| [连接设置](user/CONNECTION_SETUP.md) | USB / 无线连接方式、启动顺序与常见连接错误 |
| [已有热点接入](user/EXISTING_WIFI.md) | 手机热点 / 车机自建热点的接入方式 |
| [兼容性](user/COMPATIBILITY.md) | 已验证车型、社区反馈与车型标识 |
| [侧栏](user/SIDE_PANEL.md) | 侧边栏显示、位置与竖屏下的默认行为 |
| [视图区域](user/VIEW_AREAS.md) | 自定义画面安全区域、分屏与随屏旋转 |
| [音频缓冲](user/BUFFERED_AUDIO.md) | 音乐缓冲相关说明 |
| [设置说明（繁體中文）](user/SETTINGS.zh-TW.md) | 设置项说明 |
| [隐私](user/PRIVACY.md) · [繁體中文](user/PRIVACY.zh-TW.md) | 数据采集、上传开关与诊断报告 |

## 开发者文档 · [`dev/`](dev/)

| 文档 | 内容 |
| --- | --- |
| [构建](dev/BUILD.md) · [繁體中文](dev/BUILD.zh-TW.md) | 环境要求、模块与构建命令、产物位置 |
| [测试](dev/TESTING.md) | 单元测试、Robolectric 与测试约定 |
| [安全](dev/SECURITY.md) | 漏洞报告流程与安全边界 |
| [第三方声明](dev/THIRD_PARTY_NOTICES.md) | 上游代码、许可与来源 |
| [模块化改造](dev/MODULARIZATION-PLAN.zh-CN.md) | `engine` / `vehicle` / `app` / `vehicle-bridge` 的职责边界与改造记录 |
| [车桥隔离计划](dev/VEHICLE-BRIDGE-ISOLATION.md) | 把车型差异继续从 `app` 收进车桥的目标与清单 |
| [启动器 / 桌面组件接入](dev/LAUNCHER_INTEGRATION.md) | 外部启动器绑定 DiPlay 桌面组件的公开协议 |
| [繁体中文文案维护](dev/LOCALIZATION.zh-TW.md) | 翻译流程与检查脚本 |
| [配色与对比度](dev/THEME.md) | 深色 / 浅色两套 token、对比度实测值与使用规则 |
| [UI 重设计](dev/UI-REDESIGN.zh-CN.md) | 原型、V2 容器与迁移说明 |
| [后续功能计划](dev/ROADMAP.zh-CN.md) | 实车验证收尾、设置真实接线、高级页剩余迁移、删旧 UI、engine 拆包与发布流程 |

## 其他

- [`readme/`](readme/) — 各语言 README 翻译（English / 简体中文 / 繁體中文）。
- [`assets/`](assets/) — 文档截图、图标与下载计数 `downloads.json`。
- [`licenses/`](licenses/) — 第三方许可文本（DiAuto AGPL-3.0）。
- [`index.html`](index.html) — 网站首页；本站由 `.github/workflows/pages.yml` 以 Jekyll 构建本目录。

> 2026-11-20 的文档梳理删除了上游历史文档（逐版本发布说明、BYD 专项排查记录、审核报告、验证日志、旧站点生成物等）。如需追溯，可从 git 历史取回。
