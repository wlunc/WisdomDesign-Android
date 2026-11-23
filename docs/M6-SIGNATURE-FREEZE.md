# M6 批前签名冻结（Android · 1 件）

> 目的：为 Android M6「场景 + 回归发布」批的 1 件组件（**#37 WDAssigneePicker**）建立**签名真源**，满足 android/AGENTS.md §3.1 I-2 与 android/docs/DEV-PLAN.md §2.0 / §2.7 / §3.3 / §14.7 的批前门禁要求。
> 冻结时点：2026-11-22（Asia/Shanghai）。夜班时段未另问用户；按既有真源收敛。本文件只登记签名与契约核对结论，**不授权开工写代码**；开工仍需 I-1…I-5 全绿（冻结 ≠ 开工）。
> 效力链：用户决策 ＞ 跨端契约 U/F ＞ 本端规格副本 ＞ C-15 名表 ＞ 计划/冻结值口径 ＞ 本端 AGENTS/ARCH。
> **真源裁决**：`wisdomdesign/contracts/<Component>.yaml`（`params` / `slots` / `default` / `enums`）效力高于 `android/docs/SPEC.md` §2.10 副本、`android/AGENTS.md` 次级枚举行、`iOS/docs/M6-SIGNATURE-FREEZE.md` 及一切历史冻结文档；本文件遇冲突一律“**以契约为准**”。设计仓 `wisdomdesign/docs/specs/03-patterns.md` §37 是**设计口径真源**（尺寸/变体/状态/布局/无障碍），不由冻结文档自行改写。
> 批次边界：M6 = 1 件 composite（WDAssigneePicker）+ 无障碍回归 + 截图基线封板 + 发布前层 + 双端同 tag；**37 件在此批全部完成，tag 需两端同时打**（DEV-PLAN §2.7 / §14.7）。命名以契约文件名 `WDAssigneePicker.yaml` 为准。

## 1. 冻结口径与读法

1. **参数并集**：契约 `params` 是重载并集，不等于单一 Kotlin 函数的形参列表。本件有两个**编译期分离的重载**（单选 `selection: String?` + `onSelectionChange`，多选 `selection: Set<String>` + `onSelectionChange`），共有参数（`label` / `items` / `size` / `positionText` / `onOverflowTap` / `overflowAccessibilityLabel`）逐字同名；多选重载**不带** `unassigned`（冻结口径 D2 / iOS §2.1）。
2. **参数名**：只认 `params[].name` = C-15 canonical；本件 canonical = `selection`（← Android 旧名 `selectedIds`，14 行改名之一；SPEC §2.10 #37 / §2.4-C-15 改名段）。`params[].ios` 在本契约为同名 selection，不构成额外差异。
3. **默认值**：以契约 `params[].default` / `default` 为准：`unassigned = null`、`size = .standard`、`positionText = null`、`onOverflowTap = null`、`overflowAccessibilityLabel = null`；点号枚举默认 `.standard` 写成 Kotlin `WDAssigneePickerSize.Standard`。契约无 default 的参数即必填。
4. **枚举 case**：契约用 lowerCamel，Android 用 UpperCamel（PascalCase）；统一以 `name.lowercase()` 归一化比较，大小写差异按 DIR-1 已登记，不算不一致。本件唯一枚举 `WDAssigneePickerSize{Standard, Compact}` 与契约 `[standard, compact]` 全量一致。
5. **槽位**：契约 `slots: [items, label]`，与 SPEC §2.4 的 21 名词表及 `wisdomdesign/contracts/README.md` 组件类型名清单一致；`items` = 值数组，`label` = 组标签（如「指派给」，文案由调用方给，L-B）。
6. **Android 类型映射**：iOS `Text` → Android `String`；`Binding<String?>` → `String?` + `onSelectionChange: (String?) -> Unit`；`Binding<Set<String>>` → `Set<String>` + `onSelectionChange: (Set<String>) -> Unit`；逐项点击由调用方语义回传完整 Set（回调名不在 C-15，沿用 SPEC §2.10 判定口径⑤：`selection ↔ onSelectionChange`）。`WDAvatarValue` 复用已落库的 `WDAvatar` 值形态（照片/文字/图标回退链，M2 冻结）；`unassigned` 图标用契约 `icons.json` 的语义名 `unassigned`（Android = `person_off`，iOS = `person.fill.xmark`，`mirrorsInRTL=false`）。`positionText` 的 `(Int, Int) -> Text?` → `(Int, Int) -> String?`。`() -> Void` → `() -> Unit`。
7. **平台差异登记**：Android 用 `LazyRow` + `rememberLazyListState(initialFirstVisibleItemIndex = …)`（设计 §11），iOS 用 `ScrollView + HStack`；两者同属 F 条目（UI 框架载体自由），**不改变签名与受控值名**。位置朗读、溢出载体、双端 tag 时机见 §4.3 / §5。

---

## 2. 冻结签名（1 件）

### 2.1 WDAssigneePicker（设计 37 / composite #37）

**Android 主签名（冻结；C-15 #37 canonical = selection ← selectedIds）** — 两个编译期分离重载：

```kotlin
package io.github.wlunc.wisdom.components.composites.WDAssigneePicker

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import io.github.wlunc.wisdom.components.primitives.WDAvatar.WDAvatarValue

/** 尺寸档位：标准头像 40 / 外环外径 52；紧凑头像 32 / 外环外径 44（设计 37 §3/§4）。 */
public enum class WDAssigneePickerSize { Standard, Compact }

/** 一位候选人；avatar 复用 WDAvatar 的值形态（照片/文字/图标回退链）。 */
public data class WDAssigneePickerItem(
    public val id: String,                     // 稳定身份
    public val avatar: WDAvatarValue,          // 头像值；直径由组件按档位给
    public val accessibilityLabel: String,     // 读屏名（必填，L-B）
    public val name: String? = null,           // 可见名字（≤4 字由调用方保证；库仅截断）
    public val isEnabled: Boolean = true,      // 已离开家庭的成员 = false：40% 去饱和、仍可见、不可选
    public val unavailableReason: String? = null, // 读屏 hint（如「已离开，不可选」；文案调用方给）
)

/** 「未指派」虚拟项（仅单选重载）：首位固定、虚线圈 + unassigned 图标；点它清空选择。 */
public data class WDAssigneePickerUnassigned(
    public val label: String,                  // 可见名字（紧凑档不显示；调用方给）
    public val accessibilityLabel: String,     // 读屏名（必填）
)

/** 单选（默认）：nil = 未指派/未选；点已选项不取消（设计 37 §12）。 */
@Composable
public fun WDAssigneePicker(
    selection: String?,
    onSelectionChange: (String?) -> Unit,
    label: String,
    items: List<WDAssigneePickerItem>,
    modifier: Modifier = Modifier,
    unassigned: WDAssigneePickerUnassigned? = null,
    size: WDAssigneePickerSize = WDAssigneePickerSize.Standard,
    positionText: ((Int, Int) -> String?)? = null,
    onOverflowTap: (() -> Unit)? = null,
    overflowAccessibilityLabel: String? = null,
)

/** 多选（设计 37 §4「参与人」）：点已选项 = 移除；无「未指派」项。 */
@Composable
public fun WDAssigneePicker(
    selection: Set<String>,
    onSelectionChange: (Set<String>) -> Unit,
    label: String,
    items: List<WDAssigneePickerItem>,
    modifier: Modifier = Modifier,
    size: WDAssigneePickerSize = WDAssigneePickerSize.Standard,
    positionText: ((Int, Int) -> String?)? = null,
    onOverflowTap: (() -> Unit)? = null,
    overflowAccessibilityLabel: String? = null,
)
```

> 为什么两个重载：受控值类型不同（`String?` / `Set<String>`），按 iOS D1 / `WDChip` Q5 同口径做编译期分离，避免运行期模式串；契约 `params` 只登记默认（单选）形态，多选重载在 yaml 注释（第 5–6 行）与本文登记。`modifier` 为 Compose 惯例附加参数，不属于契约 params。

**契约 params 并集核对表（8 项）**

| 契约 params[].name | 契约 type | 契约 default | Android 参数名/类型（单选重载） | Android 默认值 | C-15 / 备注 |
| --- | --- | --- | --- | --- | --- |
| selection | Binding<String?> | —（必填） | selection: String? + onSelectionChange: (String?) -> Unit | — | **C-15 #37 canonical**（← selectedIds，14 行改名之一）；多选重载 = `Set<String>` + `(Set<String>) -> Unit` |
| label | Text | —（必填） | label: String | — | 槽位 `label`（组标签，L-B 调用方给） |
| items | [WDAssigneePickerItem] | —（必填） | items: List<WDAssigneePickerItem> | — | 槽位 `items`；空集合法（SPEC #37 默认） |
| unassigned | WDAssigneePickerUnassigned? | null | unassigned: WDAssigneePickerUnassigned? | null | 仅单选重载；点它把 selection 置 null |
| size | WDAssigneePickerSize | .standard | size: WDAssigneePickerSize | WDAssigneePickerSize.Standard | 非受控值 |
| positionText | ((Int, Int) -> Text)? | null | positionText: ((Int, Int) -> String?)? | null | 位置措辞由调用方给（L-B） |
| onOverflowTap | (() -> Void)? | null | onOverflowTap: (() -> Unit)? | null | 回调名不在 C-15；库不自行弹面板 |
| overflowAccessibilityLabel | Text? | null | overflowAccessibilityLabel: String? | null | 溢出片读屏标签（L-B） |

- slots（契约）：`items`, `label`。
- default（契约）：`unassigned = null`, `size = .standard`, `positionText = null`, `onOverflowTap = null`, `overflowAccessibilityLabel = null`。
- enums 全量：`WDAssigneePickerSize{Standard, Compact}`（契约 `[standard, compact]`；归一化 `name.lowercase()` 逐字匹配）。
- 受控值：`selection`（C-15 #37，单选 `String?` / 多选 `Set<String>` 同名不同型，契约 README 第 67/79 行已登记）。

**选择器值类型设计口径**（Android 落地约束，不改签名）：

| 设计 / iOS 冻结口径 | Android 落地口径 |
| --- | --- |
| 标准：头像 40 / 间距 `space.4`=12 / 选中外环 2pt + 4 间隙（外径 52） | 项槽 52（紧凑 44），槽间距 12；选中环 52 槽 2pt 描边（内边 48）+ 头像**静止 1.0**；选中只做 200ms 弹到 1.05 再回弹（D11），不常驻放大 |
| 紧凑：头像 32 / 不显示名字 / 外环 44 | `WDAssigneePickerSize.Compact`；热区仍 ≥48（见下方「热区」条） |
| 名字与头像间距 `space.2`=4；`caption1`；≤4 字截断 | 同口径（令牌间距 / `WDType.caption1`），调用方保证 ≤4 字，库只截断 |
| 未指派项：52 虚线圈 + `person.fill.xmark`，选中换 2pt 品牌实线圈 | Android 图标语义名 `unassigned` → `WDIconName.PersonOff`（契约 `icons.json` 的 `person_off`）；虚线圈 1.5pt `borderHairlineStrong`、dash 3/3；首位固定 |
| 最多显示 6 个（含未指派），超出 `+n` | `maxVisible = 6`；`+n` 圆片样式复用 `WDAvatarStack` 溢出片（安卓侧已落库组件） |
| 选中：品牌色 + 600；未选 `text.secondary` | 名字颜色按 `WDTheme.colors.textBrand` / `textSecondary`；选中态字重 600 |
| 选中动效 200ms bouncy + 环 160ms 淡入；按下 0.94 / 100ms；滚到选中 240ms gentle | `WDMotion` 包装；Reduce Motion 时无动画；触觉 `WDHaptics.toggle()` 一次/次有效操作 |
| 禁用成员 40% 去饱和、仍可见；整体禁用全 40% | `isEnabled=false` ⇒ 该项 40% alpha + 去饱和；**仍在无障碍树**，hint = `unavailableReason`；整体禁用（U6：`disabled` 最高优先级且吞输入） |
| 横向滚动，初始滚到选中项；第 6 位之后选中 ⇒ 替换进可见窗口 | Android `LazyRow` + `rememberLazyListState(initialFirstVisibleItemIndex=…)`；选中项不在窗口时置换进可见区（D9）；Reduce Motion 直接定位 |
| 热区 ≥44×44（视觉 40 / 紧凑 32） | Android 触控双键 `WDSize.touchTargetMin = 48`（冻结值 #8 / U8），布局盒 = 48，`.wdTouchTarget()`，不与相邻项重叠；紧凑档只缩视觉不缩热区（M6 十问 Q8） |
| 组标签 `footnote` / `text.secondary` | `WDType.footnote` + `textSecondary`；与组间距取令牌默认 |
| 与下方内容间距 `space.5` / 横向内边距 `space.5` | **调用方给**（D8；库内组件统一不自带外边距） |

---

## 3. 设计口径 → Android 落地逐条可判（含 M6 十问映射）

> 设计真源 = `wisdomdesign/docs/specs/03-patterns.md` §37（§1 用途 / §2 解剖 / §3 尺寸 / §4 变体 / §5 状态 / §6 布局 / §7 内容 / §8 交互 / §9 动效 / §10 无障碍 / §11 平台差异 / §12 验收）；M6 十问 = `android/docs/DEV-PLAN.md` §20.6 第 1952–1963 行。

| 设计 § / 十问 | 结论 | 冻结落点 / 实现约束 |
| --- | --- | --- |
| §3 / Q1 | 头像 40、间距 12、外环 2pt+4（外径 52）、名字间距 4 | 值类型 + 项槽 52/44；令牌间距，禁裸值（G2） |
| §4 / Q2 | 四变体齐：单选 / 多选 / 带未指派 / 紧凑 | 两个重载 + `unassigned` + `WDAssigneePickerSize` |
| §5 / Q3 | 五态齐：未选 / 选中 / 按下 / 禁用成员 / 整体禁用 | U6 全序串 `disabled > loading > pressed > focused > hover > default`；`isEnabled` + `unavailableReason` |
| §10 / Q4 | 整组 `radiogroup`（单选）/ `group`（多选）+ 组标签 | Compose 无 `radiogroup` trait ⇒ 单选项 `Role.RadioButton` + `semantics.selected`；整组语义承载 `label`（差异登记，同 iOS §2.2 口径） |
| §10 / Q5 | 每项朗读「妈妈，已选中，单选按钮，第 2 项，共 4 项」 | `accessibilityLabel` + `stateDescription` + 可选 `positionText(index, total)`；位置文案 L-B，nil = 不朗读位置（差异登记） |
| §10 / Q6 | 已离开成员读「已离开，不可选」而非静默禁用 | `isEnabled=false` 留在树 + `unavailableReason` 作 hint；禁用态不做清空语义 |
| §2/§8 / Q7 | 「未指派」可聚焦、不是空白 | `unassigned` 非 null 时首位渲染；点击回传 null（单选）并触发 `WDHaptics.toggle()` |
| §4 / Q8 | 紧凑只缩尺寸、不缩热区 | `WDAssigneePickerSize.Compact` 视觉 32/44，布局盒 `WDSize.touchTargetMin`=48 |
| §7 / Q9 | 头像颜色按成员 ID 固定 | `WDAvatarValue` 按 ID 构造并复用 `WDAvatar` 的 ID→颜色规则（实现约束；签名不变） |
| §4 / Q10 | 多选给「已选 n 人」汇总朗读 | 汇总句由调用方提供（L-B，零文案）；库不内置数字朗读模板。若用户要求库强制播报，须新增参数（改契约）——见 §5 P-1 |
| §8 / D4 | 长按成员资料浮层 | **不做**：库无成员资料内容模型（同 `WDAvatarStack`），差异登记 |
| §8 / D3 | `+n` 展开完整列表 | 库只调 `onOverflowTap`；展开载体由调用方决定（不内置 `WDBottomSheet`），差异登记 |
| §12 | 单选点已选项不取消 | 实现约束：`selection == item.id` 时不回调、不给触觉 |
| §11 | 横向滚动不与页面纵向冲突 | `LazyRow` 嵌套时禁用过度回弹（平台实现细节，F 载体内自由） |

---

## 4. C-15 核对、I-1…I-5 入口与 D1–D10 冻结口径

### 4.1 C-15 逐行核对（本件 1 行）

| 组件 | C-15 canonical（受控值） | 契约 params[].name | 冻结签名中 Android 参数名 | 结果 |
| --- | --- | --- | --- | --- |
| WDAssigneePicker（#37） | **selection**（← selectedIds；14 行改名之一） | selection, label, items, unassigned, size, positionText, onOverflowTap, overflowAccessibilityLabel | 单选：selection + onSelectionChange: (String?) -> Unit；多选：selection + onSelectionChange: (Set<String>) -> Unit；其余逐字同名 | ✅ selection 逐字一致；**0 处不一致** |

**自检结论**：本件 1 × 8 个 `params[].name` 与冻结签名逐行对齐，0 处受控值名不一致；`is` 前缀在本契约不出现；枚举 1 个（`WDAssigneePickerSize`）归一化全量匹配；回调名 `onSelectionChange` 不在 C-15，沿用 SPEC §2.10 判定口径⑤。

### 4.2 I-1…I-5 入口判据核对

| # | 判据（DEV-PLAN §2.0） | 本轮核对结果 | 依据 / 判定 |
| --- | --- | --- | --- |
| **I-1** | 上一里程碑出口已判定通过 | **⚠️ 部分满足（技术判据 5/7，出口报告已落盘但存在【未验证】项）** | `android/docs/M5-EXIT-REPORT.md` 已落盘；7 条中 ①④⑤⑥⑦ 通过、②③（2.0/RTL 截图、性能数字）记【未验证】留 M6 封板。M5 门禁 `wisdomGate` exit 0（3m1s）、195/195 单测、apiDump 绿。按 iOS M6 先例（项目负责人 2026-11-14 豁免 nightly₃）本端 M5 已判出口通过；**若 captain 要求严格全项通过，则 I-1 尚未闭合，需升级**。 |
| **I-2** | 批前签名冻结会通过：1 件签名 + 契约 `params/slots/default` 入库 | **✅ 本文件 + 契约已入库** | 本文件 §2 冻结签名 + §4.1 与 C-15 逐行 0 不一致；`wisdomdesign/contracts/WDAssigneePicker.yaml` 已落库（8 params + 2 slots + 5 defaults + 1 enum） |
| **I-3** | 令牌 / 契约已冻结 | **✅** | `wisdomdesign/tokens/wisdom.tokens.json` 含 `schemes`（M0-1 冻结，实测 grep 命中）、32 色槽、玻璃档位、配额 7 条、弹簧 μ=1.0、行高单值键均已生效；21 行清单 deferral 留痕见 DEV-PLAN §7 / CHANGELOG |
| **I-4** | 门禁在本仓可跑且为绿 | **✅（以 M5 出口实测为准）** | M5 出口报告 §3 七条命令全绿：`wisdomGate` exit 0、G1–G13 全绿、apiCheck PASS；M6 本件尚未开工，无新门禁可跑（冻结 ≠ 开工） |
| **I-5** | 未闭合前置项都有默认执行项 | **✅（有 2 处待确认不阻塞开工但需人工拍板，见 §5）** | V1/V14（2.0 截图/插件）留 M6 封板；V4（`publishToMavenLocal`）留 M6 发布前层；D1–D10 均有默认执行项；§5 的 P-1（多选汇总朗读）/ P-2（双端 tag 时序）两项待人工确认 |

> **冻结 ≠ 开工**：本文件只闭合 I-2；开写 `WDAssigneePicker` 仍需 I-1（严格口径下 M5 两项【未验证】回填）与 I-5 的确认项落地。

### 4.3 D1–D10：iOS 侧已冻结 → Android 落地口径（含差异登记）

> 来源：iOS `docs/M6-SIGNATURE-FREEZE.md` §5（2026-11-14 冻结）+ `wisdomdesign/contracts/WDAssigneePicker.yaml`；Android 落地口径按现有真源推导，**不新造设计决定**。

| # | iOS 冻结结论 | Android 落地口径 | 差异 / 登记 |
| --- | --- | --- | --- |
| **D1** | 两个 init 编译期分离（`Binding<String?>` / `Binding<Set<String>>`） | 两个 `@Composable` 重载（`String?` / `Set<String>` + 配对回调），同 `WDChip` 三 init 的“重载分离”口径 | DIR：Swift init → Kotlin overload，U2 清单登记 |
| **D2** | 内置「未指派」虚拟项（仅单选），`selection==nil` = 未指派 | `WDAssigneePickerUnassigned` 值类型 + 单选重载 `unassigned`；点击回传 null | 无 |
| **D3** | 溢出 `+n` 走 `onOverflowTap` 回调，库不自弹 `WDBottomSheet` | 同口径；`overflowAccessibilityLabel` 于溢出可见时由调用方给 | **差异登记**：设计 §8 写“展开 `WDBottomSheet`”，冻结取 D3 回调口径（库零内容依赖） |
| **D4** | 长按成员资料浮层不做 | 不做 | **差异登记**（设计 §8 有长按，冻结不做） |
| **D5** | 已离开成员 `isEnabled=false` + `unavailableReason: Text?`，40% 去饱和 | `isEnabled=false` + `unavailableReason: String?`；静态禁用态（非模糊） | 无 |
| **D6** | 名字 `name: Text?`（≤4 字由调用方保证，库只截断）；读屏 `accessibilityLabel` 必填 | `name: String? = null` + `accessibilityLabel: String` 必填 | 无 |
| **D7** | 位置朗读可选闭包 `positionText(index, total)`，nil = 不朗读 | `positionText: ((Int, Int) -> String?)? = null` | **差异登记**（Compose 无 `radiogroup` trait；同 `WDRadio`③ 已登记） |
| **D8** | 外边距 16 由调用方给 | 同口径；库不自带外边距 | 无 |
| **D9** | 选中项在第 6 位之后 ⇒ 替换进可见窗口 | `LazyRow` + `rememberLazyListState(initialFirstVisibleItemIndex=…)`；置换是实现细节 | **差异登记**（依设计 §11 的 Android `LazyRow` 载体） |
| **D10** | 双端 tag：iOS 先行；`v1.0.0` 待 Android 追平后两端同时打 | 本轮 Android M6 组件完成后双端同 tag `v1.0.0`；tag 只增不改 | **待确认**：iOS 冻结时点（2026-11-14）记 Android 在 M1，当前 Android 已推进到 M6，但两端实际 tag 时序需 captain/项目负责人确认（见 §5 P-2） |

> 补充：iOS D11（2026-11-14 视觉复核）的修正项（52 虚线圈 + `person.fill.xmark`、头像静止 1.0、项槽间距 12、选中名品牌 600）是**设计口径修订**，已并入本文 §2/§3 值类型表，不再单列。

### 4.4 需登记的差异汇总（不阻塞冻结）

| # | 差异 | 两端形态 | 登记 |
| --- | --- | --- | --- |
| 1 | 受控值 API 形态 | iOS `Binding` / Android 值 + 回调 | U2 / F48（跨端惯例，已登记于 M5 冻结 §1） |
| 2 | 溢出展开载体 | 两端都走回调（库不弹），设计稿写 `WDBottomSheet` | D3 差异登记 |
| 3 | 长按资料浮层 | 两端均不做 | D4 差异登记 |
| 4 | 角色语义 | iOS 逐项 `.isSelected`（无 `radiogroup` trait） / Android `Role.RadioButton` + `semantics.selected`（无 `radiogroup`） | D7 差异登记 |
| 5 | 位置 / 汇总朗读措辞 | 两端都由调用方给（L-B）；iOS 冻结可选，Android 多选汇总未内置模板 | D7 + §5 P-1 |
| 6 | 触控热区 | iOS 44 / Android 48（`WDSize.touchTargetMin`） | U8 / F1（冻结值 #2/#8） |
| 7 | 列表载体 | iOS `ScrollView+HStack` / Android `LazyRow` + `rememberLazyListState` | F（平台载体自由；设计 §11 已明示） |
| 8 | 双端 tag 时机 | iOS 2026-11-14 记 Android 在 M1，冻结为“iOS 先行、tag 待 Android 追平”；现 Android 进入 M6 | D10 + §5 P-2 |

---

## 5. 待 captain 询问用户（发现的设计口径冲突 / 无法从真源推导的决定）

> 本节只列**真正无法从既有真源推导**或**出现矛盾**的条目；其余均按 §2/§4 冻结，不自行发明。请 captain 转用户确认后回填本节；**冻结文件本身不因本节而失效**（签名与契约核对已闭合）。

| # | 问题 | 冲突 / 缺口 | 本文件临时口径（不自行决定，仅记录） | 需谁拍板 |
| --- | --- | --- | --- | --- |
| **P-1** | 多选「已选 n 人」汇总朗读（M6 十问 Q10） | DEV-PLAN §20.6 Q10 要求多选给汇总朗读；但设计 §10 只描述逐项朗读（「第 n 项，共 m 项」），契约无汇总参数；L-B 禁止库内置文案模板。**无法从真源推出由谁给汇总句**。 | 库不内置汇总文案；`label` / `positionText` 由调用方给。若用户要求库强制播报，则须新增参数（改契约，签名变更）。 | 用户 / 设计 |
| **P-2** | 双端 tag `v1.0.0` 的实际时序 | iOS 冻结记“本轮只做 iOS，Android 在 M1”；现 Android 已进入 M6，但两端是否已达“同时打 tag”的状态、以及 M5 两项【未验证】（2.0 截图 / 性能数字）是否沿用 iOS 的豁免先例，真源无现时结论。 | 记录为待确认；本文件不替用户拍板 tag 时点，也不把 M5【未验证】写成通过。 | 项目负责人 / captain |

> 任务提示举的“溢出载体”样例已由 D3 冻结为 `onOverflowTap` 回调，**不再询问**；仅 P-1 / P-2 待确认。除这两项外，未发现其它设计口径矛盾；D3/D4/D7/D9 的差异均为 iOS 冻结文档已明确拍板并登记的“已接受差异”。

---

## 6. 验证状态（本轮可跑 / 环境阻塞）

- `test -s android/docs/M6-SIGNATURE-FREEZE.md`：本文件落盘后非空检查应为 pass（命令输出见任务回执）。
- 静态自检：本文所有签名 / 默认值 / 枚举 case 均逐行摘自 `wisdomdesign/contracts/WDAssigneePicker.yaml`、`wisdomdesign/contracts/README.md`、`wisdomdesign/contracts/icons.json`、`wisdomdesign/docs/specs/03-patterns.md` §37、`android/docs/SPEC.md` §2.10 #37 / §2.4、`android/docs/DEV-PLAN.md` §2.0 / §2.7 / §14.7 / §20.6、`android/docs/M5-SIGNATURE-FREEZE.md` 格式与 `iOS/docs/M6-SIGNATURE-FREEZE.md` D1–D11，未运行生成器或编译。
- 枚举与受控值的机器化断言（`allCases` 归一化、C-15 逐行 0 不一致）属实现期门禁（G 系列 + 契约断言），本任务只写冻结文档。
- **【未验证 · 不在本任务范围】** Gradle 编译 / 单测 / `wisdomGate` / `apiDump` / `publishToMavenLocal` / 真机无障碍审计 / 截图封板：本任务只写冻结文档；不得据此宣称任何 ABI、编译或门禁结论。
- 已读且未修改的外部真源：`iOS/docs/M6-SIGNATURE-FREEZE.md`、`wisdomdesign/contracts/WDAssigneePicker.yaml`、`wisdomdesign/contracts/README.md`、`wisdomdesign/contracts/icons.json`、`wisdomdesign/docs/specs/03-patterns.md` §37、`wisdomdesign/tokens/wisdom.tokens.json`（只读 grep）。

## 7. 变更纪律

1. 本文件是 M6 批前签名真源；实现若需改签名 / 默认值 / 枚举 case，必须先改 `wisdomdesign/contracts/WDAssigneePicker.yaml`，再更新本文件与 SPEC 副本，不得反向操作。D11 的视觉修订已并入本文，不得回退到 iOS 初稿口径。
2. 受控值名 `selection` 由 C-15 #37 + 契约锁定；多选同名不同型需在契约注释保留（README 第 67/79 行已登记）。
3. 枚举新增 case = 源级 breaking；`WDAssigneePickerSize` 的 case 集合与默认值变更必须走变更流程（AGENTS §9.4），不得在代码里悄悄偏离。
4. **冻结 ≠ 开工**：本文件落盘只闭合 I-2；开工仍看 I-1 / I-3 / I-4 / I-5，§5 的 P-1/P-2 需人工确认后方可声称“入口全绿”。
5. 本文只写 `android/docs/`：未修改任何 `wisdomdesign/`、`iOS/` 文件或团队状态文件；未执行 git 提交。
