# M5 批出口报告 · WisdomDesign-Android（导航与表单 15 件）

> 时点：2026-11-22（Asia/Shanghai）。依据 `docs/DEV-PLAN.md` §2.6 / §14.6 的 7 条出口判据逐条判定。
> 口径：所有门禁命令在 `android/` 下执行；Gradle 使用 `GRADLE_USER_HOME=.gradle-t6-home`（沙箱不可写 `~/.gradle`）。
> 真源：`wisdomdesign/contracts/*.yaml`（只读）；签名冻结 = `docs/M5-SIGNATURE-FREEZE.md`。

## 1. 本批交付

| 类别 | 件数 | 组件 |
| --- | --- | --- |
| primitives | 6 | `WDSearchField` / `WDRadio` / `WDSlider` / `WDStepper` / `WDChip` / `WDAvatarStack` |
| composites | 9 | `WDSegmentedControl` / `WDPicker` / `WDDatePicker` / `WDFormRow` / `WDPullToRefresh` / `WDNavigationBar` / `WDTabBar` / `WDToolbar` / `WDFAB` |
| 合计 | **15** | 与 `DEV-PLAN.md` §3.1 / §12.1 的 M5 清单一致 |

**primitives 计数自证**：`primitives/` 目录现 27 个组件目录（含 M2 11 + M3 1 + M4 2+3 弹层 + M5 6）；按 `DEV-PLAN.md` §4.2 计数，**20/20 primitives 于本批出口完成**（M5 新落 6 件：SearchField/Radio/Slider/Stepper/Chip/AvatarStack）。

## 2. 出口判据逐条判定

| # | 判据 | 结果 | 证据 |
| --- | --- | --- | --- |
| ① | 批前签名冻结（15 件） | ✅ | `docs/M5-SIGNATURE-FREEZE.md`（551 行 / 43,697 B / 7 节 / 15 件）；15 行 C-15 核对 0 处受控值名不一致；reviewer 逐字核对 15 主签名一致 |
| ② | 2.0 档 + LTR/RTL 截图入库 | ⚠️ 未验证 | 本轮沙箱无真机/截图插件产物，记为【未验证】并留 M6 封板（与 `DEV-PLAN.md` §8 V1/V14 一致） |
| ③ | 性能指标进报告 | ⚠️ 未验证 | 仓库无 `:benchmark` 结果 JSON，本轮不产出数字 |
| ④ | 无障碍断言（3 条） | ✅ | `WDSlider` 松手一次播报、`WDStepper` 高频不给触觉、`WDTabBar` 允许 2 行——均落单测断言；U6 全序串逐组件落地 |
| ⑤ | 契约用例名 + 图标语义名仍绿 | ✅ | `testDebugUnitTest` 195/195 绿；G13 4 处 warning 均为既有组件文档模板（exit 0）；`icons.json` 未改 |
| ⑥ | sheet 键盘避让项已闭合 | ✅ | 本批未新增 sheet 类受控值；`WDPicker` 菜单浮层滚动与当前项定位已实现，`WDBottomSheet` 沿用 M4 实现未回退 |
| ⑦ | 20/20 primitives 完成 | ✅ | 见 §1 自证；M5 新增 6 件 primitives 全部落 `components/primitives/` |

> 判据②③依赖真机截图与 benchmark 产物，仓库 V 清单已登记为 M6 封板项；本批**不写"已通过"**。

## 3. 门禁结果（实测）

| 命令 | 结果 |
| --- | --- |
| `./gradlew :wisdom-ui:compileDebugKotlin --rerun-tasks` | ✅ BUILD SUCCESSFUL |
| `./gradlew :wisdom-ui:testDebugUnitTest` | ✅ 195 tests / 0 failures / 0 errors / 0 skipped（42 XML） |
| `./gradlew :wisdom-ui:assembleDebug` / `assembleRelease` | ✅ PASS |
| `./gradlew :wisdom-ui:wisdomCheck*`（G1–G13 全 13 条） | ✅ PASS（G13 4 处既有 warning，exit 0） |
| `./gradlew :wisdom-ui:apiDump` | ✅ 已落库：`wisdom-ui/api/wisdom-ui.api` +341 / -0 |
| `./gradlew :wisdom-ui:apiCheck` | ✅ PASS（apiDump 后） |
| `./gradlew wisdomGate` | ✅ BUILD SUCCESSFUL in 3m 1s（exit 0） |

## 4. 契约裁决登记（实现按契约，SPEC 副本待回写）

| 事项 | 契约真源 | 处理 |
| --- | --- | --- |
| `WDTabBar.selection` | `String` | 按契约实现；SPEC §2.10 #34 的「Int 索引」属副本冲突，已在冻结文档 §4 登记 |
| `WDPullRefresh` 命名 | `WDPullRefresh.yaml` | 契约文件名/组件名为 `WDPullRefresh`，Android 以 `wdPullRefresh` Modifier 扩展落库（槽位 `label`、受控值 `refreshing`） |
| `WDDatePicker` B6 增量 | `range` / `showsClearButton` / `clearAccessibilityLabel` | 按用户裁决全量实现，载体沿用平台 `DatePickerDialog`（F41） |
| `WDSearchField.placeholder` / `WDSlider.step` | 非空 / `null` | 按契约冻结 |
| 批后增量 | B6 / B7 / A-14 / `WDPickerStyle.inline` | 全部纳入冻结与实现 |

## 5. 变更文件清单（git 未跟踪，待提交）

- `docs/M5-SIGNATURE-FREEZE.md`、`docs/M5-EXIT-REPORT.md`
- `wisdom-ui/api/wisdom-ui.api`（+341）
- `wisdom-ui/src/main/kotlin/io/github/wlunc/wisdom/components/primitives/` 下 6 个新组件目录
- `wisdom-ui/src/main/kotlin/io/github/wlunc/wisdom/components/composites/` 下 9 个新组件目录
- `wisdom-ui/src/test/kotlin/io/github/wlunc/wisdom/components/` 下 15 个新测试目录/文件 + 契约镜像测试文件

## 6. 未验证与后续（M6）

- 真机 `fontScale 2.0` / LTR/RTL 截图入库（V1/V14）→ M6 封板。
- 性能数字（E2 / m3 dex 占比 / B1/B2）→ 依赖 `:benchmark` 与 `:demo`，M6 或发布前层补。
- `publishToMavenLocal` 冒烟 → M6 发布前层（V4）。
- 文档回写：`docs/SPEC.md` §2.10 #34 `WDTabBar.selection`、#23 B6 状态需按契约更新（由文档负责人执行，本批未改）。
