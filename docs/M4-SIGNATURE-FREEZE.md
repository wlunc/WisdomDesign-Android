# M4 批前签名冻结（Android · 9 件）
> 目的：为 Android M4 反馈与弹层批的 9 件组件建立**签名真源**，满足 android/AGENTS.md §3.1 I-2 与 android/docs/SPEC.md §2.10 / §4.2 的批前门禁要求。
> 冻结时点：2026-11-22（Asia/Shanghai）。本文件只登记签名与契约核对结论，**不授权开工写代码**；开工仍需 I-1…I-5 全绿。
> 效力链：用户决策 ＞ 跨端契约 U/F ＞ 本端规格副本 ＞ C-15 名表 ＞ 计划/冻结值口径 ＞ 本端 AGENTS/ARCH。
> 真源裁决：**wisdomdesign/contracts/<Component>.yaml 效力高于 android/docs/SPEC.md §2.10 副本、android/AGENTS.md 次级枚举行与历史冻结文档**；本文件遇到冲突一律“以契约为准”。
> 批次边界：**A-11 / A-13 不在本批**（A-11 图片形态、A-13 media 增量均属既有批；本批只冻结 9 件契约已落库组件）。

## 1. 冻结口径与读法

1. **参数并集**：契约 `params` 是重载并集，不等于单一 Kotlin 函数的形参列表。下面每件都给“函数签名（Android 主入口）+ 契约 params 并集表 + default + slots + enums 全量 case”，避免把 iOS 重载语义误当成 Android 可省略参数。
2. **参数名**：只认 `params[].name` = C-15 canonical；canonical 本身带 is 则照抄（本批无此类），canonical 不带 is 而 `params[].ios` 带 is（`isPresented`/`isVisible`）时去前缀为 `presented` / 例外 `visible`。**`params[].ios` 永远不是 Android 名来源。**
3. **默认值**：以契约 `params[].default` / `default` 为准；点号枚举默认（.neutral/.info/.half/.all/.standard/.text）写成 Kotlin `Enum.Case`；`durationMilliseconds = 3000` 为真源键（AGENTS §6 #13 / SPEC #28 的 `durationMillis` 是 Android 副本名）。
4. **枚举 case**：契约用 lowerCamel，Android 用 UpperCamel（PascalCase）；比较/自检时统一 `lowercase()`，大小写差异按 DIR-1 已登记，不算不一致。带关联值的 case（如 `fixed(WDBottomSheetDetent)`、`WDAlertAction.Role` / `WDActionSheetItem.Role` 的 role 值）保留契约写法，Android 用等价 sealed/枚举表达，case 名仍归一化比较。
5. **槽位**：契约 `slots` 是语义槽位名，不必逐字等于参数名；Android 槽位形态遵守 SPEC §2.4 与 C-15/契约，不新增 21 名词表之外的名字。
6. **Android 类型映射**：`Text`→`String`；`Binding<Bool>`→`Boolean` + 回调（`presented` / `visible` 为 C-15 受控值，回调名不在 C-15，沿用 SPEC `onDismissRequest` / `onDismiss` 并登记）；`() -> Content / Footer`→`@Composable () -> Unit`；枚举 lowercase→PascalCase。

---

## 2. 逐件签名冻结（9 件）

### 2.1 WDProgressBar

**Android 主函数签名（冻结；C-15 #15 canonical = value）**
```kotlin
@Composable
public fun WDProgressBar(
    value: Float?,
    modifier: Modifier = Modifier,
    segments: Int? = null,
    completed: Int? = null,
    label: String? = null,
    valueText: String? = null,
)
```
> `value` 是确定态受控值（C-15 #15：`progress → value`）；契约 `type = Double` 无 default，Android SPEC §2.3 映射为 `Float?`（`null` = 不确定态，U 系列语义两端一致），此类型差异属载体登记、不改 canonical 名。`segments` / `completed` 为分段 init 并集（与 `value` 互斥；`completed` 钳制到 `0..segments`），契约无 default，Android 以可空 `Int? = null` 表达“未走分段重载”。

| 契约 params[].name | 契约 type | 契约 default | Android 参数名/类型 | Android 默认值 | C-15/备注 |
| --- | --- | --- | --- | --- | --- |
| value | Double | —（必填；确定态） | value: Float? | — | **C-15 #15 canonical**；Android 载体 Float?，null = 不确定态 |
| segments | Int | —（分段 init） | segments: Int? | null | 与 value 互斥；无默认时走确定态 |
| completed | Int | —（分段 init） | completed: Int? | null | 钳制 0..segments |
| label | Text? | null | label: String? | null | 槽位 `label` |
| valueText | Text? | null | valueText: String? | null | 槽位 `valueText`；格式化归调用方（库内零文案） |

- slots（契约）：`label`, `valueText`。
- default（契约）：`label = null`, `valueText = null`（`value` / `segments` / `completed` 无 default）。
- enums 全量：契约 `enums: {}` ⇒ 无枚举。
- 受控值：`value`（C-15 #15；契约 params[].name = value，iOS 同名 value）。

### 2.2 WDProgressRing

**Android 主函数签名（冻结；C-15 #16 canonical = value）**
```kotlin
@Composable
public fun WDProgressRing(
    value: Float?,
    modifier: Modifier = Modifier,
    size: WDProgressRingSize = WDProgressRingSize.Standard,
    label: String? = null,
    valueText: String? = null,
)
```
> `value` 是受控值（C-15 #16：`progress → value`）；Android 载体 `Float?`（null = 不确定态），环径锁死属实现约束不进签名。

| 契约 params[].name | 契约 type | 契约 default | Android 参数名/类型 | Android 默认值 | C-15/备注 |
| --- | --- | --- | --- | --- | --- |
| value | Double | — | value: Float? | — | **C-15 #16 canonical**；Android 载体 Float? |
| size | WDProgressRingSize | .standard | size: WDProgressRingSize | WDProgressRingSize.Standard | 非受控值 |
| label | Text? | null | label: String? | null | 槽位 `label` |
| valueText | Text? | null | valueText: String? | null | 槽位 `valueText` |

- slots（契约）：`label`, `valueText`。
- default（契约）：`size = .standard`, `label = null`, `valueText = null`。
- enums 全量：`WDProgressRingSize{Standard, Compact}`（契约 `[standard, compact]` → UpperCamel，归一化 green）。
- 受控值：`value`（C-15 #16）。

### 2.3 WDAlert

**Android 主函数签名（冻结；C-15 #25 canonical = presented）**
```kotlin
@Composable
public fun WDAlert(
    presented: Boolean,
    onDismissRequest: () -> Unit,
    title: String,
    message: String? = null,
    actions: List<WDAlertAction> = emptyList(),
    onDismiss: (() -> Unit)? = null,
    modifier: Modifier = Modifier,
    content: (@Composable () -> Unit)? = null,
)
```
> `presented` 是受控值（C-15 #25：`visible → presented`；iOS 形参 `isPresented` 仅作 params[].ios）。契约 `content` 为“带输入变体的第二个重载”，无 default；Android 以可空尾 lambda 登记其在并集中的存在。`actions` 契约无 default，Android 以 `emptyList()` 表达无动作重载，并在此登记形态差异。回调 `onDismissRequest` / `onDismiss` 不在 C-15 范围，沿用 SPEC 现名。

| 契约 params[].name | 契约 type | 契约 default | Android 参数名/类型 | Android 默认值 | C-15/备注 |
| --- | --- | --- | --- | --- | --- |
| presented | Binding<Bool> | — | presented: Boolean | — | **C-15 #25 canonical**；iOS isPresented 仅作 params[].ios |
| title | Text | — | title: String | — | 槽位 `title` |
| message | Text? | null | message: String? | null | 槽位 `message` |
| actions | [WDAlertAction] | — | actions: List<WDAlertAction> | emptyList() | 槽位 `actions`；Android 空列表默认 |
| onDismiss | (() -> Void)? | null | onDismiss: (() -> Unit)? | null | 回调名不在 C-15；沿用 SPEC |
| content | () -> Content | —（仅第二重载） | content: (@Composable () -> Unit)? | null | 带输入变体重载；槽位不在契约 slots（slots=[title,message,actions]） |

- slots（契约）：`title`, `message`, `actions`（`content` 为重载构造，不计入 slots）。
- default（契约）：`message = null`, `onDismiss = null`（`presented` / `title` / `actions` / `content` 无 default）。
- enums 全量：`WDAlertAction.Role{Default, Cancel, Destructive}`（契约 `[default, cancel, destructive]` → UpperCamel；带类型前缀 `WDAlertAction.Role` 登记）。
- 受控值：`presented`（C-15 #25）。

### 2.4 WDBottomSheet

**Android 主函数签名（冻结；C-15 #26 canonical = presented）**
```kotlin
@Composable
public fun WDBottomSheet(
    presented: Boolean,
    onDismissRequest: () -> Unit,
    content: @Composable () -> Unit,
    modifier: Modifier = Modifier,
    detents: WDBottomSheetDetents = WDBottomSheetDetents.All,
    initialDetent: WDBottomSheetDetent = WDBottomSheetDetent.Half,
    interactiveDismissDisabled: Boolean = false,
    title: String? = null,
    closeButtonAccessibilityLabel: String,
    onCloseButtonTap: (() -> Unit)? = null,
    onDismiss: (() -> Unit)? = null,
    footer: (@Composable () -> Unit)? = null,
)
```
> `presented` 是受控值（C-15 #26：`visible → presented`；iOS isPresented 仅作 params[].ios）。契约把 `initialDetent` 列为组件参数（default `.half`），SPEC §2.2④ / AR-35 则把 `initialDetent` 移到 `rememberWDBottomSheetState`——**以契约为准**，主签名保留 `initialDetent` 组件参数并冻结 `.half` 默认；SPEC 的 state 形态作为附加重载登记、不改本签名。`closeButtonAccessibilityLabel` 契约无 default ⇒ 必填（F-08 读屏标签）。弹层几何冻结值（AGENTS §6 #12）：`Half = 0.5` / `Large = 0.92`；`max-width = 480`；`corner-radius = 32`；handle `36 × 5`、offset `8`——均为实现约束，不进参数表。`WDBottomSheetState` / `rememberWDBottomSheetState` 为 Android 专有形态（F38），不在本冻结签名内。

| 契约 params[].name | 契约 type | 契约 default | Android 参数名/类型 | Android 默认值 | C-15/备注 |
| --- | --- | --- | --- | --- | --- |
| presented | Binding<Bool> | — | presented: Boolean | — | **C-15 #26 canonical**；iOS isPresented 仅作 params[].ios |
| detents | WDBottomSheetDetents | .all | detents: WDBottomSheetDetents | WDBottomSheetDetents.All | 档集合；全量 case 见下 |
| initialDetent | WDBottomSheetDetent | .half | initialDetent: WDBottomSheetDetent | WDBottomSheetDetent.Half | 契约组件参数（SPEC 移到 state，以契约为准） |
| interactiveDismissDisabled | Bool | false | interactiveDismissDisabled: Boolean | false | 拖拽关闭开关 |
| title | Text? | null | title: String? | null | 槽位 `title` |
| closeButtonAccessibilityLabel | Text | — | closeButtonAccessibilityLabel: String | — | 必填读屏标签（F-08） |
| onCloseButtonTap | (() -> Void)? | null | onCloseButtonTap: (() -> Unit)? | null | 回调名不在 C-15 |
| onDismiss | (() -> Void)? | null | onDismiss: (() -> Unit)? | null | 回调名不在 C-15 |
| content | () -> Content | — | content: @Composable () -> Unit | — | 槽位 `content`；尾 lambda |
| footer | () -> Footer | — | footer: (@Composable () -> Unit)? | null | 槽位 `footer` |

- slots（契约）：`title`, `content`, `footer`。
- default（契约）：`detents = .all`, `initialDetent = .half`, `interactiveDismissDisabled = false`, `title = null`, `onCloseButtonTap = null`, `onDismiss = null`。
- enums 全量：`WDBottomSheetDetent{Half, Large}`（`half/large` → UpperCamel；几何 0.5/0.92 见 AGENTS #12）；`WDBottomSheetDetents{All, Fixed(detent: WDBottomSheetDetent)}`（`all` / `fixed(WDBottomSheetDetent)` → `All` 数据对象 + `Fixed` 数据类；默认 `All`）。**三枚举之一，全量 case 已冻结。**
- 受控值：`presented`（C-15 #26）。

### 2.5 WDActionSheet

**Android 主函数签名（冻结；C-15 #27 canonical = presented）**
```kotlin
@Composable
public fun WDActionSheet(
    presented: Boolean,
    onDismissRequest: () -> Unit,
    items: List<WDActionSheetItem>,
    onSelect: (WDActionSheetItem.ID) -> Unit,
    modifier: Modifier = Modifier,
    title: String? = null,
    message: String? = null,
    onCancel: (() -> Unit)? = null,
)
```
> `presented` 是受控值（C-15 #27：`visible → presented`；iOS isPresented 仅作 params[].ios）。`WDActionSheetItem` 值类型含 `id / label / role / icon`（`icon: WDIconName?` 为设计 27 §4 “带图标”变体，20pt），`items` 空数组断言属实现约束、不进签名。

| 契约 params[].name | 契约 type | 契约 default | Android 参数名/类型 | Android 默认值 | C-15/备注 |
| --- | --- | --- | --- | --- | --- |
| presented | Binding<Bool> | — | presented: Boolean | — | **C-15 #27 canonical**；iOS isPresented 仅作 params[].ios |
| title | Text? | null | title: String? | null | 槽位 `title` |
| message | Text? | null | message: String? | null | 槽位 `message` |
| items | [WDActionSheetItem] | — | items: List<WDActionSheetItem> | — | 槽位 `items` |
| onSelect | (WDActionSheetItem.ID) -> Void | — | onSelect: (WDActionSheetItem.ID) -> Unit | — | 回调名不在 C-15 |
| onCancel | (() -> Void)? | null | onCancel: (() -> Unit)? | null | 回调名不在 C-15 |

- slots（契约）：`title`, `message`, `items`。
- default（契约）：`title = null`, `message = null`, `onCancel = null`。
- enums 全量：`WDActionSheetItem.Role{Default, Destructive, Cancel}`（契约 `[default, destructive, cancel]` → UpperCamel；注意顺序与 `WDAlertAction.Role` 不同，逐件按契约登记）。
- 受控值：`presented`（C-15 #27）。

### 2.6 WDToast

**Android 主函数签名（冻结；C-15 #28 canonical = presented）**
```kotlin
@Composable
public fun WDToast(
    presented: Boolean,
    message: String,
    modifier: Modifier = Modifier,
    variant: WDToastVariant = WDToastVariant.Neutral,
    action: WDToastAction? = null,
    durationMillis: Int = 3000,
    onDismiss: (() -> Unit)? = null,
)
```
> `presented` 是受控值（C-15 #28：`visible → presented`；iOS isPresented 仅作 params[].ios）。契约真源键是 `durationMilliseconds`（default 3000，支持 ≥5000，AGENTS §6 #13）；SPEC #28 的 `durationMillis` 是 Android 副本名，本冻结以契约键语义锁 3000、Android 形参沿用 `durationMillis` 并显式登记差异。库内计时 + 悬停暂停 = 继续剩余时间（INT-4）属实现约束，不进签名。

| 契约 params[].name | 契约 type | 契约 default | Android 参数名/类型 | Android 默认值 | C-15/备注 |
| --- | --- | --- | --- | --- | --- |
| presented | Binding<Bool> | — | presented: Boolean | — | **C-15 #28 canonical**；iOS isPresented 仅作 params[].ios |
| variant | WDToastVariant | .neutral | variant: WDToastVariant | WDToastVariant.Neutral | **三枚举之一**，全量 case 见下 |
| message | Text | — | message: String | — | 槽位 `message` |
| action | WDToastAction? | null | action: WDToastAction? | null | 槽位 `actions`（Android 单 action 形态） |
| durationMilliseconds | Int | 3000 | durationMillis: Int | 3000 | 真源键 durationMilliseconds；Android 副本名 durationMillis（以契约为准锁值） |
| onDismiss | (() -> Void)? | null | onDismiss: (() -> Unit)? | null | 回调名不在 C-15 |

- slots（契约）：`message`, `actions`（Android 以 `action` 单值承载，槽位名仍按契约登记）。
- default（契约）：`variant = .neutral`, `action = null`, `durationMilliseconds = 3000`, `onDismiss = null`。
- enums 全量：`WDToastVariant{Neutral, Success, Warning, Danger}`（契约 `[neutral, success, warning, danger]` → UpperCamel，默认 Neutral）。**三枚举之一，全量 case 已冻结**；与 AGENTS §6 #22 四 case 完全一致（归一化后 0 差异）。
- 受控值：`presented`（C-15 #28）。

### 2.7 WDBanner

**Android 主函数签名（冻结；C-15 #29 canonical = visible，例外不改名）**
```kotlin
@Composable
public fun WDBanner(
    visible: Boolean,
    message: String,
    modifier: Modifier = Modifier,
    variant: WDBannerVariant = WDBannerVariant.Info,
    action: WDBannerAction? = null,
    dismissAccessibilityLabel: String? = null,
)
```
> `visible` 是受控值，**C-15 #29 例外：保持 visible，不进 `presented` 组**（行内可见，iOS isVisible 仅作 params[].ios）。软底（非玻璃）属实现约束，不进签名。

| 契约 params[].name | 契约 type | 契约 default | Android 参数名/类型 | Android 默认值 | C-15/备注 |
| --- | --- | --- | --- | --- | --- |
| visible | Binding<Bool> | — | visible: Boolean | — | **C-15 #29 canonical（例外，保持 visible）**；iOS isVisible 仅作 params[].ios |
| variant | WDBannerVariant | .info | variant: WDBannerVariant | WDBannerVariant.Info | **三枚举之一**，全量 case 见下 |
| message | Text | — | message: String | — | 槽位 `message` |
| action | WDBannerAction? | null | action: WDBannerAction? | null | 槽位 `actions`（Android 单 action 形态） |
| dismissAccessibilityLabel | Text? | null | dismissAccessibilityLabel: String? | null | 读屏标签；不在 C-15 |

- slots（契约）：`message`, `actions`。
- default（契约）：`variant = .info`, `action = null`, `dismissAccessibilityLabel = null`。
- enums 全量：`WDBannerVariant{Info, Warning, Danger}`（契约 `[info, warning, danger]` → UpperCamel，默认 Info）。**三枚举之一，全量 case 已冻结**；与 AGENTS §6 #22 三 case 完全一致（归一化后 0 差异）。
- 受控值：`visible`（C-15 #29 例外，不改为 presented）。

### 2.8 WDEmptyState

**Android 主函数签名（冻结；无受控值）**
```kotlin
@Composable
public fun WDEmptyState(
    title: String,
    modifier: Modifier = Modifier,
    icon: WDIconName? = null,
    message: String? = null,
    action: WDEmptyStateAction? = null,
)
```
> 无 C-15 受控值（#30 = —）。`icon: WDIconName?` 为语义键（Android 走 LocalWDIcons 注入，缺图保留占位尺寸），槽位名按契约 `icon` 登记。

| 契约 params[].name | 契约 type | 契约 default | Android 参数名/类型 | Android 默认值 | C-15/备注 |
| --- | --- | --- | --- | --- | --- |
| icon | WDIconName? | null | icon: WDIconName? | null | 槽位 `icon`；语义键注入 |
| title | Text | — | title: String | — | 槽位 `title` |
| message | Text? | null | message: String? | null | 槽位 `message` |
| action | WDEmptyStateAction? | null | action: WDEmptyStateAction? | null | 槽位 `actions`（Android 单 action 形态） |

- slots（契约）：`icon`, `title`, `message`, `actions`。
- default（契约）：`icon = null`, `message = null`, `action = null`。
- enums 全量：契约 `enums: {}` ⇒ 无枚举（WDIconName 为跨组件语义键，不在本件 enums 表）。
- 受控值：无（C-15 #30 = —）。

### 2.9 WDSkeleton

**Android 主函数签名（冻结；无受控值）**
```kotlin
@Composable
public fun WDSkeleton(
    modifier: Modifier = Modifier,
    variant: WDSkeletonVariant = WDSkeletonVariant.Text,
    lineCount: Int = 3,
    accessibilityLabel: String? = null,
)
```
> 无 C-15 受控值（#31 = —）。契约槽位“无”；SPEC #31 写 `lines = 3`，契约真源键为 `lineCount`，**以契约为准**冻结 `lineCount = 3`。减弱动效 → 静态灰块（第 7 个骨架静态）属实现约束，不进签名。本件属 M4 效果配额 ④ 的消费者。

| 契约 params[].name | 契约 type | 契约 default | Android 参数名/类型 | Android 默认值 | C-15/备注 |
| --- | --- | --- | --- | --- | --- |
| variant | WDSkeletonVariant | .text | variant: WDSkeletonVariant | WDSkeletonVariant.Text | 非受控值；全量 case 见下 |
| lineCount | Int | 3 | lineCount: Int | 3 | 真源键 lineCount（SPEC 副本写 lines，以契约为准） |
| accessibilityLabel | Text? | null | accessibilityLabel: String? | null | 读屏标签；不在 C-15 |

- slots（契约）：`无`（归一为空集合，不计入 21 名词表）。
- default（契约）：`variant = .text`, `lineCount = 3`, `accessibilityLabel = null`。
- enums 全量：`WDSkeletonVariant{Text, List, Card}`（契约 `[text, list, card]` → UpperCamel）。
- 受控值：无（C-15 #31 = —）。

---

## 3. 三枚举冻结（跨批核对）

| 枚举 | 契约全量 case（lowerCamel） | Android 全量 case（UpperCamel） | 默认 | 出现组件 | AGENTS §6 #22 对照 |
| --- | --- | --- | --- | --- | --- |
| `WDToastVariant` | neutral / success / warning / danger | `{Neutral, Success, Warning, Danger}` | Neutral | WDToast（§2.6） | 四 case 完全一致（归一化后 0 差异） |
| `WDBannerVariant` | info / warning / danger | `{Info, Warning, Danger}` | Info | WDBanner（§2.7） | 三 case 完全一致（归一化后 0 差异） |
| `WDBottomSheetDetent` + `WDBottomSheetDetents` | half / large；all / fixed(WDBottomSheetDetent) | `WDBottomSheetDetent{Half, Large}` + `WDBottomSheetDetents{All, Fixed(detent)}` | Half / All | WDBottomSheet（§2.4） | AGENTS §6 #12 冻结名逐字一致；几何 Half=0.5 / Large=0.92 |

> 归一化规则：Kotlin `name.lowercase()` 与契约 lowerCamel 比较；`Neutral/neutral`、`Half/half`、`Fixed/fixed` 等大小写差异属 DIR-1，不计不一致。`WDCardStyle` 是 M2 件，不在本批（AGENTS #22 列它仅作跨批提示）。

---

## 4. 契约 ↔ SPEC 副本（含次级冻结行）不一致清单与裁决

> 下面每条的裁决均为“**以契约为准（wisdomdesign/contracts/<Component>.yaml 效力高于 android/docs/SPEC.md §2.10 副本、android/AGENTS.md 次级行、历史冻结文档）**”。本文件不改副本源码，只登记冲突与落法。

| # | 位置 | SPEC/AGENTS 副本现文 | 契约真源 | 裁决（以契约为准） |
| --- | --- | --- | --- | --- |
| 1 | SPEC §2.10 #15 / §2.3 | `value: Float?`，`value = null` = 不确定态；`progress → value` | `value: Double`，无 default；`segments` / `completed` 分段 init 并集 | 以契约为准：受控值名 `value` 不变；Android 载体 `Float?` 登记为平台差异；补全 `segments` / `completed` 并集参数 |
| 2 | SPEC §2.10 #16 / §2.3 | `value = null`、环径锁死 | `value: Double` 无 default；`WDProgressRingSize{standard,compact}` default `.standard` | 以契约为准：补全 `size` 参数与枚举两 case；`value` 名一致 |
| 3 | SPEC §2.10 #25 WDAlert | `destructive = false` 关键默认；枚举列 — | params `presented/title/message/actions/onDismiss/content`；`WDAlertAction.Role:[default,cancel,destructive]`；无 `destructive: Bool` 参数 | 以契约为准：不设 `destructive` 布尔参数，改以 `WDAlertAction.Role.Destructive` 表达；补全枚举 3 case；`presented` 与 C-15 一致 |
| 4 | SPEC §2.2④ WDBottomSheet / AR-35 | `initialDetent` / `skipPartiallyExpanded` 只属于 `rememberWDBottomSheetState`，组件参数删 `initialDetent` | 契约组件 params 含 `initialDetent: WDBottomSheetDetent = .half` | **以契约为准**：主签名保留 `initialDetent` 组件参数并冻结 `.half`；SPEC 的 state 形态仅作附加重载登记 |
| 5 | AGENTS §6 #12 / SPEC #26 | detent 类型名与 case `WDBottomSheetDetent{Half,Large}` / `WDBottomSheetDetents{All,Fixed}`；几何 0.5/0.92、480、32、36×5/8 | 契约枚举 `WDBottomSheetDetent:[half,large]`、`WDBottomSheetDetents:[all,fixed(WDBottomSheetDetent)]` | 一致项按契约归一化冻结；几何冻结值（AGENTS #12）作为实现约束登记，不进参数表；`WDSheet*` 旧名不存在 |
| 6 | SPEC §2.10 #27 WDActionSheet | 枚举列 — | `WDActionSheetItem.Role:[default,destructive,cancel]` | 以契约为准：补全 role 枚举 3 case（顺序 default/destructive/cancel，与 WDAlert 不同）；`presented` 一致 |
| 7 | SPEC §2.10 #28 / §2.3 WDToast | `durationMillis = 3000`；`onDismiss` 暴露；枚举 4 case | 真源键 `durationMilliseconds = 3000`；`action: WDToastAction? = null`；`WDToastVariant:[neutral,success,warning,danger]` | 以契约为准：值 3000 锁定；Android 形参沿用 `durationMillis` 并登记副本名差异；补全 `action` 参数与 `onDismiss` |
| 8 | AGENTS §6 #22 / #13 WDToast | 三枚举列 `WDToastVariant{Neutral,Success,Warning,Danger}`；`WDToast.durationMillis=3000` | 契约 4 case + `durationMilliseconds` 真源键 | 一致；契约效力更高，若后续副本改 case 以契约为准；≥5000 支持属验收约束 |
| 9 | SPEC §2.10 #29 / F1 | `WDBanner` 保持 `visible`（行内可见，不进 presented 组） | 契约 `params[].name = visible`，`WDToastVariant` 之外 `WDBannerVariant:[info,warning,danger]` | 一致；**以契约为准**：`visible` 不改为 presented；补全 `dismissAccessibilityLabel` 与 `WDBannerAction` |
| 10 | AGENTS §6 #22 WDBanner | `WDBannerVariant{Info,Warning,Danger}` | 契约 `[info,warning,danger]`，默认 `.info` | 一致；归一化后 0 差异，默认 Info 以契约为准 |
| 11 | SPEC §2.10 #30 WDEmptyState | 关键默认 —；枚举 — | 4 params（icon/title/message/action）+ slots `[icon,title,message,actions]`；enums 空 | 以契约为准：补全 params/default/slots；无枚举、无受控值 |
| 12 | SPEC §2.10 #31 WDSkeleton | `lines = 3`；减弱动效 → 静态灰块 | 真源键 `lineCount: Int = 3`；`WDSkeletonVariant:[text,list,card]` | 以契约为准：参数名 `lineCount`（非 lines），补全 variant 枚举 3 case；槽位“无” |
| 13 | SPEC §2.10 逐行判定口径 / 弹层组 | `WDAlert/BottomSheet/ActionSheet/Toast` 受控值 `presented ← visible`，iOS is 前缀 = F1 | 契约 `params[].name = presented`，ios = isPresented；`WDBanner` = visible（例外） | 以契约为准：四件 Android 参数名逐字 `presented`，例外 `WDBanner.visible`；`params[].ios` 不进签名 |
| 14 | 批次边界（AGENTS §4.2 / 历史增量） | A-11 图片形态、A-13 media 增量 | 本批 9 件契约不含 A-11/A-13 条目 | 以契约为准：**A-11 / A-13 不在本批**，不写入本文件 9 件签名 |
| 15 | 所有含 is 前缀的契约 `params[].ios` | SPEC 已列 Android 去前缀 / 例外 | 本批 `isPresented`（Alert/BottomSheet/ActionSheet/Toast）、`isVisible`（Banner） | Android 公开参数只取 `params[].name`：presented×4 + visible×1；`params[].ios` 不是 Android 名来源 |

---

## 5. C-15 逐行自检（9 件 × params[].name）

| 组件 | C-15 canonical（受控值） | 契约 params[].name | 冻结签名中的 Android 参数名 | 结果 |
| --- | --- | --- | --- | --- |
| WDProgressBar | value（#15） | value, segments, completed, label, valueText | value, segments, completed, label, valueText | ✅ value 逐字一致；载体 Float? 已登记 |
| WDProgressRing | value（#16） | value, size, label, valueText | value, size, label, valueText | ✅ value 逐字一致 |
| WDAlert | presented（#25） | presented, title, message, actions, onDismiss, content | presented, title, message, actions, onDismiss, content | ✅ presented 逐字一致（iOS isPresented 不进签名） |
| WDBottomSheet | presented（#26） | presented, detents, initialDetent, interactiveDismissDisabled, title, closeButtonAccessibilityLabel, onCloseButtonTap, onDismiss, content, footer | presented, detents, initialDetent, interactiveDismissDisabled, title, closeButtonAccessibilityLabel, onCloseButtonTap, onDismiss, content, footer | ✅ presented 逐字一致；detent 家族名与 #12 冻结一致 |
| WDActionSheet | presented（#27） | presented, title, message, items, onSelect, onCancel | presented, title, message, items, onSelect, onCancel | ✅ presented 逐字一致 |
| WDToast | presented（#28） | presented, variant, message, action, durationMilliseconds, onDismiss | presented, variant, message, action, durationMillis, onDismiss | ✅ presented 逐字一致；durationMillis 为副本名，真源键 durationMilliseconds 已登记 |
| WDBanner | visible（#29，例外） | visible, variant, message, action, dismissAccessibilityLabel | visible, variant, message, action, dismissAccessibilityLabel | ✅ visible 逐字一致（不改为 presented） |
| WDEmptyState | —（#30） | icon, title, message, action | icon, title, message, action | ✅ 无受控值 |
| WDSkeleton | —（#31） | variant, lineCount, accessibilityLabel | variant, lineCount, accessibilityLabel | ✅ 无受控值；lineCount 以契约为准 |

**表末自检结论**：
- 9 件 × `params[].name` 与 C-15 canonical 逐行核对：**0 处受控值名不一致**。受控值逐件为 `selection`（本文件不含，见 M3）与本文件 `value×2 / presented×4 / visible×1`；三枚举 `WDToastVariant{BottomSheetDetent(s)} / WDBannerVariant / WDBottomSheetDetent(s)` 全量 case 归一化 green。
- 所有非受控参数名按契约 `params[].name` 或 SPEC 既有 Android 名逐行登记；`is` 前缀只出现在 `params[].ios`（isPresented/isVisible），不进 Android 公开签名。
- 枚举 `allCases` 归一化：`WDToastVariant` 4 case、`WDBannerVariant` 3 case、`WDBottomSheetDetent{Half,Large}` + `WDBottomSheetDetents{All,Fixed}`、`WDProgressRingSize{Standard,Compact}`、`WDSkeletonVariant{Text,List,Card}`、`WDAlertAction.Role{Default,Cancel,Destructive}`、`WDActionSheetItem.Role{Default,Destructive,Cancel}` 均以 `name.lowercase()` 对契约 lowerCamel，**全部匹配（绿）**。

---

## 6. 验证状态（本轮可跑 / 环境阻塞）

- `test -s android/docs/M4-SIGNATURE-FREEZE.md`：本文件落盘后非空检查应为 pass（命令输出见任务回执）。
- 静态自检：本文所有签名/默认值/枚举均逐行摘自 9 份契约 + SPEC §2.10/§2.2/§2.3 + AGENTS §6 #12/#13/#22，未运行生成器或编译。
- **【未验证 · 不在本任务范围】** Gradle 编译 / 单测 / `wisdomGate` / `apiDump` / `publishToMavenLocal`：本任务只写冻结文档；不得据此宣称任何 ABI、编译或门禁结论。

---

## 7. 变更纪律

1. 本文件是 M4 批前签名真源；实现若需改签名/默认值/枚举 case，必须先改 `wisdomdesign/contracts/<Component>.yaml`，再更新本文件与 SPEC 副本，不得反向操作。
2. 受控值名 `value / presented / visible` 由 C-15 + 契约锁定；`presented` 组不得回退到 `visible`，`WDBanner.visible` 例外不得并入。
3. 枚举新增 case = 源级 breaking；三枚举的 case 集合与几何/#13 冻结值变更必须走变更流程（AGENTS §9.4），不得在代码里悄悄偏离。
4. 冻结 ≠ 开工：本文件落盘只闭合 I-2 的“签名冻结”一项；开工仍看 I-1/I-3/I-4/I-5。
