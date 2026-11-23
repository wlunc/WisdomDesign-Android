# Android :demo 组件画廊 验收报告（DEMO-REPORT）

- 任务：t7 [qa] Demo 编译验证 + 消费者视角审查 + DEMO-REPORT.md
- 执行人：demo-qa-b（attempt 6e3ef658-c8b1-49c1-9853-cac86d7b2803）
- 日期：2026-11-22
- 规格依据：`android/docs/DEMO-SPEC.md`（384 行，t1 冻结）＋ iOS `Examples/WisdomUIDemo`（只读参考）
- 范围声明：本次只写 `android/docs/DEMO-REPORT.md`，未改其他文件；未提交 git、未打 tag；真机/模拟器实跑一律【未验证】。

---

## 1. 编译验证（Gradle 门禁）

执行环境：`GRADLE_USER_HOME=android/.gradle-t6-home`（工作区内缓存，避免沙箱禁写 `~/.gradle`）。

| # | 命令 | 结果 | 证据 |
|---|------|------|------|
| 1 | `./gradlew :demo:compileDebugKotlin` | ✅ BUILD SUCCESSFUL | exit 0，29 tasks up-to-date，0 错误 |
| 2 | `./gradlew :demo:compileDebugAndroidTestKotlin` | ✅ BUILD SUCCESSFUL | exit 0，41 tasks up-to-date，0 错误 |
| 3 | `./gradlew :demo:assembleRelease` | ✅ BUILD SUCCESSFUL | exit 0，86 tasks（1 executed, 85 up-to-date）；产物 `demo/build/outputs/apk/release/demo-release-unsigned.apk`（8.4M，11-22 20:16） |
| 4 | `./gradlew :demo:assembleDebug` | ⚠️ 环境限制失败 | 失败于 `validateSigningDebug`：`Unable to create debug keystore in /Users/chenweilun/.android because it is not writable` —— 沙箱禁写 `~/.android` 的环境限制，非代码问题；与 demo-preview-a2 实测一致。按 captain 指示不修签名配置。debug APK 为团队成员此前成功构建的产物（`demo-debug.apk`，11M，11-22 15:14）佐证 debug 代码路径本身可打包 |
| 5 | R8 seeds.txt | 【未验证：R8 seeds.txt】 | demo/wisdom-ui 的 `buildTypes` 均未启用 minify（R8 off，默认 release 不混淆），故无 `seeds.txt`/mapping 输出；R8 冒烟以 assembleRelease 打包成功 + lintVitalRelease 通过为准 |

### 1.1 demo/build.gradle.kts androidTest 依赖块复核（Q4 授权口径）

```
androidTestImplementation(composeBom)                    // BOM 平台
androidTestImplementation(project(":wisdom-ui"))
androidTestImplementation("androidx.compose.ui:ui-test-junit4")   // 版本随 BOM
androidTestDebugImplementation("androidx.compose.ui:ui-test-manifest")
androidTestImplementation("androidx.test:runner:1.7.0")
androidTestImplementation("androidx.test.ext:junit:1.3.0")
androidTestImplementation(libs.junit)                    // junit4
```

复核结论：✅ 与 Q4 裁决（追加 compose ui-test-junit4 / junit）口径一致；ui-test 版本随 composeBom 管理，无硬编码漂移；`ui-test-manifest` 正确限定 androidTestDebugImplementation。该依赖块为 t6 期间 captain 授权的唯一构建脚本改动，本任务未再改动该文件。

---

## 2. 数量统计（对照规格 4 分类 / 37 组件）

| 指标 | 规格 | 实测 | 证据 |
|------|------|------|------|
| 分类数 | 4 | **4** | `DemoCategory`：Actions / Input / Display / Structure |
| 组件目录数 | 37 | **37** | `DemoComponentId` 枚举恰 37 项；`DemoComponentCatalog.all` 条目分布 Actions 11 / Input 11 / Display 12 / Structure 3 = 37 |
| preview 函数数 | 37 | **37** | previews/ 下 `fun Demo*Preview(...)` 恰 37 个，签名统一 `(modifier, settings)` |
| 详情分发覆盖 | 37 穷尽 | **37** | `DemoComponentPreview.kt` 中 `DemoComponentId.*` 分支恰 37 处 |
| androidTest 用例 | 14 | **14** | `DemoGalleryAndroidTest.kt` 14 个 `@Test` |
| 图标覆盖 | 44 条 WDIconName | 44 | `theme/DemoIcons.kt`（自绘 ImageVector，无 material-icons-extended，Q2 落地） |

---

## 3. 消费者视角审查（禁 internal API / 无私有实现泄露）

静态审查 `android/demo/src`（含 androidTest）：

| 检查项 | 结果 | 证据 |
|--------|------|------|
| internal API 使用 | ✅ CLEAN | grep `internal fun/class/val/var/object/interface` 及 `.internal` 成员访问：0 命中 |
| androidx.navigation / material-icons 依赖 | ✅ CLEAN | 0 命中（导航为 DemoRoute sealed class 内部 state 导航，规格 §2.1） |
| 裸 dp/sp | ✅ 基本令牌化 | 唯一命中 `theme/DemoIcons.kt:75-76` 的 `24.dp` —— 图标 ImageVector 视口定义的物理常量（对齐 iOS 模板 24×24），不属于 UI 样式令牌范畴，判定为合理豁免 |
| 裸 Color(0x…) | ✅ CLEAN | 0 命中；颜色全部经 WDColors/WDTheme.colors 令牌 |
| 公开令牌消费 | ✅ | ThemeView 12 条 WDType 字阶 + 32 色槽走 `WDType.*.toTextStyle()` / `WDColors` / `WDSpacing`；目录/详情/预览统一 WDSpacing/WDRadius/WDSize/WDTheme.colors |

testTag 锚点核验（消费者/QA 可依赖的稳定语义锚点，源码与 androidTest 双侧对齐）：

- 主题页：`theme-button`、`scheme-picker`、`scheme-picker-light`、`scheme-picker-dark`（源码经 `"scheme-picker-$label"` 模板生成，light/dark 均可达）、`scheme-label`、`launch-count`、`audit-viewport-link`
- 目录/详情：`component-row-*`、`component-settings-button`、`settings-reset-button`、`settings-done-button`、`scenario-row-{card,bottomSheet}`
- 组合场景：`composition-{card,bottomSheet,scrollLink,rangeSlider,expiredDate}`、`composition-range-lower/upper`、`composition-sheet(-open)`
- 审计视口：`audit-row-{WD rawValue}`（37 行逐件，含 `audit-row-WDAssigneePicker`）

androidTest 引用的锚点均可在源码侧找到（抽查 theme-button / launch-count / audit-viewport-link / component-settings-button 全部命中；settings-reset-button 仅源码侧有，测试用例未直接引用该 tag，无对齐风险）。

---

## 4. iOS demo 规格逐项对照

| # | 能力 | 状态 | 证据与说明 |
|---|------|------|-----------|
| 1 | 组件目录（4 分类/37 组件列表） | ✅ 编译级验证 | `DemoComponentCatalog.all=37`；ListView 含 Hero 三指标 + 组合场景入口 + 4 分类 section；实机渲染【未验证】 |
| 2 | 详情页预览 | ✅ 编译级验证 | DetailView：实时预览（DemoPreviewCanvas）+ 配置 chips + 变体/状态 section + highlights；37 路分发穷尽；实机渲染【未验证】 |
| 3 | 枚举设置面板 | ✅ 编译级验证 | `DemoSettings(enums: Map<String,Int>)` + 28 个 DemoSettingKeys 稳定 key；SettingsPanel Dialog（reset/done，`setting-button-{key}-{ordinal}`）；越界 ordinal clamp 由预览侧兜底；实机交互【未验证】 |
| 4 | 主题 scheme 切换 | ✅ 编译级验证 | DemoApp 根层 `WDTheme(darkTheme=…, icons=DemoIcons.iconSet)`，运行时切 scheme 整树重组不重启（Q1 落地）；testTag 齐备；实机切换【未验证】 |
| 5 | launchCount | ✅ 编译级验证 | SharedPreferences key `wd.demo.launchCount`（DemoLaunchCounter），onCreate +1，主题页展示 `launch-count`；实机计数断言【未验证】 |
| 6 | 组合场景（5 场景） | ✅ 编译级验证（2 处规格降级） | card / bottomSheet / scrollLink / rangeSlider / expiredDate 全落地；scrollLink 因库无滚动联动 API 降级为静态展示（t6 已标注）；rangeSlider 由两个单值 Slider 组合（不交叉 clamp，文案说明差异）；实机【未验证】 |
| 7 | 无障碍审计视口 | ✅ 编译级验证 | DemoAuditViewport 遍历 37 件代表实例，每行 contentDescription + `audit-row-{rawValue}`；字号走 WDType 公开字阶；实机读屏【未验证】 |
| 8 | UITest（androidTest 14 条） | ✅ 编译级验证 / 【未验证：androidTest 实跑】 | 14 条 @Test 对齐 DEMO-SPEC §7：scheme 切换 / launchCount / 审计语义 / 目录导航 / Slider / Toast×3 / Picker / dark 弹层 / BottomSheet×2 / 组合场景 / ActionSheet；无可用设备，未实跑 |

### 【未验证】清单（汇总）

1. 【未验证：真机/模拟器实跑】——全部 UI 能力仅到编译级验证（assembleRelease 打包成功 + androidTest 编译通过），未做设备安装、截图与人工走查。
2. 【未验证：androidTest 实跑】——14 条用例无设备未执行。
3. 【未验证：R8 seeds.txt】——release 未启用 minify（无 R8 mapping/seeds 输出），R8 冒烟口径降级为打包成功。
4. 【未验证：assembleDebug 全链路】——validateSigningDebug 环境限制（沙箱禁写 ~/.android），debug 签名打包未在本环境复跑。
5. 【未验证：scheme 运行时切换观感 / launchCount 持久化】——逻辑与 testTag 锚点已静态核验，行为需实机。

---

## 5. 遗留与说明

- demo-shell-b（t2/t6）、demo-catalog-b（t3）、demo-preview-a2（t4）、demo-preview-b（t5）交付与 DEMO-SPEC 契约一致性已交叉抽查（签名、testTag、目录计数、令牌化）。
- demo/build.gradle.kts 的 androidTest 依赖块为 captain（Q4）授权改动，本 QA 未再改构建脚本；本任务全程仅写本报告文件。
- 未提交 git、未打 tag；工作区 gradle 缓存目录 `.gradle-t6-home` 为团队共享预热缓存（captain 口径保留），本任务自建的临时目录已清理。
