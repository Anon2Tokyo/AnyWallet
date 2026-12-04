# AnyWallet 技术栈与 UI 规范

## 1. 核心技术栈

- **语言**：Kotlin（100% Kotlin）
- **UI 框架**：Jetpack Compose + Material 3 (`androidx.compose.material3`)
- **架构模式**：MVVM / Unidirectional Data Flow (UDF) + Jetpack ViewModel + StateFlow
- **本地持久化**：Room / DataStore（仅保存用户自定义的展示卡片元数据与本地图片 URI，不存储真实银行卡号、CVV 或任何支付密钥）
- **构建方式**：Gradle Kotlin DSL (`build.gradle.kts`) + GitHub Actions 云端打 APK

## 2. Google Material Design 3 (UI Skill) 落地规范

本项目严格遵循 Material Design 3 (MD3) 规范：

1. **Compose-first**：所有界面均使用 `androidx.compose.material3` 原生组件（`Scaffold`、`NavigationBar`、`TopAppBar`、`ModalBottomSheet`、`Card` 等），不使用传统 XML View 作为主界面。
2. **Dynamic Color（动态取色）**：在 Android 12+ (API 31+) 上优先支持 `dynamicLightColorScheme` / `dynamicDarkColorScheme`，同时提供完善的 `lightColorScheme` / `darkColorScheme` 回退方案，并支持根据自定义卡面主色调进行视觉协调。
3. **Tonal Surfaces 替代重阴影**：使用 `surfaceContainerLowest` ~ `surfaceContainerHighest` 色阶表达层级，仅在必要时使用轻量阴影保护可读性。
4. **8dp 间距体系**：所有边距、内边距、组件间距基于 8dp 网格（4dp / 8dp / 16dp / 24dp）。
5. **Spring 弹性动效**：卡片切换、展开、翻转或 3D 交互优先使用 MD3 Expressive 的 `spring` 物理动画。
6. **Edge-to-Edge 与系统栏适配**：启用 Edge-to-Edge，正确处理 `WindowInsets` / `Scaffold` padding，适配全面屏与折叠屏/大屏窗口尺寸分类。

## 3. 云端构建策略

- **禁止本地打 APK**：所有 Debug / Release APK 均通过 `.github/workflows/build-apk.yml` 在 GitHub Actions (`ubuntu-latest`) 上自动构建。
- 构建完成后可在 GitHub Actions 的 **Artifacts** 中直接下载 APK 安装包。
