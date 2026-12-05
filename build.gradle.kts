// Top-level build file where you can add configuration options common to all sub-projects/modules.
plugins {
    alias(libs.plugins.android.application) apply false
    alias(libs.plugins.kotlin.compose) apply false
}

// 车机打包便捷任务：一条命令/一次点击打出「主应用 + 车辆桥」两个 release 包。
tasks.register("assembleCarRelease") {
    group = "build"
    description = "Build the DiPlay app and vehicle-bridge release APKs together."
    dependsOn(":app-headunit:assembleRelease", ":vehicle-bridge:assembleRelease")
}
