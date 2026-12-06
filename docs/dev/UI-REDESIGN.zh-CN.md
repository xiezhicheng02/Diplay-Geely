# DiPlay 界面重做（Compose + MVVM）

本文档记录用 Kotlin Compose 重做 DiPlay 未连接界面的目标、范围、架构与分阶段计划。
参考原型：`build/proto/`（本地基准，不入库；`portrait.*` 与 `landscape.*` 为同一套响应式设计）。

## 目标

- 用 Compose 复刻原型的**未连接界面**：首页（待机/已连接待机两种状态）、设置页（6 个 Tab）、
  无线连接向导（3 步）、USB 启动页、确认对话框（断开连接/恢复出厂）。
- CarPlay 投屏页（手机渲染的车机画面）继续用现有实现，本次不动。
- 最终目标是**替换全部现有界面**；本轮先完成 UI，功能逐步接线，接线完成后再切换默认入口并移除旧界面。

## 架构

- 单 Activity（`ui.HomeShellActivity`）+ Compose；页面导航用 sealed `Screen` 状态机，暂不引入 navigation-compose。
- MVVM：`HomeViewModel` / `SettingsViewModel` / `WizardViewModel` 暴露 `StateFlow<UiState>`；
  数据来自 `HomeRepository` 接口，当前实现为内存 Mock（`MockHomeRepository`），后续替换为真实服务。
- 目录（`app-headunit/src/main/java/com/shilapi/xcertplay/ui/`）：
  - `design/`：`V2Colors`、`V2Dimens`、`V2Theme`、`V2Icons`
  - `model/`：UI 状态模型
  - `data/`：Repository 接口与 Mock
  - `vm/`：ViewModels
  - `components/`、`HomeScreen.kt`、`SettingsScreen.kt`、`WizardScreen.kt`、`UsbScreen.kt`、`ConfirmDialogs.kt`
- AS 规范：包结构清晰、资源走 strings（`v2_` 前缀，默认英文 + `values-zh-rCN` 中文）、
  ViewModel 不持有 Context、Compose 组件无副作用、`@Preview` 仅 debug 工具使用。

## 设计令牌

原型 CSS 变量映射到 `V2Colors`（深/浅两套）：`background`、`surface`、`surface2`、`surface3`、
`stroke`、`strokeStrong`、`panel`、`panel2`、`text`、`text2`、`text3`、`accent`、`accent2`、
`accentSoft`、`ok`、`danger`、`cyan` 及对应 soft 色、`scrim`。
尺寸用 `V2Dimens`：把原型 `clamp(min, N cqw/cqh, max)` 换算为 `maxWidth/100`、`maxHeight/100`
后 clamp；由 `BoxWithConstraints` 提供。

## 响应式

同一套布局适配横竖屏：宽度 < 高度为竖屏（单列、底部入口），宽 > 高为横屏（Hero 与入口分栏）。
状态栏、卡片间距、字号随屏幕短边缩放，保证 1920x720 车机与手机预览都可读。

## 主题

复用现有主题设置 `AppAppearance`（DARK / LIGHT / AUTO）与 `resolveAppNightNow()`；
首页右上角按钮快速切换白天/黑夜（写入 `AirPlayPersistence.saveAppAppearance`）。跟随时由车机
CarPlay 夜间模式与日程决定，不改变发送给 CarPlay 的日夜模式。

## 分阶段

1. **阶段 A（本轮）**：新界面可独立打开（`HomeShellActivity`，暂不抢 launcher），
   旧的 `DiPlayActivity` 保持 MAIN/LAUNCHER 不变；设置 → 高级 加临时入口。
2. **阶段 B**：用户在车机上验收视觉与交互，调整细节。
3. **阶段 C**：接入真实状态与动作（连接、蓝牙、热点、设置持久化），把 launcher 切到新界面，
   删除旧页面，保留 CarPlay 投屏实现。

## 验收

```sh
./gradlew :app-headunit:assembleDebug :app-headunit:testDebugUnitTest :app-headunit:lintDebug
```

- ViewModel/Repository 单测覆盖状态迁移与 Mock 行为。
- lint 0 error；`assembleDebug` 通过。
