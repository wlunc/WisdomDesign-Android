# M3 封板 + M4 全量交付物 · 独立评审报告

> 评审人：android-reviewer（独立评审，未参与实现）
> 评审时间：2026-11-22（Asia/Shanghai）
> 评审对象：t7（M3 封板 + M4 集成）及其前置 t1–t6 交付物
> 契约链：用户决策 ＞ 跨端契约 U/F（`wisdomdesign/contracts/*.yaml`）＞ 本端 SPEC 副本 ＞ C-15 名表 ＞ 冻结值口径 ＞ 本端 AGENTS/ARCH
> 写入范围：仅本报告 `android/docs/M3-M4-REVIEW.md`；只读 wisdomdesign/、iOS/；未改任何被审文件；未 git commit。

---

## 0. 评审结论（Verdict）

**verdict = needs_revision（需整改）**

10 件组件的**公开签名、参数名、默认值、受控值名、枚举 case 与冻结文档/契约逐项一致**（0 处签名漂移），静态反模式面（m3 import==1、main 无 @Preview、无裸值、generated 零手改、apiDump 生成、A-13 media 不回归、detent 命名/几何、图标注入）全部通过；全量 121 单测 0 失败、`wisdomGate` exit 0。

但在**行为实现**层发现 **5 条 finding（2 high / 3 medium）**，其中 R-01（WDAlert 把回调 `toString()` 当可见文案）与 R-02（WDEmptyState 用 `clickable(enabled=false)` 表达 loading）直接命中 AGENTS §10 反模式 #7 与 L-B 零文案/U6 状态优先级，属于**阻断性缺陷**，须整改后才能封板。故本次评审不通过，verdict 为 needs_revision。

---

## 1. 结构化 Findings（共 5 条）

### R-01 · severity=high · L-B 零文案 + 可见文案缺陷

- **problem**：`WDAlert` 在 `onDismiss != null` 分支把回调对象 `onDismissRequest.toString()` 直接作为 `BasicText` 的可见文案渲染。运行期会向用户显示类似 `() -> kotlin.Unit` / `Function0` 的垃圾字符串；这是库内自行生成的文案，违反 AGENTS §10 #16（L-B：库内零文案，文案全部调用方传入）与 §6 #18。冻结签名中并无 dismiss 文案参数，实现不应从回调对象派生可见文本。
- **requiredFix**：删除 `BasicText(onDismissRequest.toString(), ...)`；dismiss 入口改为不依赖回调 `toString()` 的无文案/图标形态，或由调用方经值类型/重载提供 label 与 accessibility label（须与契约所有者协调，不得在库内写死默认文案，也不得 silent 改冻结签名）。
- **file**：`android/wisdom-ui/src/main/kotlin/io/github/wlunc/wisdom/components/primitives/WDAlert/WDAlert.kt`
- **line**：99

### R-02 · severity=high · U6 状态优先级 / AGENTS §10 #7 反模式

- **problem**：`WDEmptyState` 的主操作使用 `clickable(enabled = !action.loading)` 表达 loading。AGENTS §10 #7 明令禁止"用 `clickable(enabled = false)` 表达 loading"，U6（§6 #20 派生②）要求 loading 忽略 action 但**留在无障碍树**。经核对，源码中 `visual = WDEmptyStateVisualState()` 取全默认构造（`interactionEnabled` 恒为 true），故 `action.loading = true` 时该分支**确实可达**，`enabled=false` 会触发 Compose 的 `disabled()` 语义并令该操作退出可交互无障碍树——是实际生效的反模式，非死代码。评审任务明确要求"特别检查 loading 不用 clickable(enabled=false)"。
- **requiredFix**：移除 `enabled = !action.loading`；保持 `clickable` 可用，改为 `onClick = { if (!action.loading) action.onClick() }`（或等价的"吞输入但保留语义节点"写法），确保 loading 态节点仍在无障碍树且不被标注 disabled。
- **file**：`android/wisdom-ui/src/main/kotlin/io/github/wlunc/wisdom/components/primitives/WDEmptyState/WDEmptyState.kt`
- **line**：100（`enabled = !action.loading`）

### R-03 · severity=medium · 契约"带图标"变体未实现

- **problem**：冻结文档 M4 §2.5 与契约 `WDActionSheet.yaml` 明确 `WDActionSheetItem` 值类型含 `icon: WDIconName?`（设计 27 §4 "带图标"变体，20pt）。实现仅在值类型声明该字段（`WDActionSheetItem.kt:13`），`WDActionSheet.kt` 全文未读取 `item.icon`，图标变体是空实现，交付面与契约不一致。
- **requiredFix**：在 item 行内按 `LocalWDIcons[item.icon]` 注入并渲染 20pt 图标（仿 `WDIcon` 的缺图保留占位尺寸、`autoMirror` 语义），或若本批确定延后，须由契约/设计所有者书面登记为延后项，不得静默缺失。
- **file**：`android/wisdom-ui/src/main/kotlin/io/github/wlunc/wisdom/components/primitives/WDActionSheet/WDActionSheet.kt`（缺失调用点）；值类型声明 `.../WDActionSheetItem.kt:13`
- **line**：82（item 行渲染处）/ 13（字段声明）

### R-04 · severity=medium · WDActionSheet 取消入口无文案/无障碍名

- **problem**：`onCancel != null` 分支渲染一个 `Role.Button` 可点击盒，但内部文本为 `BasicText("")`，既无可见文案也无 `contentDescription`。读屏只会念"按钮"而无名称，用户无法辨识该控件用途；同时是库内空文案占位。冻结签名无 cancel label 参数，属签名冻结与可访问性落地缺口。
- **requiredFix**：为取消入口提供调用方传入的名称/语义标签（经值类型或重载，勿库内写死），移除空 `BasicText("")` 占位；确保 `Role.Button` 有无障碍名。
- **file**：`android/wisdom-ui/src/main/kotlin/io/github/wlunc/wisdom/components/primitives/WDActionSheet/WDActionSheet.kt`
- **line**：94

### R-05 · severity=medium · WDBanner 关闭按钮为空操作（dead control）

- **problem**：`WDBanner` 在 `dismissAccessibilityLabel != null` 时渲染带 "×" 图标的关闭按钮，但 `BannerRow` 收到的 `onDismiss` 是硬编码空 lambda `onDismiss = {}`（`WDBanner.kt:57`）。用户点击关闭按钮无任何效果——可见控件无行为。冻结签名未含 dismiss 回调，属签名冻结与行为落地缺口。
- **requiredFix**：将关闭操作接到调用方回调（与契约所有者协调补充回调参数/重载），或在无回调可用时不渲染该关闭入口；不得保留可见但无行为的控件。
- **file**：`android/wisdom-ui/src/main/kotlin/io/github/wlunc/wisdom/components/primitives/WDBanner/WDBanner.kt`
- **line**：57（`onDismiss = {}`）

---

## 2. 10 件签名 / 契约逐项核对（Acceptance 1）

> 依据：`wisdomdesign/contracts/<Component>.yaml`（真源）+ `android/docs/M3|M4-SIGNATURE-FREEZE.md`（冻结）+ 各 `*Contract.kt`/主源码（实现）+ `wisdom-ui/api/wisdom-ui.api`（编译产物）。归一化规则：Kotlin UpperCamel ↔ 契约 lowerCamel（DIR-1）。

| # | 组件 | 受控值（C-15） | 参数名/默认值 | 枚举 case | slots | 结论 |
| --- | --- | --- | --- | --- | --- | --- |
| 1 | WDListSection | `selection: Set<Item.ID>`（#19） | items/selection/onSelectionChange 必填；header=null、headerAction=null、footer=null、modifier=Modifier 一致 | 无（契约 enums={}） | header/items/footer | ✅ 一致；Kotlin 载体 `WDListSectionItemID<Item>` 承接契约 `Item.ID`（冻结文档 §1 登记的载体差异，已随实现登记，非漂移） |
| 2 | WDProgressBar | `value`（#15） | value Float?；segments/completed=null；label/valueText=null 一致 | 无 | label/valueText | ✅ 一致 |
| 3 | WDProgressRing | `value`（#16） | value Float?；size=Standard；label/valueText=null 一致 | `WDProgressRingSize{Standard,Compact}` 全量，默认 Standard | label/valueText | ✅ 一致 |
| 4 | WDAlert | `presented`（#25） | presented/onDismissRequest/title 必填；message/actions/onDismiss/content/modifier 默认一致 | `WDAlertActionRole{Default,Cancel,Destructive}` 顺序 default/cancel/destructive 一致 | title/message/actions | ✅ 签名一致（行为见 R-01） |
| 5 | WDBottomSheet | `presented`（#26） | 12 参含 detents=All、initialDetent=Half、interactiveDismissDisabled=false、closeButtonAccessibilityLabel 必填 一致 | `WDBottomSheetDetent{Half,Large}` + `WDBottomSheetDetents{All,Fixed}` 全量一致 | title/content/footer | ✅ 一致 |
| 6 | WDActionSheet | `presented`（#27） | presented/onDismissRequest/items/onSelect 必填；title/message/onCancel 默认一致 | `WDActionSheetItemRole{Default,Destructive,Cancel}` 顺序一致（与 Alert 不同，已逐件登记） | title/message/items | ✅ 签名一致（值类型 icon 与取消入口见 R-03/R-04） |
| 7 | WDToast | `presented`（#28） | durationMillis=3000（真源 durationMilliseconds 副本名已登记）；variant=Neutral；action/onDismiss=null 一致 | `WDToastVariant{Neutral,Success,Warning,Danger}` 全量默认 Neutral，与 AGENTS #22 一致 | message/actions | ✅ 一致 |
| 8 | WDBanner | `visible`（#29 例外不改名） | variant=Info；action=null；dismissAccessibilityLabel=null 一致 | `WDBannerVariant{Info,Warning,Danger}` 全量默认 Info，与 AGENTS #22 一致 | message/actions | ✅ 签名一致（行为见 R-05） |
| 9 | WDEmptyState | 无（#30） | title 必填；icon/message/action=null 一致 | 无 | icon/title/message/actions | ✅ 签名一致（U6 见 R-02） |
| 10 | WDSkeleton | 无（#31） | variant=Text、lineCount=3（真源键，非 SPEC 副本 lines）、accessibilityLabel=null 一致 | `WDSkeletonVariant{Text,List,Card}` 全量一致 | 无 | ✅ 一致 |

**逐件核对结论**：10/10 组件 `params[].name` 与 C-15 canonical 逐行 0 不一致；受控值 `selection×1 / value×2 / presented×4 / visible×1`；七组枚举（含三枚举 WDToastVariant / WDBannerVariant / WDBottomSheetDetent(s)）的 case 集合与顺序按契约归一化后全部匹配；默认值逐行吻合；slots 集合与契约一致。签名层 **0 处偏差**。

---

## 3. AGENTS §10 反模式与关键冻结值核对（Acceptance 2）

| 检查项 | 结果 | 证据 |
| --- | --- | --- |
| U6 状态全序 `disabled>loading>pressed>focused>hover>default` | ⚠️ 部分不通过 | 各 Contract 的 `resolve*State`/`VisualState` 全序正确（UT 覆盖）；但 R-02 中 `clickable(enabled=!loading)` 命中 §10 #7；源码全量扫描 `clickable(enabled *= *false)` 字面 0 处（R-02 是否定式变量，静态正则扫不到，靠人工核对发现） |
| loading 不用 clickable(enabled=false) | ❌ 不通过 | R-02（WDEmptyState.kt:100） |
| U5 行盒（禁 Mode.Fixed / lineHeightMultiple / @ScaledMetric / 固定高度包文字 / 正文 maxLines=1） | ✅ 通过（本批无命中） | 新组件 main 源码 `Mode.Fixed`/`lineHeightMultiple`/`@ScaledMetric` 0 命中；`maxLines` 均为 2/3（Toast=2、Banner=2、EmptyState title=3/message=2），未触及 §10 #10 的正文 `maxLines=1` 红线（登记项：这些值在 fontScale 2.0 下的观感仍属 V1 真机未验证） |
| A-13 media 不回归 | ✅ 不通过=无回归 | `git diff` 显示 `WDCardMedia.kt` 零改动；`WDCard.kt` 仅把两处裸 `0.dp` 收进 `WDCardMediaGeometry.ZERO`（G2 收窄），media 语义/几何未变 |
| BottomSheet detent 几何/命名（无 WDSheet*） | ✅ 通过 | `WDBottomSheetDetent.Half=0.5f/Large=0.92f`；`maxWidth/cornerRadius/handleWidth/handleHeight/handleTopOffset` 全部取自 `WDSize.sheet*` 令牌；`WDSheet` 在组件源码与 api 中 0 命中；`WDBottomSheetState+saver()+rememberWDBottomSheetState` 齐备 |
| 图标注入（LocalWDIcons，缺图保留占位，禁 scale(-1f)） | ⚠️ 部分不通过 | WDBanner/WDEmptyState/WDToast 走 `LocalWDIcons` 注入、缺图 Box 占位、无 `scale(-1f)`（✅）；但 WDActionSheet 的 `item.icon` 未渲染（R-03） |
| L-B 零文案/零资源 | ❌ 不通过 | R-01（回调 toString 当文案）；R-04（空文案占位）。其余：main 源码无 `stringResource`、无 res/、`WDSemantics.join` 无默认分隔符、无库内文案字面量（G13 扫描命中 4 处均为中文注释里的文档级标点，非运行期字符串，见 §5 门禁） |
| m3 import == 1 | ✅ 通过 | `grep -rl "androidx.compose.material3" src/main` → 1，唯一文件 `foundation/theme/WDMaterialScheme.kt`；wisdomGate G1-③ 双口径均=1 |
| generated 零手改 | ✅ 通过 | `git status --porcelain -- .../foundation/generated` 为空；G7 banner 自证 `v1.1.0 · sha256:953044a85a8e` PASS |
| api 由 apiDump 生成 | ✅ 通过 | `wisdom-ui.api` 1147 行（较基线 +950/-14）；10 件符号命中（ListSection 11 / ProgressBar 4 / ProgressRing 9 / Alert 15 / BottomSheet 49 / ActionSheet 20 / Toast 12 / Banner 11 / EmptyState 5 / Skeleton 10）；`WDSheet` 0；`toTextStyle` 归 `WDTextMetricsKt`（WDThemeKt 残留 0）；t7 回执记载 re-dump 字节 `cmp` exit 0 |
| main 无 @Preview / 裸值 | ✅ 通过 | `@Preview` main 0；G2 `Color(0x)/#RRGGBB/裸 dp·sp·em` 0；新组件正则扫描裸 `N.dp/sp/em` 0 |

---

## 4. 单测覆盖 / 门禁输出 / apiDump 基线核对（Acceptance 3 支撑）

- **单测**：`wisdom-ui/build/test-results/**/*.xml` 汇总 = **121 tests / 0 failures / 0 errors / 0 skipped**（24 个 XML），与 t7 回执一致。10 件各有专属测试类：M3 8 项（签名载体、末行无分隔、U6 委托、值类型等）、M4 至少 3–6 项/件（枚举全量、受控值/时长、配额、状态全序、静态约束）。覆盖以 JVM 纯函数 + 源码断言为主；Compose 语义树、真机观感类断言不在本批 JVM 覆盖内（属 V1/V16 未验证项，t7 已如实标注）。
- **门禁**：本评审独立重跑 `wisdomGate --offline` → **BUILD SUCCESSFUL，74 actionable tasks，exit 0**；G1-③/G2/G6/G7/G8/G9 逐条 PASS（G6 `inferredUnstableClasses=0 / knownUnstableArguments=3`；G8 `release Preview=0 / debug Preview=1`）。
- **apiDump 基线**：由 `apiDump` 生成，10 件符号与冻结签名一致；未手改、未改 `generated/**`；t7 记载 `apiCheck` exit 0、re-dump 字节一致。
- **t7 未验证项标注核对**：t7 对 `git` 末段 exit 69（Xcode license 未同意）导致无法重抓最终 status/diff、Kotlin daemon `~/Library` 权限失败走 fallback、G13 4 warning 但 exit 0 均**如实标注**，未把"未验证"写成"已通过"；本次评审在 git 可用时段独立复核了 status/diff（§3 表）；这部分标注**合格**。

---

## 5. 观察项（非阻断，不计入 findings）

1. **G13 警告来源**：本次 `wisdomGate` 的 4 条 G13 WARN 均来自新增源码中的**中文文档注释**（`WDToast.kt:175`、`WDSkeletonContract.kt:10/49`、`WDBottomSheetGeometry.kt:16`），非运行期字符串；脚本 M3 起仍按 warning（exit 0）输出，与 SPEC §1.5.3 "M3 起转 error" 的口径存在实现差距，属 `tools/` 责任田（不在本评审写权范围）。建议后续把注释行排除出扫描或按契约升级为 error。
2. **U6 静态检查盲区**：现有 `wisdomCheck*/` 正则只能抓 `clickable(enabled = false)` 字面量，抓不到 `enabled = !someLoading` 这类变量形态（R-02 即因此逃逸机器门禁）。建议补一条针对 `enabled = *!*loading` 模式的反例单测。

---

## 6. 评审方法（可复现证据命令）

```bash
# 契约/冻结/实现/API 四面核对
git -C ../wisdomdesign diff -- contracts/WD*.yaml   # 契约仅读
grep -rl "androidx.compose.material3" wisdom-ui/src/main/kotlin | wc -l   # ==1
grep -rn "WDSheet" wisdom-ui/src/main/kotlin/.../WD{BottomSheet,...} | wc -l   # 0
grep -rn "Color(0x\|0xFF......\|#[0-9A-Fa-f]{6}" <10 件 main> | wc -l   # 0
grep -rnE "[0-9]+\.(dp|sp|em)" <10 件 main>   # 0
wc -l wisdom-ui/api/wisdom-ui.api   # 1147
git status --porcelain -- wisdom-ui/src/main/kotlin/.../foundation/generated   # 空
python3 agg_tests.py   # 121/0/0/0
gradle -g .gradle-t6-home wisdomGate --offline   # BUILD SUCCESSFUL, exit 0
```

---

## 7. 结论摘要

- **签名/契约一致性**：10/10 通过，0 偏差（Acceptance 1 ✅）。
- **反模式与关键冻结值**：m3/generated/api/detent/A-13/图标注入/U5 基本通过；**L-B 与 U6 不通过**（R-01/R-02/R-04/R-05），图标变体缺失（R-03）。
- **findings**：5 条（2 high / 3 medium），每条含 id/severity/problem/requiredFix/file/line。
- **verdict**：**needs_revision** —— R-01、R-02 为阻断项，须修复并复审；其余 3 条 medium 须在同一整改轮次闭环或由契约/设计所有者书面登记延后。

---

# Round 2 · 复审（t9 修复闭环）

> 复审对象：t9 repair-round-2。复审时间：2026-11-22（Asia/Shanghai）。上节 verdict 与 findings 作为历史记录**保留不改**；本节为追加的复审结论。

## R2-0 复审结论（verdict = pass）

t9 对 5 条 finding 逐条闭合，未改任何公开签名，api 文件字节未变（1147 行）。独立复核确认：

| Finding | 闭合状态 | 证据 |
| --- | --- | --- |
| R-01（WDAlert 回调 toString 当文案） | ✅ 已闭合 | `WDAlert.kt` 已删除整个 `onDismiss != null` 可见 dismiss 按钮块；全文 `toString()` 命中 0，`onDismiss/onDismissRequest` 仅保留在签名与遮罩 clickable 回调中（:35/:39/:49）。 |
| R-02（WDEmptyState loading 用 enabled=false） | ✅ 已闭合 | `WDEmptyState.kt:100` 现为 `onClick = { if (!action.loading) action.onClick() }`；全文 `enabled =` 命中 0，clickable 节点保留、不再被标 disabled，loading 吞输入但留无障碍树。 |
| R-03（WDActionSheet icon 未渲染） | ✅ 已闭合 | `WDActionSheet.kt:89-107` item 行新增 `Row` 内 `LocalWDIcons.current[item.icon]` → `Image` 渲染；缺图走 `Box(defaultMinSize(iconMd=20dp))` 占位 + `clearAndSetSemantics{}`；`iconMd=20dp` 与冻结"20pt"一致；无 `scale(-1f)`。 |
| R-04（WDActionSheet 取消入口空文案） | ✅ 已闭合 | 删除 `BasicText("")` 与 `onCancel` 可见按钮块；`onCancel` 仅保留在冻结签名（:45），无来源文案控件已移除。 |
| R-05（WDBanner 关闭按钮空操作） | ✅ 已闭合 | 删除 `onDismiss={}`、关闭图标渲染与 `dismissAccessibilityLabel` 可见控件；`BannerRow` 不再接收 onDismiss 参数；`dismissAccessibilityLabel` 仅保留在冻结签名（:46）。 |

## R2-1 回归核对

- **签名稳定性**：4 件修复文件主签名与冻结文档逐字一致、与 Round 1 完全相同（presented/presented/presented/visible 受控值、默认值全保留；未增/未删参数）。
- **api 字节未变**：`wisdom-ui.api` 仍 1147 行；独立 `:wisdom-ui:apiCheck` exit 0；10 件符号命中、WDSheet=0、toTextStyle 归 WDTextMetricsKt 均保持。
- **枚举 case**：7 组枚举（WDToastVariant / WDBannerVariant / WDBottomSheetDetent(s) / WDProgressRingSize / WDSkeletonVariant / WDAlertAction.Role / WDActionSheetItem.Role）case 集合与顺序全部保持，0 变化。
- **静态反模式**：4 件修复文件 `toString()/clickable(enabled=false)/BasicText("")/scale(-1f)/Color(0x)/hex/m3/@Preview/裸 dp·sp·em` 扫描均 0。m3 import 全局仍 == 1；generated 零手改维持。
- **测试与门禁**：test XML 于 17:52 重跑，汇总 **121 tests / 0 failures / 0 errors / 0 skipped**；独立重跑 `wisdomGate --offline` → **BUILD SUCCESSFUL，74 actionable，exit 0**（G1③=1、G2/G6/G7/G8/G9 PASS；G13 4 warning 仍为注释级、exit 0）。

## R2-2 非阻断观察（不计入 findings）

1. `WDActionSheet.kt:25` 的 `import WDIconName` 在 R-03 修复后成为未使用导入（图标走 `item.icon` 的类型推断）。Kotlin 允许未使用导入、编译与门禁均绿，不影响任何验收项；建议后续 tidy 清理。
2. Round 1 记录的 G13 4 条 warning（注释级文档标点）仍存在且 exit 0，属 tools/ 责任田，非本批阻断项。

## R2-3 Round 2 findings

**0 条**。依据：5 条原始 finding 全部经源码逐行核对闭合；签名/api/枚举/静态反模式/测试/门禁六面回归核对无新增缺陷；2 条观察项均为非阻断 code-quality/工具口径事项，不满足 finding 门槛。

**Round 2 verdict = pass** —— M3 封板 + M4 全部交付物通过独立复审，可进入封板/结批流程。
