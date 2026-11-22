# M5 批前签名冻结（Android · 15 件）
> 目的：为 Android M5「导航与表单」批的 15 件组件建立**签名真源**，满足 android/AGENTS.md §3.1 I-2 与 android/docs/DEV-PLAN.md §2.6 / §3 的批前门禁要求。
> 冻结时点：2026-11-22（Asia/Shanghai）。本文件只登记签名与契约核对结论，**不授权开工写代码**；开工仍需 I-1…I-5 全绿（冻结 ≠ 开工）。
> 效力链：用户决策 ＞ 跨端契约 U/F ＞ 本端规格副本 ＞ C-15 名表 ＞ 计划/冻结值口径 ＞ 本端 AGENTS/ARCH。
> **真源裁决**：`wisdomdesign/contracts/<Component>.yaml`（`params` / `slots` / `default` / `enums`）效力高于 `android/docs/SPEC.md` §2.10 副本、`android/AGENTS.md` 次级枚举行、`iOS/docs/M5-SIGNATURE-FREEZE.md` 及一切历史冻结文档；本文件遇冲突一律“**以契约为准**”。契约已落库的批后增量（B6 / B7 / A-14 / WDPicker .inline）按真源一并冻结，并在 §4 登记与 SPEC 副本的差异。
> 批次边界：M5 = 6 primitives（`WDSearchField` / `WDRadio` / `WDSlider` / `WDStepper` / `WDChip` / `WDAvatarStack`）+ 9 composites（`WDSegmentedControl` / `WDPicker` / `WDDatePicker` / `WDFormRow` / `WDPullRefresh` / `WDNavigationBar` / `WDTabBar` / `WDToolbar` / `WDFAB`）；**WDBadge 增量、A-11 图片形态、A-13 media 增量均不在本批**（WDBadge B1 六变体已在 M2 冻结，见 SPEC §2.10 #11）。命名以契约文件名 `WDPullRefresh.yaml` 为准（iOS 冻结文档 §7 记录的 `WDPullToRefresh → WDPullRefresh` 更名在 Android 侧以契约落库形态闭合，见 §4 第 6 条）。

## 1. 冻结口径与读法

1. **参数并集**：契约 `params` 是重载并集，不等于单一 Kotlin 函数的形参列表。下面每件都给“Android 主函数签名（并集落点）+ 契约 params 并集表 + default + slots + enums 全量 case”，避免把 iOS 多 init 语义误当成 Android 可省略参数。重载分离点（如 `WDSearchField` 取消变体、`WDChip` 三 init、`WDDatePicker` 范围重载、`WDFAB` 可展开）在备注中登记。
2. **参数名**：只认 `params[].name` = C-15 canonical；canonical 本身带 is 则照抄（本批无此类），canonical 不带 is 而 `params[].ios` 带 is（`isSelected` / `isRefreshing`）时去前缀为 `selected` / `refreshing`。**`params[].ios` 永远不是 Android 名来源。**
3. **默认值**：以契约 `params[].default` / `default` 为准；点号枚举默认（.search/.standard/.md/.solid/.menu/.date/.horizontal/.transparent/.roundedSquare）写成 Kotlin `Enum.Case`；空数组默认 `[]` 写成 `emptyList()`。契约无 default 的参数即必填（Android 以无默认值的形参表达）。
4. **枚举 case**：契约用 lowerCamel，Android 用 UpperCamel（PascalCase）；比较/自检统一 `name.lowercase()`，大小写差异按 DIR-1 已登记，不算不一致。契约已落库的枚举增量（`WDRadioSize`、`WDPickerStyle.inline`）按真源冻结，逐件全量 case 见 §2 与 §3。
5. **槽位**：契约 `slots` 是语义槽位名，不必逐字等于参数名；Android 槽位形态遵守 SPEC §2.10 的 21 名词表与 C-15，不新增词表之外的名字。`WDSearchField.label` = 取消按钮（Android 形参 `cancelLabel`）、`WDFAB.label` = `accessibilityLabel`。
6. **Android 类型映射**：`Text`→`String`；`Binding<T>`→`T` + 回调（受控值配对：`text↔onTextChange`、`selection↔onSelectionChange`、`value↔onValueChange`、`date↔onDateChange`、`refreshing↔onRefresh`，回调名不在 C-15，沿用 SPEC §2.10 逐行判定口径⑤）；`Binding<T>?`（可选受控值，如 `WDChip.selected`）→`T?` + 可空回调；枚举 lowercase→PascalCase；`() -> Content`→`@Composable () -> Unit`。载体差异（`WDSlider` Double→Float、`WDDatePicker` Date→Long epoch millis、`WDTabBar` 类型 ID/String 争议）按 F 系列登记，不改 canonical 名。

---

## 2. 逐件签名冻结（15 件）

### 2.1 WDSearchField（primitive #04）

**Android 主函数签名（冻结；C-15 #04 canonical = text）**
```kotlin
@Composable
public fun WDSearchField(
    text: String,
    onTextChange: (String) -> Unit,
    placeholder: String,
    modifier: Modifier = Modifier,
    leadingIcon: WDIconName = WDIconName.Search,
    clearAccessibilityLabel: String,
    cancelLabel: String? = null,
    onCancel: (() -> Unit)? = null,
    onSubmit: (() -> Unit)? = null,
)
```
> iOS 有“无取消 / 有取消”两个 init；Android 以 `cancelLabel/onCancel` 可空并入单一主签名（无取消变体传 null）。`placeholder` 契约类型为 `Text`（非空），SPEC §2.10 写 `String?`，以契约为准取非空 `String`。`label` 槽位 = 取消按钮，落 `cancelLabel`（必填时即取消变体）。

| 契约 params[].name | 契约 type | 契约 default | Android 参数名/类型 | Android 默认值 | C-15/备注 |
| --- | --- | --- | --- | --- | --- |
| text | Binding<String> | —（必填） | text: String + onTextChange: (String) -> Unit | — | **C-15 #04 canonical**（value→text，14 行改名之一）；iOS 形参同名 text |
| placeholder | Text | —（必填） | placeholder: String | — | 槽位 `placeholder`；非空以契约为准（SPEC String? 已登记差异） |
| leadingIcon | WDIconName | .search | leadingIcon: WDIconName | WDIconName.Search | 槽位 `leadingIcon` |
| clearAccessibilityLabel | Text | —（必填） | clearAccessibilityLabel: String | — | 清除按钮读屏标签（L-B 调用方给） |
| cancelLabel | Text? | null | cancelLabel: String? | null | 槽位 `label`（取消按钮）；nil = 无取消变体 |
| onCancel | (() -> Void)? | null | onCancel: (() -> Unit)? | null | 回调名不在 C-15 |
| onSubmit | (() -> Void)? | null | onSubmit: (() -> Unit)? | null | 回调名不在 C-15 |

- slots（契约）：`placeholder`, `leadingIcon`, `label`（label = 取消按钮 → `cancelLabel`）。
- default（契约）：`leadingIcon = .search`, `cancelLabel = null`, `onCancel = null`, `onSubmit = null`。
- enums 全量：契约 `enums: {}` ⇒ 无枚举（`WDIconName` 为全局图标语义名，不属本组件枚举）。
- 受控值：`text`（C-15 #04；契约 params[].name = text，iOS 同名 text）。

### 2.2 WDRadio（primitive #07）

**Android 主函数签名（冻结；C-15 #07 canonical = selection）**
```kotlin
@Composable
public fun WDRadio(
    selection: String?,
    onSelectionChange: (String) -> Unit,
    label: String,
    options: List<WDRadioOption>,
    modifier: Modifier = Modifier,
    size: WDRadioSize = WDRadioSize.Standard,
)
```
> 单选不可取消：`onSelectionChange` 回传选中项 ID，点已选项不回调（实现约束）。`WDRadioOption(id, label, detail)` 的 ID = String（iOS 冻结文档 §7 已由 Int 改 String）。契约含 **B7 增量**（2026-11-15）`size: WDRadioSize = .standard` 与枚举 `WDRadioSize:[standard, compact]`（标准外圆 26 / 紧凑 22）；SPEC §2.10 #07 仍列枚举“—”、无默认，以契约为准补全。`selection` 声明为可空 `String?` 以表达“未选中”初始态（契约 `Binding<String>` 载体由调用方管理，Android 可空形态属 F 登记）。

| 契约 params[].name | 契约 type | 契约 default | Android 参数名/类型 | Android 默认值 | C-15/备注 |
| --- | --- | --- | --- | --- | --- |
| selection | Binding<String> | —（必填） | selection: String? + onSelectionChange: (String) -> Unit | — | **C-15 #07 canonical**（selected→selection，14 行改名之一） |
| label | Text | —（必填） | label: String | — | 槽位 `label`（组标签） |
| options | [WDRadioOption] | —（必填） | options: List<WDRadioOption> | — | 槽位 `options`；空数组断言（debug） |
| size | WDRadioSize | .standard | size: WDRadioSize | WDRadioSize.Standard | **B7 增量**；契约已落库，以契约为准 |

- slots（契约）：`label`, `options`。
- default（契约）：`size = .standard`。
- enums 全量：`WDRadioSize{Standard, Compact}`（契约 `[standard, compact]` → UpperCamel；B7 增量）。
- 受控值：`selection`（C-15 #07）。

### 2.3 WDSlider（primitive #08）

**Android 主函数签名（冻结；C-15 #08 canonical = value）**
```kotlin
@Composable
public fun WDSlider(
    value: Float,
    onValueChange: (Float) -> Unit,
    label: String,
    modifier: Modifier = Modifier,
    bounds: ClosedFloatingPointRange<Float> = 0f..1f,
    step: Float? = null,
    onEditingChanged: ((Boolean) -> Unit)? = null,
)
```
> Q1：iOS 曾先原生后自绘、载体与签名解耦；Android 按 F 登记自绘环 + `progressBarRangeInfo` / `setProgress` 无障碍动作（LR-16，不进 `Role`）。契约 `Binding<Double>` → Android `Float`（载体差异 F，SPEC §2.10 #08 `steps = 0` 副本默认与契约 `step = null` 不同，以契约为准）。`ios: in` 仅作 `params[].ios`，Android 形参取 canonical `bounds`。`onEditingChanged(false)` = 松手，调用方据此播报一次（实现约束，M5 出口无障碍断言）。

| 契约 params[].name | 契约 type | 契约 default | Android 参数名/类型 | Android 默认值 | C-15/备注 |
| --- | --- | --- | --- | --- | --- |
| value | Binding<Double> | —（必填） | value: Float + onValueChange: (Float) -> Unit | — | **C-15 #08 canonical**；载体 Float（F 登记） |
| label | Text | —（必填） | label: String | — | 槽位 `label` |
| bounds | ClosedRange<Double> | 0...1 | bounds: ClosedFloatingPointRange<Float> | 0f..1f | 契约 canonical = bounds（ios = in，不进签名） |
| step | Double? | null | step: Float? | null | 有值 = 离散档 |
| onEditingChanged | ((Bool) -> Void)? | null | onEditingChanged: ((Boolean) -> Unit)? | null | 回调名不在 C-15 |

- slots（契约）：`label`。
- default（契约）：`bounds = 0...1`, `step = null`, `onEditingChanged = null`。
- enums 全量：契约 `enums: {}` ⇒ 无枚举。
- 受控值：`value`（C-15 #08）。

### 2.4 WDStepper（primitive #09）

**Android 主函数签名（冻结；C-15 #09 canonical = value）**
```kotlin
@Composable
public fun WDStepper(
    value: Int,
    onValueChange: (Int) -> Unit,
    label: String,
    bounds: ClosedRange<Int>,
    modifier: Modifier = Modifier,
    step: Int = 1,
    size: WDStepperSize = WDStepperSize.Standard,
    unit: String? = null,
)
```
> 到边界禁用对应键（实现约束）；`unit` = 设计“带单位”变体，nil = 无单位（L-B 文案调用方给）。契约 `ios: in` → Android 形参 `bounds`（canonical）。`bounds` 契约无 default ⇒ 必填。

| 契约 params[].name | 契约 type | 契约 default | Android 参数名/类型 | Android 默认值 | C-15/备注 |
| --- | --- | --- | --- | --- | --- |
| value | Binding<Int> | —（必填） | value: Int + onValueChange: (Int) -> Unit | — | **C-15 #09 canonical** |
| label | Text | —（必填） | label: String | — | 槽位 `label`（读屏标签，调用方给如“数量”） |
| bounds | ClosedRange<Int> | —（必填） | bounds: ClosedRange<Int> | — | 契约 canonical = bounds（ios = in） |
| step | Int | 1 | step: Int | 1 | — |
| size | WDStepperSize | .standard | size: WDStepperSize | WDStepperSize.Standard | 非受控值 |
| unit | Text? | null | unit: String? | null | — |

- slots（契约）：`label`。
- default（契约）：`step = 1`, `size = .standard`, `unit = null`。
- enums 全量：`WDStepperSize{Standard, Compact}`（契约 `[standard, compact]`）。
- 受控值：`value`（C-15 #09）。

### 2.5 WDChip（primitive #10）

**Android 主函数签名（冻结；C-15 #10 canonical = selected）**
```kotlin
@Composable
public fun WDChip(
    label: String,
    modifier: Modifier = Modifier,
    selected: Boolean? = null,
    onSelectedChange: ((Boolean) -> Unit)? = null,
    leadingIcon: WDIconName? = null,
    size: WDChipSize = WDChipSize.Standard,
    deleteAccessibilityLabel: String? = null,
    onDelete: (() -> Unit)? = null,
)
```
> iOS Q5 = 三个 init 编译期分离（展示 / 可选 / 可删除）；Android 以可空 `selected + onSelectedChange`（可选型）与 `deleteAccessibilityLabel + onDelete`（可删型）并入单一主签名，展示型三者全 null。`selected` 是 C-15 canonical（**非** iOS `isSelected`；is 前缀 = F1，见 SPEC §2.10 #10）。删除键独立可达（热区 ≥44）、标签调用方给（如“移除筛选：妈妈”，L-B）。SPEC §2.10 #10 枚举列“—”，契约有 `WDChipSize`，以契约为准补全。

| 契约 params[].name | 契约 type | 契约 default | Android 参数名/类型 | Android 默认值 | C-15/备注 |
| --- | --- | --- | --- | --- | --- |
| selected | Binding<Bool>? | —（可选受控值） | selected: Boolean? + onSelectedChange: ((Boolean) -> Unit)? | null / null | **C-15 #10 canonical**（iOS isSelected 仅作 params[].ios；is 前缀 = F1） |
| label | Text | —（必填） | label: String | — | 槽位 `label` |
| leadingIcon | WDIconName? | null | leadingIcon: WDIconName? | null | 槽位 `leadingIcon` |
| size | WDChipSize | .standard | size: WDChipSize | WDChipSize.Standard | 非受控值（SPEC 枚举“—”，以契约补全） |
| deleteAccessibilityLabel | Text? | null | deleteAccessibilityLabel: String? | null | 可删型读屏标签 |
| onDelete | (() -> Void)? | null | onDelete: (() -> Unit)? | null | 回调名不在 C-15 |

- slots（契约）：`label`, `leadingIcon`。
- default（契约）：`leadingIcon = null`, `size = .standard`, `deleteAccessibilityLabel = null`, `onDelete = null`（`selected` 类型为 Binding<Bool>?，可选受控值）。
- enums 全量：`WDChipSize{Standard, Compact}`（契约 `[standard, compact]`）。
- 受控值：`selected`（C-15 #10；可空 = 展示型无受控值）。

### 2.6 WDAvatarStack（primitive #13）

**Android 主函数签名（冻结；无受控值）**
```kotlin
@Composable
public fun WDAvatarStack(
    items: List<WDAvatarStackItem>,
    accessibilityLabel: String,
    modifier: Modifier = Modifier,
    size: WDAvatarStackSize = WDAvatarStackSize.Md,
)
```
> Q4：`accessibilityLabel` 必填（整叠只读一次的完整句由调用方给，L-B）；契约 `slots` 仍只记 `items`。max 4 + “+n”、重叠 30%、sm 28 / md 32 为实现约束（SPEC §2.10 #13 `max = 4`、`count = 0` 隐藏），不进参数表。`WDAvatarStackItem(id, avatar)` 为数据类。

| 契约 params[].name | 契约 type | 契约 default | Android 参数名/类型 | Android 默认值 | C-15/备注 |
| --- | --- | --- | --- | --- | --- |
| items | [WDAvatarStackItem] | —（必填） | items: List<WDAvatarStackItem> | — | 槽位 `items` |
| accessibilityLabel | Text | —（必填） | accessibilityLabel: String | — | 必填读屏标签（Q4；不计入 slots） |
| size | WDAvatarStackSize | .md | size: WDAvatarStackSize | WDAvatarStackSize.Md | 非受控值 |

- slots（契约）：`items`。
- default（契约）：`size = .md`。
- enums 全量：`WDAvatarStackSize{Sm, Md}`（契约 `[sm, md]`）。
- 受控值：无（C-15 #13 无受控值）。

### 2.7 WDSegmentedControl（composite #21）

**Android 主函数签名（冻结；C-15 #21 canonical = selection）**
```kotlin
@Composable
public fun WDSegmentedControl(
    items: List<WDSegmentedControlItem>,
    selection: String?,
    onSelectionChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    style: WDSegmentedControlStyle = WDSegmentedControlStyle.Solid,
)
```
> 容器 38 / 段最小 56 / 指示块弹簧滑动（实现约束）。`WDSegmentedControlItem(id, label)` 为数据类，ID = String。2–5 段断言、不重复回调属实现期单测。`selection` 可空表达未选中（契约 `Binding<String>` 载体形态差异，F 登记）。

| 契约 params[].name | 契约 type | 契约 default | Android 参数名/类型 | Android 默认值 | C-15/备注 |
| --- | --- | --- | --- | --- | --- |
| items | [WDSegmentedControlItem] | —（必填） | items: List<WDSegmentedControlItem> | — | 槽位 `items` |
| selection | Binding<String> | —（必填） | selection: String? + onSelectionChange: (String) -> Unit | — | **C-15 #21 canonical** |
| style | WDSegmentedControlStyle | .solid | style: WDSegmentedControlStyle | WDSegmentedControlStyle.Solid | 非受控值 |

- slots（契约）：`items`。
- default（契约）：`style = .solid`。
- enums 全量：`WDSegmentedControlStyle{Glass, Solid}`（契约 `[glass, solid]`，默认 Solid）。
- 受控值：`selection`（C-15 #21）。

### 2.8 WDPicker（composite #22）

**Android 主函数签名（冻结；C-15 #22 canonical = selection）**
```kotlin
@Composable
public fun WDPicker(
    selection: String?,
    onSelectionChange: (String?) -> Unit,
    label: String,
    options: List<WDPickerOption>,
    modifier: Modifier = Modifier,
    placeholder: String? = null,
    style: WDPickerStyle = WDPickerStyle.Menu,
)
```
> 触发入口 44（实现约束）。契约 **2026-11-14 用户裁决增量**：菜单改自绘浮层 + 新增 `.inline` 内联形态，枚举 `WDPickerStyle:[menu, wheel, inline]`（源级 breaking，F48 载体自由 / case 名统一）；SPEC §2.10 #22 已列 `{Menu, Wheel, Inline}`，与契约一致。`WDPickerOption(id, label, group)` 为数据类（group = 分组标题，nil = 不分组）。`selection` 可空 = 未选中态，`placeholder` 为该态显示（nil = 只显示箭头）。

| 契约 params[].name | 契约 type | 契约 default | Android 参数名/类型 | Android 默认值 | C-15/备注 |
| --- | --- | --- | --- | --- | --- |
| selection | Binding<String?> | —（必填） | selection: String? + onSelectionChange: (String?) -> Unit | — | **C-15 #22 canonical** |
| label | Text | —（必填） | label: String | — | 槽位 `label`（触发入口读屏标签） |
| options | [WDPickerOption] | —（必填） | options: List<WDPickerOption> | — | 槽位 `options`；空数组断言（debug） |
| placeholder | Text? | null | placeholder: String? | null | 未选中显示 |
| style | WDPickerStyle | .menu | style: WDPickerStyle | WDPickerStyle.Menu | 形态 = F48 |

- slots（契约）：`label`, `options`。
- default（契约）：`placeholder = null`, `style = .menu`。
- enums 全量：`WDPickerStyle{Menu, Wheel, Inline}`（契约 `[menu, wheel, inline]`，**3 case 全量**；`inline` 为契约增量）。
- 受控值：`selection`（C-15 #22）。

### 2.9 WDDatePicker（composite #23）

**Android 主函数签名（冻结；C-15 #23 canonical = date）**
```kotlin
@Composable
public fun WDDatePicker(
    date: Long?,
    onDateChange: (Long?) -> Unit,
    label: String,
    modifier: Modifier = Modifier,
    mode: WDDatePickerMode = WDDatePickerMode.Date,
    placeholder: String? = null,
    bounds: ClosedRange<Long>? = null,
    quickOptions: List<WDDatePickerQuickOption> = emptyList(),
    range: ClosedRange<Long>? = null,
    showsClearButton: Boolean = false,
    clearAccessibilityLabel: String? = null,
)
```
> **F41 载体**：Android 用平台 `android.app.DatePickerDialog` 包装，受控值 `date` 为 `Long?`（epoch millis，调用方格式化，库内零文案）。契约 **B6 增量**（2026-11-15）`range`（与 date 互斥，仅范围重载）/ `showsClearButton = false` / `clearAccessibilityLabel = null`，SPEC §2.10 #23 标“待 android-lead 确认，未冻结/未实现”——**以契约为准**：三参数已落库，纳入并集冻结；Android 载体形态（`Long` 范围）与互斥校验属 F41/B6 登记。`bounds` 契约 canonical（ios = in）。`onDateChange` 为配对回调（SPEC §2.3 旧签名 `onValueChange` 已登记）。`mode = .date` = 自建月历 / `.time` = 滚轮 / `.dateAndTime` = 月历+滚轮（Q2，Android 载体差异 F41）。

| 契约 params[].name | 契约 type | 契约 default | Android 参数名/类型 | Android 默认值 | C-15/备注 |
| --- | --- | --- | --- | --- | --- |
| date | Binding<Date?> | —（必填） | date: Long? + onDateChange: (Long?) -> Unit | — | **C-15 #23 canonical**（value→date，14 行改名之一）；载体 Long epoch millis（F41） |
| label | Text | —（必填） | label: String | — | 槽位 `label` |
| mode | WDDatePickerMode | .date | mode: WDDatePickerMode | WDDatePickerMode.Date | 非受控值 |
| placeholder | Text? | null | placeholder: String? | null | 未选显示 |
| bounds | ClosedRange<Date>? | null | bounds: ClosedRange<Long>? | null | 契约 canonical（ios = in） |
| quickOptions | [WDDatePickerQuickOption] | [] | quickOptions: List<WDDatePickerQuickOption> | emptyList() | 仅 .date 渲染（Q2）；`{id, label, date}` 数据类 |
| range | Binding<ClosedRange<Date>?> | null | range: ClosedRange<Long>? | null | **B6 增量**；与 date 互斥，仅范围重载 |
| showsClearButton | Bool | false | showsClearButton: Boolean | false | **B6 增量** |
| clearAccessibilityLabel | Text? | null | clearAccessibilityLabel: String? | null | **B6 增量**；清除按钮读屏标签（L-B） |

- slots（契约）：`label`。
- default（契约）：`mode = .date`, `bounds = null`, `placeholder = null`, `quickOptions = []`, `range = null`, `showsClearButton = false`, `clearAccessibilityLabel = null`。
- enums 全量：`WDDatePickerMode{Date, Time, DateAndTime}`（契约 `[date, time, dateAndTime]`，B6 未改枚举）。
- 受控值：`date`（C-15 #23；B6 `range` 为范围重载互斥受控值，仍以 `date` 为 canonical 主名登记）。

### 2.10 WDFormRow（composite #24）

**Android 主函数签名（冻结；无受控值）**
```kotlin
@Composable
public fun WDFormRow(
    label: String,
    modifier: Modifier = Modifier,
    layout: WDFormRowLayout = WDFormRowLayout.Horizontal,
    helper: String? = null,
    error: String? = null,
    requiredLabel: String? = null,
    control: @Composable () -> Unit,
)
```
> 行最小 44（实现约束）；`error` 替换 `helper`（不叠加），`requiredLabel` = 必填标记（如“必填”，nil = 非必填，L-B）。`control` 为 `@Composable` 内容槽（SPEC §2.10 明确 `content` 旧名作废，统一 `control`）。

| 契约 params[].name | 契约 type | 契约 default | Android 参数名/类型 | Android 默认值 | C-15/备注 |
| --- | --- | --- | --- | --- | --- |
| label | Text | —（必填） | label: String | — | 槽位 `label` |
| layout | WDFormRowLayout | .horizontal | layout: WDFormRowLayout | WDFormRowLayout.Horizontal | 非受控值 |
| helper | Text? | null | helper: String? | null | 说明文字 |
| error | Text? | null | error: String? | null | 错误文字（替换 helper） |
| requiredLabel | Text? | null | requiredLabel: String? | null | 必填标记（L-B） |
| control | () -> Control | —（必填） | control: @Composable () -> Unit | — | 槽位 `control`（尾 lambda） |

- slots（契约）：`label`, `control`。
- default（契约）：`layout = .horizontal`, `helper = null`, `error = null`, `requiredLabel = null`。
- enums 全量：`WDFormRowLayout{Horizontal, Vertical}`（契约 `[horizontal, vertical]`）。
- 受控值：无（C-15 #24 无受控值）。

### 2.11 WDPullRefresh（composite #32）

**Android 主签名（Modifier 扩展；冻结；C-15 #32 canonical = refreshing）**
```kotlin
public fun Modifier.wdPullRefresh(
    refreshing: Boolean,
    label: String? = null,
    onRefresh: () -> Unit,
): Modifier
```
> 契约组件名 = `WDPullRefresh`（iOS 冻结文档 §7 的 `WDPullToRefresh → WDPullRefresh` 更名在 Android 以契约文件名落库；SPEC 部分行仍写 `WDPullToRefresh`，见 §4 第 6 条）。Android 形态 = Modifier 扩展（对应 iOS ViewModifier），**F50** 载体 = 自实现下拉指示器（iOS 18+ 自绘环 / 17 系统 .refreshable；两端行为统一：到阈值触发一次、进行中不重复、一次触觉，三态文案/播报不进库 L-B）。`refreshing` 是 C-15 canonical（iOS isRefreshing 仅作 params[].ios；is 前缀 = F1）。`label` 提供时挂自定义刷新无障碍动作。

| 契约 params[].name | 契约 type | 契约 default | Android 参数名/类型 | Android 默认值 | C-15/备注 |
| --- | --- | --- | --- | --- | --- |
| refreshing | Binding<Bool> | —（必填） | refreshing: Boolean | — | **C-15 #32 canonical**（iOS isRefreshing 仅作 params[].ios；is 前缀 = F1） |
| label | Text? | null | label: String? | null | 槽位 `label`；自定义刷新操作标签 |
| onRefresh | @escaping @Sendable () async -> Void | —（必填） | onRefresh: () -> Unit | — | 回调名不在 C-15（`@Sendable async` 为 Swift 载体，Kotlin 落普通回调） |

- slots（契约）：`label`。
- default（契约）：`label = null`（`refreshing` / `onRefresh` 无 default）。
- enums 全量：契约 `enums: {}` ⇒ 无枚举。
- 受控值：`refreshing`（C-15 #32）。

### 2.12 WDNavigationBar（composite #33）

**Android 主函数签名（冻结；无受控值）**
```kotlin
@Composable
public fun WDNavigationBar(
    title: String,
    modifier: Modifier = Modifier,
    mode: WDNavigationBarMode = WDNavigationBarMode.Standard,
    style: WDNavigationBarStyle = WDNavigationBarStyle.Transparent,
    backAccessibilityLabel: String? = null,
    onBack: (() -> Unit)? = null,
    actions: List<WDNavigationBarAction> = emptyList(),
)
```
> 内联 44 / 标准 56 / 大标题 96（实现约束）；滚动联动本轮不做（Q6：`style` 由调用方显式给，大标题不随滚动收缩）。`leading` 槽位 = `backAccessibilityLabel + onBack`（提供时显示返回按钮），`trailing` 槽位 = `actions`（右侧 ≤2，超出 debug 断言）。`WDNavigationBarAction(id, icon, accessibilityLabel, action)` 为携带闭包的数据类（不可 Sendable/Equatable，按 iOS 同口径）。玻璃档由 `WDGlass.resolve` 决定（U10），`<API 31` → 不透明；G10 insets 白名单组件。

| 契约 params[].name | 契约 type | 契约 default | Android 参数名/类型 | Android 默认值 | C-15/备注 |
| --- | --- | --- | --- | --- | --- |
| title | Text | —（必填） | title: String | — | 槽位 `title` |
| mode | WDNavigationBarMode | .standard | mode: WDNavigationBarMode | WDNavigationBarMode.Standard | 非受控值 |
| style | WDNavigationBarStyle | .transparent | style: WDNavigationBarStyle | WDNavigationBarStyle.Transparent | 玻璃档由 resolve 决定（U10） |
| backAccessibilityLabel | Text? | null | backAccessibilityLabel: String? | null | 槽位 `leading`（读屏标签） |
| onBack | (() -> Void)? | null | onBack: (() -> Unit)? | null | 回调名不在 C-15 |
| actions | [WDNavigationBarAction] | [] | actions: List<WDNavigationBarAction> | emptyList() | 槽位 `trailing` |

- slots（契约）：`title`, `leading`, `trailing`。
- default（契约）：`mode = .standard`, `style = .transparent`, `backAccessibilityLabel = null`, `onBack = null`, `actions = []`。
- enums 全量：`WDNavigationBarMode{Inline, Standard, LargeTitle}`（`[inline, standard, largeTitle]`）、`WDNavigationBarStyle{Transparent, Glass}`（`[transparent, glass]`）。
- 受控值：无（C-15 #33 无受控值）。

### 2.13 WDTabBar（composite #34）

**Android 主函数签名（冻结；C-15 #34 canonical = selection）**
```kotlin
@Composable
public fun WDTabBar(
    items: List<WDTabBarItem>,
    selection: String,
    onSelectionChange: (String) -> Unit,
    modifier: Modifier = Modifier,
)
```
> 悬浮胶囊；高度 = 令牌 56（Q3，设计 58 的 2 差已登记）；角标 `badge` 复用 `WDBadge` 值形态（Q7，Android WDBadge 已有 count 形态，SPEC §2.10 #11 `count = 0` 隐藏 / `max = 99`）。`WDTabBarItem(id, icon, label, badge)` 为数据类。深色 → 不透明表面（G10 insets 白名单）。**类型差异**：契约 `Binding<String>`（ID 选择），SPEC §2.10 #34 注“类型 = Int 索引写进契约；P-1/O-13”——以契约为准取 ID/String，冲突见 §4 第 7 条。

| 契约 params[].name | 契约 type | 契约 default | Android 参数名/类型 | Android 默认值 | C-15/备注 |
| --- | --- | --- | --- | --- | --- |
| items | [WDTabBarItem] | —（必填） | items: List<WDTabBarItem> | — | 槽位 `items` |
| selection | Binding<String> | —（必填） | selection: String + onSelectionChange: (String) -> Unit | — | **C-15 #34 canonical**（selectedIndex→selection，14 行改名之一）；类型以契约 String 为准 |

- slots（契约）：`items`。
- default（契约）：`{}`（无默认参数）。
- enums 全量：契约 `enums: {}` ⇒ 无枚举。
- 受控值：`selection`（C-15 #34）。

### 2.14 WDToolbar（composite #35）

**Android 主函数签名（冻结；无受控值）**
```kotlin
@Composable
public fun WDToolbar(
    items: List<WDToolbarItem>,
    accessibilityLabel: String,
    modifier: Modifier = Modifier,
    overflowAccessibilityLabel: String? = null,
    showsTooltips: Boolean = false,
)
```
> 容器 48 / 按钮 36 / ≤7 项；`overflowAccessibilityLabel` 在 items > 7 时必填（debug 断言）。契约 **A-14 增量**（2026-11-21）`showsTooltips: Bool = false`（长按提示，默认 false 与既有“长按无响应”一致；文案取 `WDToolbarItem.accessibilityLabel` 同源），已落库 → 纳入签名；SPEC §2.10 #35 尚无此参数，见 §4 第 8 条。SPEC 的 `leading/trailing` 槽位（F49）属 Android 专有形态，不改变本主签名（登记为附加重载）。`WDToolbarItem(id, icon, accessibilityLabel, isSelected, isEnabled, action)` 为携带闭包的数据类。

| 契约 params[].name | 契约 type | 契约 default | Android 参数名/类型 | Android 默认值 | C-15/备注 |
| --- | --- | --- | --- | --- | --- |
| items | [WDToolbarItem] | —（必填） | items: List<WDToolbarItem> | — | 槽位 `items` |
| accessibilityLabel | Text | —（必填） | accessibilityLabel: String | — | 整条工具栏分组标签 |
| overflowAccessibilityLabel | Text? | null | overflowAccessibilityLabel: String? | null | items > 7 时必填 |
| showsTooltips | Bool | false | showsTooltips: Boolean | false | **A-14 增量**；长按提示开关 |

- slots（契约）：`items`（SPEC 的 `leading/trailing` 为 Android 专有附加槽，F49，不属契约 slots）。
- default（契约）：`overflowAccessibilityLabel = null`, `showsTooltips = false`。
- enums 全量：契约 `enums: {}` ⇒ 无枚举。
- 受控值：无（C-15 #35 无受控值）。

### 2.15 WDFAB（composite #36）

**Android 主函数签名（冻结；无受控值）**
```kotlin
@Composable
public fun WDFAB(
    icon: WDIconName,
    accessibilityLabel: String,
    modifier: Modifier = Modifier,
    size: WDFABSize = WDFABSize.Standard,
    shape: WDFABShape = WDFABShape.RoundedSquare,
    actions: List<WDFABAction> = emptyList(),
    action: (() -> Unit)? = null,
)
```
> 56/64/40；圆角方/圆；`actions` 非空 = 可展开（≤4，debug 断言），`action` 为 actions 空时主操作。热区 `WDSize.touchTargetMin`（Android 48 / iOS 44，U8）。`WDFABAction(id, icon, label, action)` 为携带闭包的数据类。`label` 槽位 = `accessibilityLabel`（读屏标签，必填）。

| 契约 params[].name | 契约 type | 契约 default | Android 参数名/类型 | Android 默认值 | C-15/备注 |
| --- | --- | --- | --- | --- | --- |
| icon | WDIconName | —（必填） | icon: WDIconName | — | 槽位 `icon` |
| accessibilityLabel | Text | —（必填） | accessibilityLabel: String | — | 槽位 `label`（读屏标签，必填） |
| size | WDFABSize | .standard | size: WDFABSize | WDFABSize.Standard | 非受控值 |
| shape | WDFABShape | .roundedSquare | shape: WDFABShape | WDFABShape.RoundedSquare | 非受控值 |
| actions | [WDFABAction] | [] | actions: List<WDFABAction> | emptyList() | 可展开动作 |
| action | (() -> Void)? | null | action: (() -> Unit)? | null | 主操作 |

- slots（契约）：`icon`, `label`（label = accessibilityLabel）。
- default（契约）：`size = .standard`, `shape = .roundedSquare`, `actions = []`, `action = null`。
- enums 全量：`WDFABSize{Small, Standard, Large}`（`[small, standard, large]`）、`WDFABShape{RoundedSquare, Circle}`（`[roundedSquare, circle]`）。
- 受控值：无（C-15 #36 无受控值）。

---

## 3. 枚举全量 case 汇总（本批 12 个枚举）

> 归一化规则：Kotlin `name.lowercase()` 与契约 lowerCamel 比较；`Standard/standard`、`LargeTitle/largeTitle`、`RoundedSquare/roundedSquare` 等大小写差异属 DIR-1，不计不一致。带契约增量的枚举（`WDRadioSize`、`WDPickerStyle.inline`）以契约为准。

| 枚举（Android） | 契约 key | 契约 case（全量） | Android case（全量） | 默认 | 宿主组件 |
| --- | --- | --- | --- | --- | --- |
| `WDRadioSize` | WDRadioSize | standard, compact | Standard, Compact | Standard | WDRadio（B7 增量） |
| `WDStepperSize` | WDStepperSize | standard, compact | Standard, Compact | Standard | WDStepper |
| `WDChipSize` | WDChipSize | standard, compact | Standard, Compact | Standard | WDChip |
| `WDAvatarStackSize` | WDAvatarStackSize | sm, md | Sm, Md | Md | WDAvatarStack |
| `WDSegmentedControlStyle` | WDSegmentedControlStyle | glass, solid | Glass, Solid | Solid | WDSegmentedControl |
| `WDPickerStyle` | WDPickerStyle | menu, wheel, inline | Menu, Wheel, Inline | Menu | WDPicker（`inline` 契约增量；F48） |
| `WDDatePickerMode` | WDDatePickerMode | date, time, dateAndTime | Date, Time, DateAndTime | Date | WDDatePicker |
| `WDFormRowLayout` | WDFormRowLayout | horizontal, vertical | Horizontal, Vertical | Horizontal | WDFormRow |
| `WDNavigationBarMode` | WDNavigationBarMode | inline, standard, largeTitle | Inline, Standard, LargeTitle | Standard | WDNavigationBar |
| `WDNavigationBarStyle` | WDNavigationBarStyle | transparent, glass | Transparent, Glass | Transparent | WDNavigationBar |
| `WDFABSize` | WDFABSize | small, standard, large | Small, Standard, Large | Standard | WDFAB |
| `WDFABShape` | WDFABShape | roundedSquare, circle | RoundedSquare, Circle | RoundedSquare | WDFAB |

> 无枚举组件（5 件）：`WDSearchField`、`WDSlider`、`WDPullRefresh`、`WDTabBar`、`WDToolbar`（契约 `enums: {}`）。

---

## 4. 契约 ↔ SPEC 副本（含次级冻结行 / 历史冻结文档）不一致清单与裁决

> 下面每条的裁决均为“**以契约为准**（`wisdomdesign/contracts/<Component>.yaml` 效力高于 `android/docs/SPEC.md` §2.10 副本、`android/AGENTS.md` 次级行、`iOS/docs/M5-SIGNATURE-FREEZE.md` 历史冻结）”。本文件不改副本源码，只登记冲突与落法。

| # | 位置 | SPEC/历史副本现文 | 契约真源 | 裁决（以契约为准） |
| --- | --- | --- | --- | --- |
| 1 | SPEC §2.10 #04 WDSearchField | `placeholder: String?`（可空） | `placeholder: Text`（非空，必填） | 取非空 `String`；槽位名 `placeholder` 与 `label`（取消）仍是两个不同槽 |
| 2 | SPEC §2.10 #07 WDRadio | 枚举“—”、无 `size` 默认 | `size: WDRadioSize = .standard` + 枚举 `[standard, compact]`（B7） | 补全 `size` 与 `WDRadioSize{Standard,Compact}`；ID = String |
| 3 | SPEC §2.10 #08 / §2.3 WDSlider | `steps = 0`（Android 副本默认） | `step: Double? = null`，`bounds = 0...1` | 以契约为准：`step = null`、`bounds = 0f..1f`；载体 Double→Float 属 F 登记 |
| 4 | SPEC §2.10 #10 WDChip | 枚举“—” | `WDChipSize:[standard, compact]`，默认 `.standard` | 补全枚举 2 case；`selected` 名不变（iOS isSelected 仅作 params[].ios，is 前缀 = F1） |
| 5 | SPEC §2.10 #23 WDDatePicker / §2.3 | `date: Long?, onValueChange, title = null`；B6 “待 android-lead 确认，未冻结/未实现” | 契约含 `range/showsClearButton/clearAccessibilityLabel`（B6）+ `bounds/placeholder/quickOptions/mode` | 以契约为准：B6 三参数纳入并集冻结；载体 Long epoch millis（F41）与互斥校验登记；`onDateChange` 为配对回调 |
| 6 | SPEC §2.10 #32 / 组件名 | 部分行仍写 `WDPullToRefresh` | 契约文件名 `WDPullRefresh.yaml`，`component: WDPullRefresh` | 以契约为准：Android 组件名 `WDPullRefresh`；`refreshing` canonical 不变（F1 is 前缀 = 历史 iOS isRefreshing）；F50 自绘指示器 |
| 7 | SPEC §2.10 #34 WDTabBar | “类型 = Int 索引写进契约；P-1/O-13” | `selection: Binding<String>`（ID 选择） | 以契约为准：`selection` 类型 ID/String，Int 索引副本注记不采纳；`selection` 名仍为 C-15 canonical |
| 8 | SPEC §2.10 #35 WDToolbar | 无 `showsTooltips`；另有 `leading/trailing` 槽（F49） | `showsTooltips: Bool = false`（A-14 增量） | 以契约为准：纳入 `showsTooltips = false`；`leading/trailing` 属 SPEC Android 专有附加重载，不改主签名 |
| 9 | iOS 冻结文档 §2.2 / §3 WDPicker | 枚举 `[menu, wheel]`（2 case） | `[menu, wheel, inline]`（3 case） | 以契约为准：3 case 全量冻结；Android SPEC §2.10 #22 已同步 `{Menu,Wheel,Inline}` |
| 10 | iOS 冻结文档 §3 WDBadge 增量 | iOS 增 count/dot 值形态 + 新 init | 本批 15 份契约无 `WDBadge.yaml` 增量条目（B1 六变体已在 M2 冻结） | 以契约为准：WDBadge 增量不在本批；`WDTabBar.badge` 复用既有 `WDBadge` 值形态（实现约束，不进本批签名表） |
| 11 | SPEC §2.10 逐行判定 / 所有 `is` 前缀 | `WDChip.selected` / `WDPullRefresh.refreshing` 标 F1 | `params[].ios = isSelected / isRefreshing`；`params[].name = selected / refreshing` | Android 公开参数只取 `params[].name`；`params[].ios` 不是 Android 名来源 |
| 12 | DEV-PLAN §2.6 / AGENTS §4.2 批次边界 | A-11 图片形态、A-13 media 增量、WDBadge 增量属既有批 | 本批 15 份契约不含上述条目 | 以契约为准：上述增量不在本批 15 件签名内 |

---

## 5. C-15 逐行核对（15 件 × params[].name）

| 组件 | C-15 canonical（受控值） | 契约 params[].name | 冻结签名中的 Android 参数名 | 结果 |
| --- | --- | --- | --- | --- |
| WDSearchField | text（#04） | text, placeholder, leadingIcon, clearAccessibilityLabel, cancelLabel, onCancel, onSubmit | text, placeholder, leadingIcon, clearAccessibilityLabel, cancelLabel, onCancel, onSubmit | ✅ text 逐字一致（14 行改名之一） |
| WDRadio | selection（#07） | selection, label, options, size | selection, label, options, size | ✅ selection 逐字一致（B7 size 已纳入） |
| WDSlider | value（#08） | value, label, bounds, step, onEditingChanged | value, label, bounds, step, onEditingChanged | ✅ value 逐字一致；载体 Float 已登记 |
| WDStepper | value（#09） | value, label, bounds, step, size, unit | value, label, bounds, step, size, unit | ✅ value 逐字一致 |
| WDChip | selected（#10） | selected, label, leadingIcon, size, deleteAccessibilityLabel, onDelete | selected, label, leadingIcon, size, deleteAccessibilityLabel, onDelete | ✅ selected 逐字一致（iOS isSelected 不进签名；F1） |
| WDAvatarStack | —（#13） | items, accessibilityLabel, size | items, accessibilityLabel, size | ✅ 无受控值 |
| WDSegmentedControl | selection（#21） | items, selection, style | items, selection, style | ✅ selection 逐字一致 |
| WDPicker | selection（#22） | selection, label, options, placeholder, style | selection, label, options, placeholder, style | ✅ selection 逐字一致（3 case 枚举已冻结） |
| WDDatePicker | date（#23） | date, label, mode, placeholder, bounds, quickOptions, range, showsClearButton, clearAccessibilityLabel | date, label, mode, placeholder, bounds, quickOptions, range, showsClearButton, clearAccessibilityLabel | ✅ date 逐字一致（14 行改名之一；B6 已纳入） |
| WDFormRow | —（#24） | label, layout, helper, error, requiredLabel, control | label, layout, helper, error, requiredLabel, control | ✅ 无受控值 |
| WDPullRefresh | refreshing（#32） | refreshing, label, onRefresh | refreshing, label, onRefresh | ✅ refreshing 逐字一致（iOS isRefreshing 不进签名；F1） |
| WDNavigationBar | —（#33） | title, mode, style, backAccessibilityLabel, onBack, actions | title, mode, style, backAccessibilityLabel, onBack, actions | ✅ 无受控值 |
| WDTabBar | selection（#34） | items, selection | items, selection | ✅ selection 逐字一致（类型 ID/String 以契约为准） |
| WDToolbar | —（#35） | items, accessibilityLabel, overflowAccessibilityLabel, showsTooltips | items, accessibilityLabel, overflowAccessibilityLabel, showsTooltips | ✅ 无受控值（A-14 showsTooltips 已纳入） |
| WDFAB | —（#36） | icon, accessibilityLabel, size, shape, actions, action | icon, accessibilityLabel, size, shape, actions, action | ✅ 无受控值 |

**表末自检结论**：
- 15 件 × `params[].name` 与 C-15 canonical 逐行核对：**0 处受控值名不一致**。受控值逐件为 `text×1`（SearchField）、`selection×4`（Radio/SegmentedControl/Picker/TabBar）、`value×2`（Slider/Stepper）、`date×1`（DatePicker）、`selected×1`（Chip，F1）、`refreshing×1`（PullRefresh，F1）；**5 件无受控值**（AvatarStack/FormRow/NavigationBar/Toolbar/FAB）。
- 所有非受控参数名按契约 `params[].name` 逐行登记；`is` 前缀只出现在 `params[].ios`（isSelected/isRefreshing），不进 Android 公开签名。
- 12 个枚举 `allCases` 归一化：`WDRadioSize{Standard,Compact}`、`WDStepperSize{Standard,Compact}`、`WDChipSize{Standard,Compact}`、`WDAvatarStackSize{Sm,Md}`、`WDSegmentedControlStyle{Glass,Solid}`、`WDPickerStyle{Menu,Wheel,Inline}`、`WDDatePickerMode{Date,Time,DateAndTime}`、`WDFormRowLayout{Horizontal,Vertical}`、`WDNavigationBarMode{Inline,Standard,LargeTitle}`、`WDNavigationBarStyle{Transparent,Glass}`、`WDFABSize{Small,Standard,Large}`、`WDFABShape{RoundedSquare,Circle}` 均以 `name.lowercase()` 对契约 lowerCamel，**全部匹配（绿）**。

---

## 6. 验证状态（本轮可跑 / 环境阻塞）

- `test -s android/docs/M5-SIGNATURE-FREEZE.md`：本文件落盘后非空检查应为 pass（命令输出见任务回执）。
- 静态自检：本文所有签名 / 默认值 / 枚举 case 均逐行摘自 15 份 `wisdomdesign/contracts/*.yaml` + `android/docs/SPEC.md` §2.10/§2.3 + `android/AGENTS.md` §6 + iOS M5 冻结文档（仅作历史对照），未运行生成器或编译。
- 枚举与受控值的机器化断言（`allCases` 归一化、C-15 逐行 0 不一致）属实现期门禁（G 系列 + 契约断言），本任务只写冻结文档。
- **【未验证 · 不在本任务范围】** Gradle 编译 / 单测 / `wisdomGate` / `apiDump` / `publishToMavenLocal`：本任务只写冻结文档；不得据此宣称任何 ABI、编译或门禁结论。

---

## 7. 变更纪律

1. 本文件是 M5 批前签名真源；实现若需改签名 / 默认值 / 枚举 case，必须先改 `wisdomdesign/contracts/<Component>.yaml`，再更新本文件与 SPEC 副本，不得反向操作。契约已落库的批后增量（B6 / B7 / A-14 / WDPicker .inline）已按真源冻结，不得回退到 iOS 历史冻结口径。
2. 受控值名 `text / selection / value / date / selected / refreshing` 由 C-15 + 契约锁定；`params[].ios`（isSelected / isRefreshing）不进 Android 签名，is 前缀差异 = F1 已登记。
3. 枚举新增 case = 源级 breaking；12 个枚举的 case 集合与默认值变更必须走变更流程（AGENTS §9.4），不得在代码里悄悄偏离。
4. 冻结 ≠ 开工：本文件落盘只闭合 I-2 的“签名冻结”一项；开工仍看 I-1 / I-3 / I-4 / I-5。
