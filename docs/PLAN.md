# AnyWallet v1 开发计划 (PLAN)

## 1. 产品定位与范围边界

- **定位**：高颜值、极速打开即用的个人自定义卡包（只做展示与快捷跳转，不存储真实银行卡号/CVV，不介入金融交易，无需应用锁）。
- **v1 核心闭环**：创建/编辑自定义卡面 → 在叠放卡包中浏览与排序 → 抽出卡片 → 一键拉起 Google Wallet / 支付宝 / 微信或任意已安装 App。
- **v2 预留**：桌面小组件（Glance Widget）、二维码/条形码卡全屏展示、卡片正反面翻转。

## 2. 功能模块设计

### 2.1 首页：叠放卡包（Stacked Wallet）
- **视觉布局**：类似 Apple Wallet / Google Wallet 的纵向叠放卡片列表，顶部为 MD3 `TopAppBar`（含“添加卡片”按钮）。
- **交互动效**：
  - 点击任意卡片：使用 MD3 `spring` 弹性动画将其“抽出”到聚焦区域，其余卡片平滑下移/收起。
  - 抽出态操作栏：提供主按钮 **「去支付」**（M3 `FilledButton`）和次按钮 **「编辑」**（M3 `OutlinedButton` / `FilledTonalButton`）；同时支持**双击卡面**直接触发跳转。
  - 拖拽排序：支持长按卡片上下拖拽调整顺序，并持久化 `sortOrder`。
  - 3D 质感：卡片支持陀螺仪 / 触摸轻微 3D 倾斜与高光反光层（可在卡片设置中开关）。

### 2.2 卡面编辑器（Card Editor）
- **实时预览区**：顶部按标准银行卡比例（`1.586 : 1`）实时渲染当前编辑中的卡面。
- **背景定制**：
  - 本地相册选图（Photo Picker `PickVisualMedia`），持久保存图片到应用私有目录（避免相册权限失效），`ContentScale.Crop` 自适应填充。
  - 内置多套精美纯色 / 渐变预设作为兜底或无图方案。
- **文字与排版**：
  - 卡片名称（如“主力 Visa”）、副标题/尾号备注（纯展示，如“•••• 8888”）。
  - 文字位置选择：左上 / 左下 / 右上 / 右下 / 隐藏。
  - 文字颜色：白色 / 黑色 / 自动对比度渐变遮罩。
- **质感开关**：3D 倾斜 & 微反光高光开关。

### 2.3 支付跳转目标配置（Launch Target Picker）
- **预置常用快捷方式**：
  - Google Wallet (`com.google.android.apps.walletnfcrel`)
  - 支付宝付款码 / 扫一扫（DeepLink + 包名回退）
  - 微信（`com.tencent.mm`）
- **自选已安装 App**：通过 `PackageManager` 查询具备 `ACTION_MAIN` + `CATEGORY_LAUNCHER` 的应用列表，支持关键词搜索与图标展示。

## 3. 技术架构与目录规划

- **Min SDK**: API 26 (Android 8.0) / **Target & Compile SDK**: API 35 (Android 15)
- **依赖选型**：
  - `androidx.compose.material3` (Material Design 3)
  - `androidx.navigation:navigation-compose`
  - `androidx.room:room-runtime` & `room-ktx` (KSP)
  - `io.coil-kt.coil3:coil-compose` (或 Coil 2.x 稳定版加载本地/资源图片)
- **包结构 (`com.anon.anywallet`)**：
  - `data/`: `WalletCardEntity`, `WalletCardDao`, `AnyWalletDatabase`, `CardRepository`
  - `model/`: `TextPosition`, `CardBackgroundType`, `LaunchTarget`, `PresetTargets`
  - `ui/theme/`: MD3 Dynamic Color + Light/Dark Theme + Typography + Shapes
  - `ui/components/`: `WalletCardView`（3D 倾斜 + 高光 + 文字排版）, `StackedCardList`
  - `ui/screens/`: `WalletHomeScreen`, `CardEditorScreen`, `AppPickerSheet`
  - `util/`: `AppLauncher`（安全拉起目标 App/DeepLink）, `ImageStorage`（复制选中图片到 `filesDir`）

## 4. 里程碑

1. **M1 工程底座**：配置 Gradle (`build.gradle.kts`, `libs.versions.toml`, Gradle Wrapper)、Manifest 权限与 `<queries>`、MD3 主题。
2. **M2 数据层**：Room Entity / DAO / Repository + 预设示例卡片初始化。
3. **M3 核心 UI**：`WalletCardView`（3D 倾斜 + 高光 + 图片/渐变）与叠放卡包首页（抽出动画 + 拖拽排序）。
4. **M4 编辑器与跳转**：相册选图持久化、文字位置/颜色配置、预置快捷方式 + 已安装 App 选择器。
5. **M5 云端验证**：推送至 GitHub，触发 `.github/workflows/build-apk.yml` 在云端打 Debug APK 并确认构建通过。
