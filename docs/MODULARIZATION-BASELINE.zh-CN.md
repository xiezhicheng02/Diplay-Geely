# 模块化改造基线记录（Phase 0）

> 对应计划：[MODULARIZATION-PLAN.zh-CN.md](MODULARIZATION-PLAN.zh-CN.md)
> 回滚点：Git tag `pre-modular`

## 代码状态

| 项 | 值 |
|---|---|
| 分支 | `feat/geely-bridge` |
| 基线 commit | `b9041b7b97a16ae6f1183a92a058c4e7800d45f3` |
| tag | `pre-modular` |

## 应用参数（改造前）

| 项 | 值 |
|---|---|
| `applicationId` | `com.shihab.diplay`（必须保持不变） |
| `versionCode` | 44（改造后 45） |
| `versionName` | `0.2.22.5`（`GEELY_VERSION_NAME`） |
| `minSdk` | 24（改造后 28） |
| 目标模块 | `mobile`（debug 后缀 `.hudtest`） |

## APK

| 产物 | 文件 | SHA-256 |
|---|---|---|
| 线上 v0.2.22.5 主应用（release） | `Diplay-Geely-25-XingYue-L-v0.2.22.5.apk` | `753574bb42c81fee9392a464120f0084c20c78e08d448f11a7828d169e892051` |
| 改动前本机 debug 构建 | `Diplay-Geely-25-XingYue-L-v0.2.22.5-hud-test.apk` | `A4D3DBE843B617C73E93DF8C8AF9E56FF5BF9D1167DEDC30C5F283A78FFB037A` |

## 基线构建结果（本机，2026-12-06）

环境：JDK 25（Android Studio JBR）、Android SDK platform 37、Gradle 9.6.0。

```
./gradlew :mobile:assembleDebug :mobile:lintDebug
```

结果：**BUILD SUCCESSFUL**（APK 正常产出、lint 无 error）。

### 已知的本机测试限制（不是代码问题）

1. `:shared:testDebugUnitTest` 有 3 个符号链接测试失败
   (`AmbientWorkerOwnerLockSymlinkTest`)：Windows 默认无创建符号链接权限，
   `git config core.symlinks` 为 `false`。需要启用 Windows 开发者模式或以管理员
   身份运行，或交给 CI（Ubuntu）验证。
2. `:home:testDebugUnitTest` 的 `HomeBackNavigationTest` 需要 Robolectric
   运行时下载 `android-all` 制品，本机离线环境无法获取。

因此本机每个 Phase 的验收以 `assembleDebug` + `lintDebug` 为准；单元测试以 CI 为准。
