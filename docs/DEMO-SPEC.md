# DEMO-SPEC · Android :demo 组件画廊契约真源

> 产物任务：t1 [spec] ｜ owner：demo-lead ｜ attempt：85691897-ecc3-4753-a73e-7b82541f0bd3
> 状态：**契约冻结稿（下游可直接编码）**；本文件只定义 demo 层（`android/demo`）的目录、公共接口、文件所有权与验收口径。
> 参考来源：iOS `Examples/WisdomUIDemo/WisdomUIDemo/**/*.swift`（12 个文件，约 5,477 行）与 `WisdomUIDemoUITests/**/*.swift`（2 个文件，1,013 行），**只读**。
> 上位规格：本仓 `AGENTS.md`、`docs/SPEC.md`、`docs/DEV-PLAN.md`；本文件的新增设计只属于 demo 消费方，不修改 wisdom-ui 的公开 API/ABI。
> 变更纪律：接口签名一旦冻结，任一 preview 实现者不得自行改签名；确需变更先在 `android/docs/DEMO-SPEC.md` 留变更记录并通知 captain。

---

## 0. 范围、硬约束与验收口径

### 0.1 本次交付范围
1. 4 个分类、37 个组件的目录数据（rawValue = WD 类型名，与 iOS 完全一致，含 `WDAssigneePicker`）。
2. 详情页：实时预览 + 档位一览 + 状态一览 + 实现细节；可配置组件提供枚举设置面板与配置摘要 chips。
3. 根导航：内部 state + `BackHandler`，不引入 Navigation 依赖；主题 scheme（light/dark）切换 + launchCount。
4. 主题令牌页：scheme 卡片 + launchCount + 12 条字阶画廊 + 32 个色槽画廊 + 审计视口入口。
5. 组合场景（5 个）与无障碍审计视口；androidTest 对齐 iOS 的 14 条核心覆盖点。
6. 文件所有权矩阵与 iOS→Android 差异登记。

### 0.2 硬约束
- 只读 iOS；**只写** `android/demo/**` 与 `android/docs/DEMO-SPEC.md`（本任务仅写后者）；不改 `wisdom-ui/**`、不提交 git、不改 Gradle 版本目录。
- demo 是消费者：**只用 wisdom-ui 的 public API**，不得使用 `internal` / `generated` 私有构造 / 未公开入口。
- 样式数值优先使用公开令牌（`WDSpacing/WDRadius/WDSize/WDType/WDColors/WDGradients`）；demo 自身文案允许写在 demo 源码里（L-B 只约束库内）。
- 不引入 Navigation、material-icons-extended、Espresso；androidTest 依赖若需新增只能由 QA 在 `demo/build.gradle.kts` 内追加并报 captain（Q2/Q4 已由 captain 裁决，见 §8）。
- iOS 测试里的 6 条键盘用例在模拟器中为 `XCTSkipIf(true)`（不可实证），不计入 14 条核心覆盖点。

### 0.3 验收口径（供下游 QA）
| 项 | 判据 |
| --- | --- |
| 目录数量 | `DemoComponentCatalog.all.size == 37`；4 个分类计数 = actions 11 / input 11 / display 12 / structure 3 |
| 接口一致 | 37 个 preview 函数签名与 §3.4 完全一致；分发 `DemoComponentPreview` 引用全部 37 个 |
| 编译 | `./gradlew :demo:compileDebugKotlin`；`./gradlew :demo:assembleDebug`；`./gradlew :demo:assembleRelease`；androidTest 用 `compileDebugAndroidTestKotlin`（无 SDK 设备时实跑标【未验证】） |
| 消费者视角 | grep 确认 demo 源码无 `internal`/私有 API 使用；图标注入通过 `WDTheme(icons = WDIconSet.of(...))` |
| UI 覆盖 | iOS 14 条覆盖点逐项映射到 androidTest（§7），真机/模拟器实跑未执行的一律标【未验证】 |

---

## 1. 目录规格：4 分类 + 37 组件

### 1.1 分类（`DemoCategory`）
| 枚举（Kotlin） | rawValue / 顺序 | 标题 | 副标题 | icon（`WDIconName`） |
| --- | --- | --- | --- | --- |
| `Actions` | `actions` | 操作 | 触发动作与导航 | `Add` |
| `Input` | `input` | 输入与选择 | 文本输入与真假选择 | `Edit` |
| `Display` | `display` | 内容展示 | 信息呈现与内容组织 | `Photo` |
| `Structure` | `structure` | 布局与结构 | 分隔与视觉节奏 | `Sort` |

分类顺序固定 = 上表顺序；`entries(category)` 返回同一分类内**目录书写顺序**（下表顺序）。

### 1.2 37 个组件目录表

> 列说明：`Id` = `DemoComponentId` 常量名；`rawValue` = WD 类型名；`icon` = `DemoComponentEntry.icon` 的 `WDIconName`；`E?` = `hasEnumSettings`；`P` = preview 文件所属分类目录。blurb/highlights 的中文文案逐字翻译自 iOS catalog 的 summary/highlights（见 §1.3）。

#### actions（11）
| # | Id | rawValue | icon | E? | P |
| --- | --- | --- | --- | --- | --- |
| 1 | `Button` | `WDButton` | `Add` | ✓ | actions |
| 2 | `IconButton` | `WDIconButton` | `Search` | ✓ | actions |
| 3 | `Alert` | `WDAlert` | `Overdue` | ✗ | actions |
| 4 | `ActionSheet` | `WDActionSheet` | `More` | ✗ | actions |
| 5 | `BottomSheet` | `WDBottomSheet` | `Expand` | ✗ | actions |
| 6 | `Toast` | `WDToast` | `Done` | ✗ | actions |
| 7 | `PullRefresh` | `WDPullRefresh` | `Redo` | ✗ | actions |
| 8 | `NavigationBar` | `WDNavigationBar` | `Back` | ✓ | actions |
| 9 | `TabBar` | `WDTabBar` | `Home` | ✓ | actions |
| 10 | `Toolbar` | `WDToolbar` | `More` | ✓ | actions |
| 11 | `Fab` | `WDFAB` | `Add` | ✓ | actions |

#### input（11）
| # | Id | rawValue | icon | E? | P |
| --- | --- | --- | --- | --- | --- |
| 12 | `TextField` | `WDTextField` | `Edit` | ✓ | input |
| 13 | `SwitchControl` | `WDSwitch` | `Done` | ✗ | input |
| 14 | `Checkbox` | `WDCheckbox` | `Todo` | ✗ | input |
| 15 | `SearchField` | `WDSearchField` | `Search` | ✓ | input |
| 16 | `Radio` | `WDRadio` | `Done` | ✗ | input |
| 17 | `Slider` | `WDSlider` | `InProgress` | ✓ | input |
| 18 | `Stepper` | `WDStepper` | `Todo` | ✓ | input |
| 19 | `SegmentedControl` | `WDSegmentedControl` | `Sort` | ✓ | input |
| 20 | `Picker` | `WDPicker` | `Disclose` | ✓ | input |
| 21 | `DatePicker` | `WDDatePicker` | `Calendar` | ✓ | input |
| 22 | `AssigneePicker` | `WDAssigneePicker` | `Members` | ✓ | input |

#### display（12）
| # | Id | rawValue | icon | E? | P |
| --- | --- | --- | --- | --- | --- |
| 23 | `ListRow` | `WDListRow` | `Task` | ✓ | display |
| 24 | `Card` | `WDCard` | `Duplicate` | ✓ | display |
| 25 | `Badge` | `WDBadge` | `InProgress` | ✗ | display |
| 26 | `Avatar` | `WDAvatar` | `Profile` | ✗ | display |
| 27 | `Icon` | `WDIcon` | `Chore` | ✓ | display |
| 28 | `ProgressBar` | `WDProgressBar` | `InProgress` | ✗ | display |
| 29 | `ProgressRing` | `WDProgressRing` | `InProgress` | ✗ | display |
| 30 | `Banner` | `WDBanner` | `Offline` | ✗ | display |
| 31 | `EmptyState` | `WDEmptyState` | `Task` | ✗ | display |
| 32 | `Skeleton` | `WDSkeleton` | `Duplicate` | ✗ | display |
| 33 | `Chip` | `WDChip` | `Filter` | ✓ | display |
| 34 | `AvatarStack` | `WDAvatarStack` | `Members` | ✓ | display |

#### structure（3）
| # | Id | rawValue | icon | E? | P |
| --- | --- | --- | --- | --- | --- |
| 35 | `Divider` | `WDDivider` | `Sort` | ✗ | structure |
| 36 | `ListSection` | `WDListSection` | `Task` | ✗ | structure |
| 37 | `FormRow` | `WDFormRow` | `Edit` | ✓ | structure |

> 计数自证 = 11 + 11 + 12 + 3 = 37；含 M6 的 `WDAssigneePicker`。
> iOS 原目录的 `layer`（Primitives/Composites）与 `batch`（M2–M6）字段不进入 Android 公共契约；如详情页需要显示，可在 `DemoComponentEntry.blurb` 内以自然语言体现，不得新增公共字段。

### 1.3 summary / blurb / highlights 取值规则
- `summary`（列表行副标题）：直接取 iOS `DemoComponentEntry.summary` 中文原文（本文件不逐字复制 37 条，避免漂移；实现时从 iOS 源逐条转写，列顺序与 §1.2 一致）。
- `blurb`（详情页头部说明）：= `summary`（同一文案复用，iOS 详情头部直接用 summary）。
- `highlights`（实现细节 bullet）：取 iOS `DemoComponentEntry.highlights` 的 3–4 条中文原文，顺序不变。
- 文案允许出现在 demo 层；不得把文案下沉到 wisdom-ui。

---

## 2. 运行时导航与状态设计

### 2.1 根导航（不使用 Navigation 依赖）
内部状态机（建议 `sealed interface DemoRoute`）：`Catalog` / `Detail(entry: DemoComponentEntry)` / `Theme` / `Audit` / `Composition(scenarioId: String)`。
- 列表页点击组件行 → `Detail`；点击组合场景行 → `Composition`；右上角主题按钮 → `Theme`；主题页审计入口 → `Audit`。
- `BackHandler` 统一处理返回：非 `Catalog` 路由回到 `Catalog`（或上一级）；`Catalog` 路由交给系统默认（退出 Activity）。
- 路由状态用 `remember { mutableStateOf<DemoRoute>(DemoRoute.Catalog) }`；详情设置面板可用局部 `showSettings: Boolean`。
- 目标：无 `androidx.navigation` 依赖；所有页面在同一 Activity 的 Compose 树内切换。

### 2.2 scheme 切换（light/dark）
- 主题页分段控件只有 `"light"` / `"dark"` 两项；state 保存当前 scheme 名。
- 根层用 `WDTheme(darkTheme = scheme == "dark")`（public 入口；源码内部即 `if (darkTheme) wdDarkColors else wdLightColors`，等价于选择已生成的 light/dark scheme，不重启进程；Q1 已裁决：接受，不改 wisdom-ui）。`wdLightColors/wdDarkColors/wdLightGradients/wdDarkGradients` 为 `internal`，**demo 不可直接引用**，不传 colors/gradients 参数。
- 值变化必须触发重组（不重启 Activity/进程）；`staticCompositionLocalOf` 变化会整树重组，禁止放进高频路径。
- launchCount：`SharedPreferences` key `"wd.demo.launchCount"`，`MainActivity.onCreate` 启动 +1；主题页展示；切换 scheme 不修改该值。

### 2.3 图标注入（Android 特有）
`WDIcon` 等组件从 `LocalWDIcons` 取图标；库内零图标资源。demo 必须在根 `WDTheme(icons = WDIconSet.of(...))` 注入 44 个语义名的 `ImageVector`。
- 裁决落地（Q2 已裁决：不引依赖）：由 demo-shell 在根层自绘简化 `ImageVector`，经 `WDIconSet.of(...)` 注入 44 个 `WDIconName` 语义名；禁止引入 `material-icons-extended`（AGENTS §10#17）。
- 缺图时组件保留占位尺寸；若仍有未覆盖语义名，保留占位并在报告中注明【未验证：图标视觉】，审计视口不因此判失败。

---

## 3. 统一接口契约（包名 `io.github.wlunc.wisdom.demo`）

> 以下签名为**最终冻结版本**，所有实现者必须逐字遵守；不得加 @JvmOverloads 等 JVM 注解；`enum class` 默认 `public`。

### 3.1 分类与 ID
```kotlin
enum class DemoCategory(val rawValue: String, val title: String, val subtitle: String, val icon: WDIconName) {
    Actions("actions", "操作", "触发动作与导航", WDIconName.Add),
    Input("input", "输入与选择", "文本输入与真假选择", WDIconName.Edit),
    Display("display", "内容展示", "信息呈现与内容组织", WDIconName.Photo),
    Structure("structure", "布局与结构", "分隔与视觉节奏", WDIconName.Sort),
}

enum class DemoComponentId(val rawValue: String) {
    Button("WDButton"), IconButton("WDIconButton"), TextField("WDTextField"),
    SwitchControl("WDSwitch"), Checkbox("WDCheckbox"), ListRow("WDListRow"),
    Card("WDCard"), Badge("WDBadge"), Avatar("WDAvatar"), Icon("WDIcon"),
    Divider("WDDivider"), ListSection("WDListSection"), ProgressBar("WDProgressBar"),
    ProgressRing("WDProgressRing"), Banner("WDBanner"), EmptyState("WDEmptyState"),
    Skeleton("WDSkeleton"), Alert("WDAlert"), ActionSheet("WDActionSheet"),
    BottomSheet("WDBottomSheet"), Toast("WDToast"), SearchField("WDSearchField"),
    Radio("WDRadio"), Slider("WDSlider"), Stepper("WDStepper"), Chip("WDChip"),
    AvatarStack("WDAvatarStack"), SegmentedControl("WDSegmentedControl"),
    Picker("WDPicker"), DatePicker("WDDatePicker"), FormRow("WDFormRow"),
    PullRefresh("WDPullRefresh"), NavigationBar("WDNavigationBar"), TabBar("WDTabBar"),
    Toolbar("WDToolbar"), Fab("WDFAB"), AssigneePicker("WDAssigneePicker"),
}
```

### 3.2 目录条目与 catalog
```kotlin
data class DemoComponentEntry(
    val id: DemoComponentId,
    val category: DemoCategory,
    val icon: WDIconName,
    val summary: String,
    val blurb: String,
    val highlights: List<String>,
    val hasEnumSettings: Boolean,
)

object DemoComponentCatalog {
    val all: List<DemoComponentEntry>         // 37 条，顺序与 §1.2 一致
    fun entries(category: DemoCategory): List<DemoComponentEntry> // 按 all 过滤，保持书写顺序
}
```
> `icon` 用 `WDIconName`（库生成的 enum，public）；列表/详情用 `WDIcon` 渲染。

### 3.3 设置模型
```kotlin
data class DemoSettings(val enums: Map<String, Int> = emptyMap())
```
约定：key 是**设置项稳定 id**（见下表），value 是该枚举在**库组件枚举 `values()` 中的 ordinal**。设置面板切换时复制新 map，预览函数每次重组读取。
- fallback：缺失 key → 使用库组件的默认参数；越界 ordinal → clamp 到 `values().lastIndex`（或 0，取实现处一致口径）。
- 布尔开关不进 `enums`，由 preview 内部 `remember { mutableStateOf(...) }` 持有（与 iOS 不同，iOS 的 `DemoComponentSettings` 是巨型 struct）。

| 组件 | 设置 key（`settings.enums[...]`) | 对应库枚举 / values() 顺序 |
| --- | --- | --- |
| WDButton | `"button.variant"` / `"button.size"` | `WDButtonVariant` Filled,Tonal,Glass,Outline,Plain,Destructive / `WDButtonSize` Sm,Md,Lg |
| WDIconButton | `"iconButton.size"` / `"iconButton.icon"` / `"iconButton.variant"` | `WDButtonSize` / `WDIconName.values()` / `WDButtonVariant` 子集 {Plain,Filled,Tonal,Glass,Outline}（Destructive 不用） |
| WDTextField | `"textField.variant"` | `WDTextFieldVariant` Inset,Outline,Glass |
| WDCard | `"card.style"` | `WDCardStyle` Elevated,Outlined,Glass,Sunken,Media |
| WDListRow | `"listRow.leading"` / `"listRow.trailing"` | demo 自定义 5 值：0=None 1=Icon 2=Avatar 3=Checkbox 4=Selection / 0=None 1=Value 2=Badge 3=Avatar 4=Disclosure |
| WDIcon | `"icon.name"` / `"icon.size"` | `WDIconName.values()` / `WDIconSize` Sm,Md,Lg,Xl |
| WDSearchField | `"searchField.cancel"` | 0=标准 1=带取消（demo 自定义布尔，复用 enums 通道） |
| WDSlider | `"slider.step"` | 0=连续 1=带刻度 |
| WDStepper | `"stepper.size"` | `WDStepperSize` Standard,Compact |
| WDChip | `"chip.size"` | `WDChipSize` Standard,Compact |
| WDAvatarStack | `"avatarStack.size"` | `WDAvatarStackSize` Sm,Md |
| WDSegmentedControl | `"segment.style"` | `WDSegmentedControlStyle` Glass,Solid（**注意顺序与 iOS 不同**） |
| WDPicker | `"picker.style"` | `WDPickerStyle` Menu,Wheel,Inline |
| WDDatePicker | `"datePicker.mode"` | `WDDatePickerMode` Date,Time,DateAndTime |
| WDFormRow | `"formRow.layout"` | `WDFormRowLayout` Horizontal,Vertical |
| WDNavigationBar | `"nav.mode"` / `"nav.style"` | `WDNavigationBarMode` Inline,Standard,LargeTitle / `WDNavigationBarStyle` Transparent,Glass |
| WDTabBar | `"tab.badge"` | 0=无角标 1=带角标 |
| WDToolbar | `"toolbar.overflow"` | 0=4 项 1=9 项 |
| WDFAB | `"fab.size"` / `"fab.shape"` / `"fab.expandable"` | `WDFABSize` Small,Standard,Large / `WDFABShape` RoundedSquare,Circle / 0=主操作 1=可展开 |
| WDAssigneePicker | `"assigneePicker.size"` | `WDAssigneePickerSize` Standard,Compact |

> 其余 `hasEnumSettings = false` 的组件 preview 忽略 settings。

### 3.4 Preview 函数（37 个，固定签名）
每个组件一个函数在分类包内，**函数名 = Demo + rawValue 去掉 `WD` 前缀**：
```kotlin
@Composable fun DemoButtonPreview(modifier: Modifier = Modifier, settings: DemoSettings = DemoSettings())
@Composable fun DemoIconButtonPreview(modifier: Modifier = Modifier, settings: DemoSettings = DemoSettings())
@Composable fun DemoTextFieldPreview(modifier: Modifier = Modifier, settings: DemoSettings = DemoSettings())
// ... 共 37 个，完整函数名表见 §5 文件所有权
```
规则：
- 函数必须 `public`（默认可见性），参数名/顺序/默认值逐字一致；不加 `@Preview`（demo 不需要预览注解）。
- 必须返回单个 `Unit` Composable；内部可 `remember` 本地 state，覆盖主要变体/状态，有真实交互。
- `modifier` 必须作用到最外层容器；`settings` 缺省 =`DemoSettings()`，独立预览时也能看。
- 包路径：`io.github.wlunc.wisdom.demo.previews.{actions|input|display|structure}`，按 §1.2 的 P 列。

### 3.5 预览分发（catalog 实现）
```kotlin
@Composable
fun DemoComponentPreview(id: DemoComponentId, settings: DemoSettings = DemoSettings(), modifier: Modifier = Modifier)
```
- 由 `catalog/` 包实现（demo-catalog owner）。内部 `when (id)` 穷尽 37 个分支，import 各 preview 函数；新增组件必须同步此函数与 §1.2 表。
- id → 函数名映射规则同 §3.4（`WDFAB` → `DemoFabPreview`、`WDAssigneePicker` → `DemoAssigneePickerPreview`）。
- 不返回 `AnyView` 等价物；不用反射；不动态加载。

### 3.6 UI 原子（catalog owner）
```kotlin
@Composable fun DemoSection(title: String, subtitle: String? = null, content: @Composable () -> Unit)
@Composable fun DemoPreviewCanvas(content: @Composable () -> Unit)   // minHeight = WDSize.rowHeightComfortable * 2 + ...
@Composable fun DemoConfigChips(values: List<String>, modifier: Modifier = Modifier)
```
> 具体 padding/radius 由 catalog owner 选公开令牌实现；不得裸写 dp/sp。

---

## 4. 页面与文案规格

### 4.1 列表页（`DemoComponentListView`）
- 顶部 Hero：品牌标记 + 3 个指标（已实现 37 / 类别 4 / 组合场景 5）。
- 组合场景 section：5 行，点击进 `Composition` 路由。
- 4 个分类 section：每节标题 + 副标题 + `entries(category)` 行；行显示 component.name（rawValue）、`可配置` 胶囊（hasEnumSettings）、summary 两行截断。
- 右上角主题按钮：`accessibilityLabel = "主题与令牌"`，测试标签 `"theme-button"`。
- 底部 footer：说明当前 demo 范围；文案由 demo 提供。

### 4.2 详情页（`DemoComponentDetailView`）
- 头部：icon + rawValue + `category.title · layer · batch`（layer/batch 仅为展示，可从 iOS 文案转录或省略）；summary/blurb。
- 实时预览：`DemoConfigChips(settings.summaryFor(id))` + `DemoPreviewCanvas { DemoComponentPreview(id, settings) }`。
- 变体一览 / 状态一览：参考 iOS `DemoVariants.swift` / `DemoM5Variants.swift` / `DemoM6Previews.swift` 中每个 id 的分支，翻译为 Compose；不新增库组件。
- 实现细节：`highlights` bullet（3–4 条）。
- 设置按钮（hasEnumSettings=true）：右上角齿轮；点击展示设置面板（Compose ModalBottomSheet 或 AlertDialog，由 catalog owner 定，需统一重置/完成按钮）。
  - 设置面板 `"component-settings-button"`、重置 `"settings-reset-button"`、完成 `"settings-done-button"`。
  - 选项按钮 id：`"{setting-key}-{ordinal}"`（如 `"setting-button-variant-1"`）。

### 4.3 主题令牌页（`DemoThemeView`）
- scheme 卡片：分段控件 id `"scheme-picker"`，选项 light/dark；当前 scheme 文本 id `"scheme-label"`；launchCount 文本 id `"launch-count"`。
- 审计视口入口 id `"audit-viewport-link"`。
- Typography：12 条 `WDType` 字阶，每条显示名 + 中文示例 + 英文示例；用 `WDTextStyle.toTextStyle()`（public）与行盒约束（don't use `Mode.Fixed`）。
- Color slots：32 条 `WDColors` public val（列表由 `WDTokens.kt` 的 32 个 getter 决定），色块 + 名称。

### 4.4 组合场景（5 个）
| id | 标题 | 覆盖内容 |
| --- | --- | --- |
| `card` | 卡片容器 | WDCard + Avatar/Badge/Progress/Divider/Button/Switch/Checkbox/ListSection |
| `bottomSheet` | 底部面板容器 | WDBottomSheet 打开：TextField + Card + Switch + Progress + 固定 footer |
| `scrollLink` | 滚动联动 | 大标题折叠 / Tab 收起 / FAB 缩小：若库 API 不支持滚动联动，降级为静态展示并标【未验证】 |
| `rangeSlider` | 范围滑杆 | 双手柄区间；若库仅单值 Slider，展示两个独立 Slider 并说明差异 |
| `expiredDate` | 日期过期提示 | 过期日期 danger 色 + 读屏 hint |
- 行 id `"scenario-row-{id}"`；详情页标题与 iOS 一致。

### 4.5 无障碍审计视口
- 一屏覆盖 M2–M6 代表实例（含 `WDAssigneePicker`），组件语义标签完整；字号避开已知 Dynamic Type 告警档。
- 从主题页入口进入；androidTest 用 Compose Test 的 `assert(hasContentDescription...)`、`assertIsSelectable()` 等做机检。
- 对比度/热区/裁切/字号四类目要有可机检断言或截图附件；无设备时标【未验证】。

---

## 5. 文件所有权矩阵（禁止交叉写）

| Owner（agent） | 独占写入路径（相对 `android/`） | 必须定义的公共符号 | 禁止写入 |
| --- | --- | --- | --- |
| **demo-lead（本任务）** | `docs/DEMO-SPEC.md` | 本契约文件 | 其他任何文件 |
| **demo-shell** | `demo/src/main/AndroidManifest.xml`；`demo/src/main/kotlin/io/github/wlunc/wisdom/demo/MainActivity.kt`；`demo/src/main/kotlin/io/github/wlunc/wisdom/demo/{DemoRoot.kt,DemoApp.kt,Theme*.kt}`（含 `theme/` 子包） | `MainActivity`、`DemoRoot`、scheme state、launchCount、`DemoThemeView`、`DemoIcons` | `catalog/**`、`previews/**`、`composition/**`、`a11y/**`、`androidTest/**` |
| **demo-catalog** | `demo/src/main/kotlin/io/github/wlunc/wisdom/demo/catalog/**` | `DemoCategory`、`DemoComponentId`、`DemoComponentEntry`、`DemoComponentCatalog`、`DemoSettings`、`DemoComponentPreview`、`DemoSection`、`DemoPreviewCanvas`、`DemoConfigChips`、`DemoComponentListView`、`DemoComponentDetailView`、`DemoVariants`、`DemoStates`、设置面板 | `previews/**`、App/Root/Theme、`composition/**`、`a11y/**` |
| **demo-preview-a** | `demo/src/main/kotlin/io/github/wlunc/wisdom/demo/previews/actions/**` + `previews/input/**` | 22 个 preview：actions 11 + input 11（见下方清单） | 其他包文件 |
| **demo-preview-b** | `demo/src/main/kotlin/io/github/wlunc/wisdom/demo/previews/display/**` + `previews/structure/**` | 15 个 preview：display 12 + structure 3 | 其他包文件 |
| **demo-shell（t6）** | `demo/src/main/kotlin/io/github/wlunc/wisdom/demo/composition/**` + `a11y/**` + `demo/src/androidTest/**` | `DemoCompositionView`、`DemoAuditViewport`、14 条 androidTest | 不重复写 t2 文件 |
| **demo-qa** | `docs/DEMO-REPORT.md`；如需修构建脚本仅 `demo/build.gradle.kts`（必须通知 captain） | 验证报告 | 不改业务代码 |

### 5.1 37 个 preview 函数 → 文件映射（按 owner 分包）

**demo-preview-a（actions + input = 22 个）**
- `previews/actions/`：`DemoButtonPreview`, `DemoIconButtonPreview`, `DemoAlertPreview`, `DemoActionSheetPreview`, `DemoBottomSheetPreview`, `DemoToastPreview`, `DemoPullRefreshPreview`, `DemoNavigationBarPreview`, `DemoTabBarPreview`, `DemoToolbarPreview`, `DemoFabPreview`（11）
- `previews/input/`：`DemoTextFieldPreview`, `DemoSwitchControlPreview`, `DemoCheckboxPreview`, `DemoSearchFieldPreview`, `DemoRadioPreview`, `DemoSliderPreview`, `DemoStepperPreview`, `DemoSegmentedControlPreview`, `DemoPickerPreview`, `DemoDatePickerPreview`, `DemoAssigneePickerPreview`（11）

**demo-preview-b（display + structure = 15 个）**
- `previews/display/`：`DemoListRowPreview`, `DemoCardPreview`, `DemoBadgePreview`, `DemoAvatarPreview`, `DemoIconPreview`, `DemoProgressBarPreview`, `DemoProgressRingPreview`, `DemoBannerPreview`, `DemoEmptyStatePreview`, `DemoSkeletonPreview`, `DemoChipPreview`, `DemoAvatarStackPreview`（12）
- `previews/structure/`：`DemoDividerPreview`, `DemoListSectionPreview`, `DemoFormRowPreview`（3）

> 注意：iOS 把 `WDSegmentedControl/WDChip/WDAvatarStack` 归 input/display 与上方一致；Android owner 分工以本表为准，不按 iOS 源码文件名（`DemoM5Previews`）分包。

---

## 6. iOS→Android 差异登记

| # | 方面 | iOS | Android（本契约） | 处理 |
| --- | --- | --- | --- | --- |
| 1 | 目录结构 | 单 `WisdomUIDemo/` 目录 | 按 `catalog/previews/{4类}/composition/a11y/theme` 分包 | F：demo 层自由，利于并行 |
| 2 | 导航 | SwiftUI `NavigationStack` + `navigationDestination` | 内部 state + `BackHandler`（不引 Navigation 依赖） | F：任务硬约束 |
| 3 | scheme 切换 | `WDTheme.named(scheme)` + `@Environment wdColors`，scheme 名（light/dark） | `WDTheme(darkTheme = …)` public 入口（colors 重载参数使用的生成常量是 internal，demo 不可直接引用）；通过重组换肤 | F：库公开 API 差异；见 §8 Q1 |
| 4 | launchCount 存储 | `UserDefaults` | `SharedPreferences`，key 相同 | F：平台对应物 |
| 5 | 图标资源 | SF Symbols（44 语义名直接映射） | 调用方注入 `ImageVector`（`WDIconSet`），库内零资源 | U7：跨端已登记差异；demo 必须注入 |
| 6 | 图标按钮变体 | `WDIconButtonVariant` 独立枚举 | `WDButtonVariant` 子集（无独立枚举） | F：库差异；settings key 使用 `WDButtonVariant` 子集 |
| 7 | 分段控件枚举顺序 | `WDSegmentedControlStyle.solid, glass`（solid 先） | `WDSegmentedControlStyle.Glass, Solid`（Glass 先） | F：按库 `values()` 顺序；配置摘要文案需自洽 |
| 8 | Preview 设置模型 | 巨型 `DemoComponentSettings` struct（含布尔、计数） | `DemoSettings(enums: Map<String,Int>)` + preview 内部 remember 本地 state | F：统一接口要求；布尔/计数不跨层传 |
| 9 | 动态字体 | Dynamic Type 内容字号档（AX3/AX5） | `fontScale`（2.0）+ Compose 字号 sp / 行盒公式 | U5/U7：审计方式不同 |
| 10 | Toast 自动消失 | 3s/5s，窗口层 | Compose 用 `LaunchedEffect(delay)`，需非阻塞 | F：实现载体不同 |
| 11 | 弹层 | system sheet / wdSheet / wdAlert / wdActionSheet | `WDBottomSheet` / `WDAlert` / `WDActionSheet` public Composable | F：组件 API 形态不同 |
| 12 | 无障碍审计 | `XCTest.performAccessibilityAudit`（4 类目）+ 6 条窄例外 | Compose Test 语义断言 + 自算对比度/热区机检；无平台等价 API | F：见 §8 Q3 |
| 13 | 键盘用例 | 6 条 `XCTSkipIf(true)`（模拟器不可实证，不计入 14） | androidTest 不实现这 6 条；仅覆盖 14 条核心 | 已登记：iOS 自身标 skipped |
| 14 | 触控热区 | iOS 44pt | Android 48dp = 44 可见 + 上下各 2dp（F51） | U：库已实现；demo 不另造热区 |
| 15 | 分类字段 | iOS `DemoComponentEntry` 有 layer/batch | Android 公共 entry 去掉两字段（可选展示） | F：demo 契约简化 |

---

## 7. 14 条 androidTest 覆盖点（对齐 iOS M6 基线的 14 条）

> 依据：iOS `WisdomUIDemoUITests.swift` 的前 14 个 `func test`（`DynamicTypeSamplingTests.swift` 未注册 target，不计入）。Android 用 androidTest 源集 + Compose Test；无设备时写用例、编译通过、实跑标【未验证】。

| # | iOS 用例 | Android 覆盖点 | 主要断言 |
| --- | --- | --- | --- |
| 1 | `testSchemeSwitchingAtRuntime` | scheme 切换 | 点 `"theme-button"` → `"scheme-picker"` 切 dark → `"scheme-label"` 值变；`"launch-count"` 不变；app 仍前台 |
| 2 | `testAssigneePickerSelectionAndSettings` | AssigneePicker | 单选按钮 selected 切换/点已选不取消；未指派清空；设置选 compact 后 config chip 更新 |
| 3 | `testAccessibilityAudit` | 四类目审计 | theme + audit 视口两范围：contrast / hitRegion / textClipped / dynamicType 机检（无平台 API 时用断言组合，见 §8 Q3） |
| 4 | `testComponentCatalogNavigationAndSettings` | 目录导航 + 设置 | 4 分类标题存在；点 `"component-row-WDButton"` 进详情；设置选柔色 → chip 文本更新 |
| 5 | `testSliderTapJumps` | Slider 点击跳值 | 点击轨道 15% 位置，slider value 变化 |
| 6 | `testToastSwipeUpDismisses` | Toast 上滑关闭 | 触发 toast → message 存在 → 上滑后消失 |
| 7 | `testToastDoesNotBlockPage` | Toast 非阻塞 | toast 出现时触发按钮仍 hittable/可点击 |
| 8 | `testToastAutoDismisses` | Toast 自动消失 | 带操作 toast 5s 内消失（纯提示 3s） |
| 9 | `testPickerMenuOpensAndSelects` | Picker 菜单 | 展开出现选项 → 点选后关闭 |
| 10 | `testSheetsFollowDarkScheme` | 弹层随主题 | 切 dark 后打开 ActionSheet/BottomSheet 截图（Android 存 screenshot 附件或标记【未验证】） |
| 11 | `testBottomSheetLongContentScrollDoesNotMovePanel` | BottomSheet 内部滚动 | 长内容滚动时关闭按钮位置不变 |
| 12 | `testBottomSheetLongContentTopPullCloses` | BottomSheet 顶部下拉关闭 | 内容在顶部下拉 → 面板关闭 |
| 13 | `testCompositionScenariosOpen` | 组合场景 | `"scenario-row-card"` / `"scenario-row-bottomSheet"` 打开与截图 |
| 14 | `testActionSheetPresentsAndDismisses` | ActionSheet | 打开 → 点取消关闭 |

> iOS 后续 B 类新增的 Toast/键盘/BottomSheet 等用例（第 15–24 条）不在本次 14 条硬目标内，可作为 QA 增补项。

---

## 8. 待 captain 询问用户 / 需裁决事项

> 以下是规格级缺口，demo 实现者不得私自定案；captain 已收到本文件的同步消息。

- **Q1（medium，阻塞主题页精确换肤）**：Android wisdom-ui 的 `wdLightColors` / `wdDarkColors` 是 `internal`，demo 无法直接引用；`WDTheme(colors=…)` 虽然 public，但 colors 参数没有公开的 scheme 取值函数（只有生成常量且 internal）。是否接受 `WDTheme(darkTheme = …)` 使用库默认 light/dark（可能不完全等于设计生成 scheme）？还是请库侧追加 public scheme API（超出本次 `不改 wisdom-ui` 边界，需 captain 协调）？
- **Q2（medium，图标视觉）**：demo 需要注入 44 个 `ImageVector`。当前 `demo/build.gradle.kts` 无 material-icons 依赖，Gradle 缓存中也未发现 `material-icons-extended` 预下载。是新增依赖（需 QA 改 `demo/build.gradle.kts` 并联网解析）、还是用自绘简化向量/接受占位空块？影响审计视口观感与截图。
- **Q3（low，审计手段）**：Android 无 `performAccessibilityAudit` 等价 API；本契约用 Compose Test 语义断言 + 自算对比度/热区代替。是否接受“机检 + 截图附件 + 真机未验证”口径？
- **Q4（low，UITest 依赖）**：`demo/build.gradle.kts` 当前无 `androidTestImplementation`；要编译 `androidTest` 需要 QA 追加 Compose UI Test / JUnit 依赖。若不新增依赖，14 条只能写成不可编译的文档用例，是否满足？
- **Q5（info）**：iOS 当前 demo 已扩到 18/24 条用例（含 B 类），团队目标写的是 14 条；本契约按 14 条冻结，QA 可增补不列入硬目标。

---

## 9. 变更记录
| 日期 | 版本 | 变更 | 作者 |
| --- | --- | --- | --- |
| 2026-11-22 | v1 | 初版：目录/接口/所有权/差异/14 条覆盖点/待询问项 | demo-lead |
