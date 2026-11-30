# Landscape 跨端验收登记（Android）

> 登记者：t7 / verifier-hy4b（跨端验收工程师）；时点 2026-12-01；OpenSpec change `add-landscape-layout-support`。
> 口径：只把**真实跑通**的项写“已验证”；未跑项一律标【未验证】。本文不替换 `docs/SPEC.md` 的冻结表，不改 tasks.md 勾选，不 archive。
> 说明：`ai/skill-provider/capabilities.json` 属于 provider contentHash 跟踪范围（option B，`tools/ai-skill/lib/manifest.js` 的 REPOSITORIES.android.scopes）；
> 改动会牵连已绿的 `node tools/ai-skill/cli.js check`。按“本轮不修 provider re-baseline”的口径，
> capabilities 侧登记落在本文件，verification 侧登记落在 `ai/skill-provider/verification.json#landscapeAcceptance`（该文件被 hash 排除）。

## 1. metrics 契约（OpenSpec 2.7 / 4.1）——已验证（契约/单测层）

| 项 | Android 实现 | 证据 |
| --- | --- | --- |
| 唯一断点真源 | `WDLayoutMetrics` + `LocalLayoutMetrics` + `WDProvideLayoutMetrics`；适配层订阅 `LocalConfiguration`、容器实测宽高与 `WindowInfoTracker`（androidx.window 1.5.0 **只订阅/铰链，不参与断点**） | `wisdomGate` exit 0；旋转/分屏/折叠三组 metrics 不陈旧测试（ProviderTest 6 条）通过 |
| 断点值 | compact < 428 / regular 428–743 / expanded ≥ 744（生成 object `WDBreakpoint`：427/428/744） | token build --check exit 0；generated 常量与 `wisdom.tokens.json` 逐键漂移单测绿 |
| 内容最大宽 | compact 640 / expanded 720（`WDContentMaxWidth`） | 同上；手写镜像已删（t11） |
| pane 宽 | min 320 / default 320 / max 360（`WDPaneListWidth`） | 同上 |
| 默认态 | 未注入 `WDProvideLayoutMetrics` 时 `isMeasured=false`，8 组件保持旧 1.1 布局/像素 | 见 §8 |

**组件只读**：8 组件全部只读 `LocalLayoutMetrics`（`isMeasured` gating），公开签名零新增，组件层无新 `CompositionLocal`、无 `WindowSizeClass` 代码引用（源码扫描护栏绿）。已验证（源码 + apiDump 零删除）。

## 2. 容器边界（OpenSpec 2.7 / 4.1）——已验证

- 独立类型 `WDListDetailContainer`：唯一宽度真源；≥840 两栏（list pane 320–360、detail ≥480）；受控选中 + 回调；空详情插槽；`variant=single` 显式退化；不接管导航/状态恢复。
- **m3-adaptive 未引入**：以 Compose Foundation 原语实现 `ListDetailPaneScaffold` 的同等语义（不 import、不透出 scaffold API），符合 design D6「只作为内部实现参考」；如需字面依赖需另开 G1/依赖策略变更。
- **androidx.window**：与 `AGENTS.md` §10 #17 通用禁依赖清单冲突，但本 change design D10 明确授权，按变更口径执行（仅订阅 / DisplayFeature 铰链）。
- **safeArea***：P2 恒 0 —— 系统栏 insets 受 G10（仅 6 个栏/弹层组件可碰 insets）约束；WDTabBar 底部安全区改为 `max(system insets, metrics.safeAreaBottom)` padding，只承担一次，review 关注。
- **符号回归**：`api/wisdom-ui.api` main..landscape diff = 98 行新增 / **0 删除**（仅 3 个生成 object）；38 canonical 组件公开签名零变更。
- **C-15 命名表**：新增类型为容器 / 生成令牌 / 适配层类型，不进 38 组件受控值表；C-15 无未登记差异。

## 3. F 键与快照口径（OpenSpec 4.1）——已验证（登记层）

- F 键（各端自由、只登记不共享）：`nav.bar.height.landscape`、`tabBar.height.landscape`、`sheet.maxWidth=480`、`alert.maxWidth=270`、`insets.strategy.*`。alert 270 为 F 键（生成常量外的平台常量）；`LIST_DETAIL_MIN_TOTAL_WIDTH=840` / `DETAIL_PANE_MIN_WIDTH=480` 是布局规则（09-layout §5.5.2），非令牌。
- 设计矩阵“字体 200%”按 F8 落为**默认档 + AX3**（不写“fontScale 2.0 已验证”）。
- 快照口径：证据为 Robolectric `GraphicsMode.NATIVE` JVM 渲染截图（844×390 / 1024×768，1x），**非真机像素门禁**；可复现但不作碰像素验收。真机 / 深色 / AX 全矩阵 / RTL / 多窗口未跑（见 §6/§9）。
- 横屏一级页按 Page Spec `maxContentWidth=640` 居中；组件 metrics expanded=720 在该页**不生效**。两端并排按各自 Page Spec 口径看。

## 4. Page Spec 1.2 承接（OpenSpec 4.1）——已验证（校验/预览层）

- 根级 `layout` 全可选；1.1 模板字节未变、validate-spec valid=true；1.2 模板 validate-spec 全过；正反例矩阵 15/15 通过。
- `render-spec`：1.1 仅 390px 竖屏；1.2 横屏一级页 landscape 844×390、iPad 分栏 split 1024×768、compact 退化 degraded 844×390。

## 5. 两端 golden page 并排核对（OpenSpec 3.3）——已验证（并排核对层）

| 页 | Android 截图（1x） | iOS 基线（2x） | 并排结论 |
| --- | --- | --- | --- |
| 横屏一级页 844×390 | `docs/evidence/landscape/golden-landscape-primary.png` | `Baselines/golden-landscape-primary-light.png` | 单列、内联导航 44、640 居中、底部等宽 4 项 Tab，两端语义一致 |
| iPad 分栏 1024×768（选中） | `golden-split-selected.png` | `golden-ipad-split-selected-light.png` | list pane 320（选中高亮）+ detail（擦窗/状态/负责人/备注卡），两端语义一致 |
| iPad 分栏 1024×768（空详情） | `golden-split-empty.png` | `golden-ipad-split-empty-light.png` | list pane 320 + 居中空状态，两端语义一致 |

交互（`WDGoldenPageTest`，Compose `performClick` 真实命中）：未选中=空详情；点行=详情；点返回（宿主清空选中）=回空详情；容器不接管导航。随 `wisdomGate` 的 `testDebugUnitTest` 通过。
视觉差异（栏高/圆角/标题对齐）为 F 键与 JVM 渲染近似，非布局语义差异。

## 6. 组合矩阵抽检（OpenSpec 3.4）

| 组合 | 状态 | 证据 |
| --- | --- | --- |
| 横屏 × compact × 默认字号 | 已验证 | 两端横屏一级页 golden + 内联导航 44 / 底部等宽 / list ≤640 断言 |
| 横屏/分屏 × regular/expanded × 默认字号 | 已验证 | 两端 iPad 分栏 golden + pane ≤320 / detail ≥480 断言 |
| 横屏 × 分屏 × AX3（= 矩阵“200%”按 F8 落档） | 已验证（JVM 快照层） | `landscape-form-ipad-720-ax3`；`wisdomGate` 全绿 |
| 横屏 × 分屏 × RTL | 【未验证】 | golden 仅 LTR；RTL fixture 未执行 |
| 深色 × 横版新增页 | 【未验证】 | 横版新增截图仅 light |
| 真机 / 模拟器像素走查、fontScale 2.0 观感 | 【未验证】 | 仅 Robolectric NATIVE JVM 渲染 |

## 7. 全量门禁（OpenSpec 4.2）

| 命令 | 结果 |
| --- | --- |
| `node tools/token-build/build.js --check`（设计仓） | 已验证 exit 0（7 个两端生成文件全 ✓） |
| `node tools/pwa/build.js --check`（设计仓） | 已验证 exit 0 |
| validate-spec 正反例（15 个 fixture） | 已验证 15/15 |
| `node tools/ai-skill/cli.js test` / `check` | 已验证 exit 0；t8 的 releaseKind 已知红已转绿 |
| `./gradlew :wisdom-ui:wisdomGate` | 已验证 exit 0（G1–G13 + apiCheck + assembleRelease/Debug + testDebugUnitTest；59 测试类 322 tests / 0 failures） |
| `./gradlew :wisdom-ui:apiDump && git diff --exit-code -- wisdom-ui/api/wisdom-ui.api` | 已验证零 diff（基线已在 c987e86 同批提交） |
| `./gradlew test`（全 variant） | 已验证 exit 0（t12 修复）：Robolectric / Compose UI 测试与 golden fixtures 移入 debug-only 的 `src/testDebug`（`ui-test-manifest` 只在 debug 变体提供 ComponentActivity），`src/test` 只留纯 JVM 测试；debug 变体 59 测试类全跑，release 变体编译并通过 48 个纯 JVM 测试类 |
| `node ai/skill-provider/tools/validate-provider.js` | 已验证 exit 0（schema/哈希/18 cards；注意：该命令会重写 api cards 与 provider 元数据，复核后已 `git checkout -- ai/skill-provider/` 还原） |

## 8. 1.1 回归检查（OpenSpec 4.3）——已验证

- 1.1 模板字节未变、validate-spec valid=true；1.1 仅渲染 390px 竖屏。
- 未注入 `WDProvideLayoutMetrics` 时 8 组件 `isMeasured=false`，保持旧布局/像素；新增组件按 metrics 生效，不改既有默认参数。
- 38 组件签名/符号：apiDump diff 仅 +23（t6）/ +3 object（t11），0 删除；main..landscape 98 行新增 / 0 删除，逐项无既有组件签名变化。

## 9. 【未验证】总清单（不得写成已通过）

1. 真机 / 模拟器像素走查、深色、AX 全矩阵、RTL、多窗口 / 折叠铰链矩阵。
2. ~~`./gradlew test` 全 variant 的 release unit test 变体~~（t12 已修复：release unit test 编译并只跑纯 JVM 测试；Robolectric/Compose UI 测试为 debug 变体专属）。
3. `safeAreaHorizontal/safeAreaBottom` 真机取值（P2 恒 0）；系统栏 insets 运行期消费。
4. 独立设计复核、host load、native golden template compile（既有 provider 未验证项）。
