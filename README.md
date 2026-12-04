# AnyWallet

一个高颜值的 Android 自定义卡包应用：支持高度自由的自定义卡面展示，同时通过安全跳转拉起 Google Wallet / 支付应用完成实际付款。

## 技术选型

- **开发语言**：Kotlin
- **UI 框架**：Google Jetpack Compose + Material Design 3 (`androidx.compose.material3`)
- **UI 设计规范**：遵循 Material Design 3 (MD3) 指南（Compose-first、Dynamic Color、8dp 间距系统、Tonal Surfaces、Spring 动效、Edge-to-Edge & 自适应布局）
- **构建与打包**：GitHub Actions 云端自动构建 APK（不在本地打包）

## 项目文档

- [技术栈与 UI 规范 (docs/TECH_STACK.md)](docs/TECH_STACK.md)
- [v1 开发计划 (docs/PLAN.md)](docs/PLAN.md)
- [云端打包流水线 (.github/workflows/build-apk.yml)](.github/workflows/build-apk.yml)

## 当前状态

- [x] 初始化仓库与技术文档
- [x] 配置 GitHub Actions 云端 APK 构建流水线
- [x] 功能需求讨论与设计定稿（Grill-Me）
- [x] 落地开发计划 (`docs/PLAN.md`)
- [x] 工程搭建与功能开发
