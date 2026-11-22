# M3 批前签名冻结（Android · 1 件）
> 目的：为 Android M3 封板批的 `WDListSection` 建立**签名真源**，满足 android/AGENTS.md §3.1 I-2 与 android/docs/SPEC.md §2.10 / §4.2 的批前门禁要求。
> 冻结时点：2026-11-22（Asia/Shanghai）。本文件只登记签名与契约核对结论，**不授权开工写代码**；开工仍需 I-1…I-5 全绿。
> 效力链：用户决策 ＞ 跨端契约 U/F ＞ 本端规格副本 ＞ C-15 名表 ＞ 计划/冻结值口径 ＞ 本端 AGENTS/ARCH。
> 真源裁决：**wisdomdesign/contracts/WDListSection.yaml 效力高于 android/docs/SPEC.md §2.10 副本、android/AGENTS.md 次级行与历史文档**；本文件遇到冲突一律“以契约为准”。
> 写入范围：仅本文件；未改契约、SPEC 正文、AGENTS 正文、生成物或源码。

## 1. 冻结口径与读法

1. **参数并集**：契约 `params` 是重载并集，不等于单一 Kotlin 函数的形参列表。下面给“函数签名（Android 主入口）+ 契约 params 并集表 + default + slots + enums 全量 case”。
2. **参数名**：只认 `params[].name` = C-15 canonical；`params[].ios` 永远不是 Android 名来源。C-15 #19 明确规定 `WDListSection` 的受控值是 `selection`（← `selected`），契约名与 Android 名均为 `selection`。
3. **默认值**：以契约 `params[].default` / `default` 为准；空集合默认写成 `emptySet()`，`null` 保持可空。
4. **枚举 case**：本件契约 `enums: {}`（无枚举）；不得从 SPEC 副本补造枚举行。
5. **槽位**：契约 `slots = [header, items, footer]`，Android 以组合 lambda / 列表参数承载；槽位名保持契约登记。
6. **Android 类型映射**：`Text`→`String`；`[Item]`→`List<Item>`；`Set<Item.ID>`→`Set<Item.ID>`（C-15 canonical 类型逐字保留）；`Binding<T>`→`T` + 回调；`() -> Content / Footer`→`@Composable () -> Unit`；`WDListSectionAction?` 为带 label/action 的值类型。

---

## 2. 逐件签名冻结（1 件）

### 2.1 WDListSection

**Android 主函数签名（冻结；C-15 #19 canonical = selection）**
```kotlin
@Composable
public fun <Item> WDListSection(
    items: List<Item>,
    selection: Set<Item.ID>,
    onSelectionChange: (Set<Item.ID>) -> Unit,
    header: String? = null,
    headerAction: WDListSectionAction? = null,
    row: @Composable (item: Item, context: WDListSectionRowContext) -> Unit,
    footer: (@Composable () -> Unit)? = null,
    modifier: Modifier = Modifier,
)
```
> `selection` 是受控值，类型按契约逐字冻结为 `Set<Item.ID>`；`items` 与 `row` 为必填（契约无 default）；`header` 在契约中无 default，但 SPEC §2.4 / §3.1 槽位规则允许空头，Android 主签名以 `String? = null` 表达“无标题”重载语义，并在此显式登记为 Android 侧形态差异（槽位名仍为 `header`）。`footer` 契约默认 `EmptyView`，Android 以 `null` 等价表达（无尾 lambda 即空 Footer）。`headerAction` 行上下文类型 `WDListSectionAction(label:action:)`、`WDListSectionRowContext(isSelected:isLast:)` 为契约行注释给定的值类型，不改签名。回调名 `onSelectionChange` 不在 C-15 范围，按 C-15 §5 配对建议锁定 `selection ↔ onSelectionChange`。

| 契约 params[].name | 契约 type | 契约 default | Android 参数名/类型 | Android 默认值 | C-15/备注 |
| --- | --- | --- | --- | --- | --- |
| items | [Item] | —（必填） | items: List<Item> | — | 槽位 `items`；值数组 |
| selection | Set<Item.ID> | [] | selection: Set<Item.ID> | —（受控值必填；空集由调用方传 emptySet()） | **C-15 #19 canonical**；iOS 同名 selection；契约 default `[]` = 空集合语义 |
| header | Text | — | header: String? | null | 槽位 `header`；无标题重载 = null |
| headerAction | WDListSectionAction? | null | headerAction: WDListSectionAction? | null | 标题动作值类型 `WDListSectionAction(label:action:)` |
| row | (Item, WDListSectionRowContext) -> Row | — | row: @Composable (item: Item, context: WDListSectionRowContext) -> Unit | — | 行构造闭包；上下文 `WDListSectionRowContext(isSelected:isLast:)` |
| footer | () -> Footer | — | footer: (@Composable () -> Unit)? | null | 槽位 `footer`；null = EmptyView |

- slots（契约）：`header`, `items`, `footer` — 三项逐字冻结，与 SPEC §2.4-U3 槽位表第 19 行一致。
- default（契约）：`selection = []`（空集）; `headerAction = null`; `footer = EmptyView（Footer == EmptyView 的重载）`。`items` / `header` / `row` 契约无 default ⇒ 不作可省略参数。
- enums 全量：契约 `enums: {}` ⇒ **无枚举**（不引入 `WDSectionStyle` 等副本外类型；末行无分隔属布局语义，非枚举）。
- 受控值：`selection: Set<Item.ID>`（C-15 #19；契约 params[].name = selection，iOS 同名 selection；历史副本 “selected→selection” 已收口）。

---

## 3. C-15 逐行自检（1 件 × params[].name）

| 组件 | C-15 canonical（受控值） | 契约 params[].name | 冻结签名中的 Android 参数名 | 结果 |
| --- | --- | --- | --- | --- |
| WDListSection | selection（#19） | items, selection, header, headerAction, row, footer | items, selection, header, headerAction, row, footer | ✅ selection 逐字一致；类型 Set<Item.ID> 与 C-15/契约一致 |

**自检结论**：`params[].name` 与 C-15 canonical 逐行核对 **0 处受控值名不一致**；枚举无 case（契约空表）⇒ 归一化不适用；`is` 前缀不出现在任何 Android 公开参数名中。

---

## 4. 契约 ↔ SPEC 副本不一致清单与裁决

> 每条裁决均为“**以契约为准（wisdomdesign/contracts/WDListSection.yaml 效力高于 android/docs/SPEC.md §2.10 副本、android/AGENTS.md 次级行、历史文档）**”。本文件不改副本源码，只登记冲突与落法。

| # | 位置 | SPEC/AGENTS 副本现文 | 契约真源 | 裁决（以契约为准） |
| --- | --- | --- | --- | --- |
| 1 | SPEC §2.10 #19 | 受控值写 “`selection`（← `selected`）”；关键默认仅 “末行无分隔”；枚举 — | `params[].name = selection`, `type = Set<Item.ID>`, `default = []`；`enums: {}` | **以契约为准**：冻结 `selection: Set<Item.ID>` 受控值及其空集默认语义；历史名 `selected` 不得进签名；“末行无分隔”是实现约束，不构成枚举或参数 |
| 2 | SPEC §2.4 槽位表 / §2.10 #19 | 槽位列 `header / footer / items`（顺序与契约 `[header, items, footer]` 不同） | `slots = [header, items, footer]` | 以契约为准：槽位集合相同，登记顺序按契约 `header → items → footer`；不新增槽位名 |
| 3 | SPEC §2.10 逐行判定口径 ④ | “尚未出完整签名的 #19 在 M3 出签名时直接按本表命名” | 契约已落库 6 个 params + 3 个 slots + default + 空 enums | 以契约为准：按 params 并集冻结完整签名；`items` / `header` / `row` 无契约 default ⇒ 必填；`headerAction` / `footer` 按契约默认 |
| 4 | SPEC §2.10 #19 关键默认 | 仅 “末行无分隔” | `default: { selection: [], headerAction: null, footer: EmptyView }` | 以契约为准：补全 `selection=[]` / `headerAction=null` / `footer=EmptyView` 三项默认；“末行无分隔”作为实现约束保留，不写进参数表 |

---

## 5. 验证状态（本轮可跑 / 环境阻塞）

- `test -s android/docs/M3-SIGNATURE-FREEZE.md`：本文件落盘后非空检查应为 pass（命令输出见任务回执）。
- 静态自检：本文签名/默认值/槽位/枚举均逐行摘自 `wisdomdesign/contracts/WDListSection.yaml` + SPEC §2.10/§2.4 + AGENTS §6 #15；未运行生成器或编译。
- **【未验证 · 不在本任务范围】** Gradle 编译 / 单测 / `wisdomGate` / `apiDump`：本任务只写冻结文档；不得据此宣称任何 ABI 或编译结论。

---

## 6. 变更纪律

1. 本文件是 M3 批前签名真源；实现若需改签名/默认值/槽位，必须先改 `wisdomdesign/contracts/WDListSection.yaml`，再更新本文件与 SPEC 副本，不得反向操作。
2. `selection` 受控值名与类型 `Set<Item.ID>` 由 C-15 #19 + 契约锁定；不得回退到 `selected`，也不得以 `List` / `Int` 替换 ID 集合类型。
3. 冻结 ≠ 开工：本文件落盘只闭合 I-2 的“签名冻结”一项；开工仍看 I-1/I-3/I-4/I-5。
