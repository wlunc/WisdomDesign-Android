# M6 批出口报告 · WisdomDesign-Android（场景 + 回归发布 1 件）

> 时点：2026-11-22（Asia/Shanghai）。依据 `docs/DEV-PLAN.md` §2.7 / §14.7 / §10.3 的 7 条出口判据逐条判定。
> 口径：所有 Gradle 命令在 `android/` 下执行；`GRADLE_USER_HOME=.gradle-t6-home`（与 t1/t2 同）。
> 真源：`wisdomdesign/`（设计仓，只读）；签名冻结 = `docs/M6-SIGNATURE-FREEZE.md`（t1）。
> 报告落盘 = `android/docs/M6-EXIT-REPORT.md`；本轮未创建/移动/删除任何 git tag、未提交 git、未改 `android/docs` 以外文件。
> 更新（t6，2026-11-22 19:25+）：t5 修复版本链后重验判据⑤/⑦——POM 三查已通过、`publishToMavenLocal` 仍受沙箱 `~/.m2` 权限阻塞；wisdomGate 重跑仍 exit 0。其余判据维持原判定。

## 0. 判定摘要（先给结论）

| # | 出口判据（§14.7） | 判定 | 一句话证据 |
| --- | --- | --- | --- |
| ① | 批前冻结（1 件） | ✅ 通过 | `docs/M6-SIGNATURE-FREEZE.md` 228 行 / 7 节；C-15 selection 1 行 0 不一致；I-1…I-5 已核 |
| ② | 无障碍回归（TalkBack 闭眼走查 + demo 审计） | ⚠️ 部分通过 / 真机【未验证】 | 7 条 `WDAssigneePicker` 单测含语义源断言、202/202 总单测绿；`:demo:assembleRelease` exit 0；**TalkBack 闭眼走查无真机记录 ⇒ 留档项【未验证】** |
| ③ | 截图封板（37 × 浅/深 × 默认/2.0 × LTR/RTL） | ⚠️【未验证】 | 仓库无截图插件 / `validateDebugScreenshotTest` 任务 / 基线产物；无真机 ⇒ 无法封板 |
| ④ | 全量门禁 | ✅ 通过 | `./gradlew wisdomGate` **exit 0**（3m10s，74 tasks，14 executed）；`apiDump` 后再跑哈希一致；`git diff --exit-code` 返回 1 = M6 ABI 未提交（t2 预期增量，非 dump 漂移） |
| ⑤ | 发布前层 | ⚠️ 部分通过 / 环境阻塞 | t5 修复后 POM 三查已通过：catalog `wisdom = "1.0.0-SNAPSHOT"`，默认 POM == catalog，`-Pwisdom.version=1.0.0` POM == `1.0.0`，`WISDOM_VERSION` 覆盖亦生效；`publishToMavenLocal` 仍 **exit 1**（沙箱 `~/.m2` 父目录无法创建）⇒ 发布冒烟【未验证】/环境阻塞 |
| ⑥ | 双端同 tag `v1.0.0` | ⏳ 待用户确认 | 两端 `git tag -l` 均为空；**本任务禁止创建/移动/删除 tag**，未执行任何 tag 操作 |
| ⑦ | 发布 checklist（§10.3） | ❌ 未通过 | 6 步中仅第 2/4（部分）/5（部分）可判；POM 三查已通过，但设计仓 tag、两端提交、benchmark、双端同 tag 仍未完成 |

> **总判定：M6 尚不可结批出口**。① 冻结、④ 门禁、⑤ 的 POM 三查已绿；⑤ 剩余发布冒烟为环境阻塞【未验证】；②/③ 依赖真机与截图插件，⑥ 需用户拍板，⑦ 仍未全勾。见 §5 未验证台账与 §6 补齐路径。

## 1. 本批交付

| 类别 | 件数 | 组件 |
| --- | --- | --- |
| composites | 1 | `WDAssigneePicker`（设计 37/37；单选 `String?` / 多选 `Set<String>` 两重载 + 未指派回传 `null`） |
| 签名冻结 | 1 | `docs/M6-SIGNATURE-FREEZE.md`（t1） |
| ABI 增量 | +50 行 / -0 | `wisdom-ui/api/wisdom-ui.api`：Item / Kt(2 重载) / Size / Unassigned；无 Contract 类（已 internal） |

## 2. 门禁与命令实测记录（逐条 exit code / 输出摘要）

| # | 命令原文 | exit | 输出摘要 |
| --- | --- | --- | --- |
| G-1 | `GRADLE_USER_HOME=.gradle-t6-home ./gradlew wisdomGate`（t6 重跑） | **0** | t3 `BUILD SUCCESSFUL in 3m 10s`；t6 重跑 `BUILD SUCCESSFUL in 3m 8s` / 74 actionable tasks（14 executed, 60 up-to-date）。G1 m3 双口径 import=1 / grep=1（仅 `WDMaterialScheme.kt`）；G2 PASS；G5/G6 PASS（inferredUnstable=0, knownUnstable=3≤3）；G7 PASS（tokens v1.1.0 · sha256:953044a8… 与 WDTokensVersion 一致）；G8 PASS（release Preview=0, debug Preview=1）；G9 PASS；G13 **4 处既有 warning**（模板文档），exit 0。 |
| G-2 | `GRADLE_USER_HOME=.gradle-t6-home ./gradlew :wisdom-ui:apiDump` | **0** | `BUILD SUCCESSFUL in 7s` / `apiDump UP-TO-DATE`。前后 `shasum -a 256 wisdom-ui/api/wisdom-ui.api` = `90f6ced0…5e027`（一致，零新增漂移）。 |
| G-3 | `git diff --exit-code -- wisdom-ui/api/wisdom-ui.api` | **1** | 输出 +50/-0 行的 M6 ABI 新增（WDAssigneePicker 4 类型），**这是 t2 尚未提交的预期增量**；apiDump 前后哈希一致 ⇒ 非生成漂移。提交后应为 0。 |
| G-4 | `GRADLE_USER_HOME=.gradle-t6-home ./gradlew :wisdom-ui:testDebugUnitTest` | **0** | `BUILD SUCCESSFUL in 1s`（UP-TO-DATE）。XML 汇总：`43 files, tests=202, failures=0, errors=0, skipped=0`（含 WDAssigneePickerTest 7 条 `@Test`）。 |
| G-5 | `GRADLE_USER_HOME=.gradle-t6-home ./gradlew :wisdom-ui:assembleRelease` | **0** | `BUILD SUCCESSFUL in 1s`（28 tasks up-to-date）。产物 `wisdom-ui/build/outputs/aar/wisdom-ui-release.aar`（826,523 B）。 |
| G-6 | `GRADLE_USER_HOME=.gradle-t6-home ./gradlew :wisdom-ui:generatePomFileForMavenPublication`（默认，t6 重验） | **0** | `BUILD SUCCESSFUL in 636ms`；POM `<version>1.0.0-SNAPSHOT</version>`（`wisdom-ui/build/publications/maven/pom-default.xml:12`）；`gradle/libs.versions.toml:11` `wisdom = "1.0.0-SNAPSHOT"` ⇒ **默认 POM == catalog** ✅ |
| G-7 | `GRADLE_USER_HOME=.gradle-t6-home ./gradlew :wisdom-ui:generatePomFileForMavenPublication -Pwisdom.version=1.0.0`（t6 重验） | **0** | `BUILD SUCCESSFUL in 643ms`；POM `<version>1.0.0</version>`（`pom-default.xml:12`）⇒ `-Pwisdom.version` 生效 ✅。附加 `WISDOM_VERSION=2.3.4` 验证 POM=2.3.4（链式优先级成立，验后已恢复默认 POM）。 |
| G-8 | `GRADLE_USER_HOME=.gradle-t6-home ./gradlew :wisdom-ui:publishToMavenLocal`（t6 重验） | **1** | 与 t3 一致：`Could not write to resource 'file:/Users/chenweilun/.m2/repository/.../wisdom-ui-1.0.0-SNAPSHOT.aar' — Unable to create parent directories`；`BUILD FAILED in 26s`；沙箱 `~/.m2` 不可写，发布冒烟【未验证】/环境阻塞（非代码失败）。 |
| G-9 | `GRADLE_USER_HOME=.gradle-t6-home ./gradlew :demo:assembleRelease` | **0** | `BUILD SUCCESSFUL in 20s`（86 tasks, 17 executed）。产物 `demo/build/outputs/apk/release/demo-release-unsigned.apk`（8.2 MB，未签名）；R8 冒烟可跑。 |
| G-10 | `git tag -l`（android）/ `git -C ../iOS tag -l` / `git -C ../wisdomdesign tag -l` | **0** | 三仓均 **空 tag 列表**；未创建任何 tag。 |

## 3. 七条判据逐条判定（DEV-PLAN §14.7）

### ① 批前冻结 ✅ 通过
- 证据：`docs/M6-SIGNATURE-FREEZE.md`（25,065 B / 228 行 / 7 节），登记 `WDAssigneePicker` 单选 `selection:String? + onSelectionChange:(String?)->Unit`、多选 `selection:Set<String> + onSelectionChange:(Set<String>)->Unit`；`WDAssigneePickerSize{Standard,Compact}`、`WDAssigneePickerItem` / `WDAssigneePickerUnassigned` 值类型。
- C-15：`selection`（← `selectedIds`）1 行逐字核对 0 不一致；契约 8 params 与真源核对 0 不一致；I-1…I-5、D1–D10 + D11 视觉修订已登记。
- 保留：P-1（多选汇总朗读）/ P-2（双端 tag 时序）仍待用户/captain 拍板，不阻塞冻结本身（见 §5）。

### ② 无障碍回归 ⚠️ 部分通过（真机【未验证】）
- 已验证：`WDAssigneePickerTest`（7 条 `@Test`）源码级断言 `contentDescription = item.accessibilityLabel`、`if (item.isEnabled)`（disabled 留无障碍树）、`haptics.toggle()`、`rememberWDMotionScale()`、`onSelectionChange(null)`、48dp 热区、L-B 无 m3/无资源；202/202 总单测绿。`:demo:assembleRelease` exit 0（R8 冒烟）。
- 【未验证】TalkBack 闭眼走查 + demo 真机审计：**沙箱无真机/无 TalkBack**，无走查记录留档。归属 = QA + 设计（真机环境）；补齐时点 = M6 出口评审前（真机可用当日）。
- 判定：按 §14.7 ②的“走查记录留档”严格口径，缺真机留档 ⇒ **不可判 ✅**；记录为部分通过。

### ③ 截图封板 ⚠️【未验证】
- 证据：`:wisdom-ui:tasks --all` **无** `validateDebugScreenshotTest` 或任何 screenshot 任务；`gradle/libs.versions.toml` 无 screenshot 插件；仓库无 `src/androidTest` / 截图基线目录；无真机。
- 37 件 × 浅/深 × 默认/2.0 × LTR/RTL 的基线**不存在**，无法封板。归属 = android-dev（接插件 + 源集）+ 设计/QA（真机截图与比对）；补齐时点 = M6 出口评审前（V1/V14，见 §5）。

### ④ 全量门禁 ✅ 通过
- `wisdomGate` exit 0（G1–G13 + apiCheck + assembleRelease/Debug + testDebugUnitTest 全绿；G13 4 处既有 warning 为文档模板，M0–M2 warning 口径）。
- 漂移检查：`apiDump` 前后哈希一致；`git diff --exit-code` 返回 1 仅为 M6 ABI 未提交（+50 行，t2 预期），提交后归零。
- 门禁耗时实测 3m10s（目标 ≤10 min，满足；但目标值非承诺）。

### ⑤ 发布前层 ⚠️ 部分通过 / 环境阻塞（t6 重验）
- **POM 三查已通过（t5 修复版本链后由 t6 独立实测）**：`gradle/libs.versions.toml:11` 新增 `wisdom = "1.0.0-SNAPSHOT"`；`wisdom-ui/build.gradle.kts:59` 改为 `(findProperty("wisdom.version") as? String) ?: System.getenv("WISDOM_VERSION") ?: libs.versions.wisdom.get()`。默认 POM = `1.0.0-SNAPSHOT` == catalog；`-Pwisdom.version=1.0.0` POM = `1.0.0`；附加 `WISDOM_VERSION=2.3.4` POM = `2.3.4`（优先级 `-P > env > catalog` 成立）。两条 POM 命令 exit 0；`pom-default.xml` 实际内容已逐次读取核对（非仅引用 t5 输出）。
- `wisdomGate` t6 重跑仍 exit 0（3m8s，见 G-1），版本链修复未引入门禁回归。
- **发布冒烟仍【未验证】/环境阻塞**：`publishToMavenLocal` t6 重验 exit 1，沙箱 `~/.m2/repository` 父目录无法创建（非代码失败）。归属 = 运行环境（开放 `~/.m2` 写权限）；补齐时点 = M6 出口评审前 / 可写环境。
- 【未验证】集成 APK 差（E2）/ `apkanalyzer dex` m3 占比：无 benchmark 产物/基线，本轮不出数字（归属 android-dev，M6 出口前或发布前层专项）。

### ⑥ 双端同 tag `v1.0.0` ⏳ 待用户确认
- Android / iOS / 设计仓 `git tag -l` 均空；**未创建/移动/删除任何 tag**。
- 本任务明令禁止打 tag；冻结文档 §5 P-2 已登记时序待确认。判定 = 待用户确认（非通过、非失败）。

### ⑦ 发布 checklist ❌ 未通过
| §10.3 步 | 状态 | 依据 |
| --- | --- | --- |
| 1 设计仓令牌+契约冻结并打 tag、产出 dist/* + manifest | ⚠️ 部分 | `../wisdomdesign/dist/{tokens,contracts}.manifest.json` 存在（tokens v1.1.0 / contracts v1.0.0），但设计仓 tag 列表空 ⇒ 未打 tag |
| 2 跑设计仓生成器（两端生成物 + manifest） | ✅（本端可判） | G7 banner tokens v1.1.0 · sha256:953044a8… 与 manifest 一致；iOS 端生成物本轮未核（【未验证】，归 ios-dev） |
| 3 两端提交：Android `apiDump` + `wisdom-ui.api` 与生成物同一提交 | ❌ | 当前 M6 变更全部未提交（git status 显示 `api` 修改 + 3 个 untracked 路径）；无法判同提交 |
| 4 两端跑绿：`wisdomGate` + `:demo:assembleRelease` + benchmark | ⚠️ 部分 | 本端 `wisdomGate` exit 0、`:demo:assembleRelease` exit 0；**benchmark 无产物**【未验证】；iOS 端【未验证】（归 ios-dev） |
| 5 发布前层：集成 APK 差 + `apkanalyzer dex` + POM 三查 + tag 校验 | ⚠️ 部分 | POM 三查已通过（t6 重验，见 ⑤）；E2/dex 无产物；tag 均空；`publishToMavenLocal` 环境阻塞 |
| 6 两端打同 tag `v1.0.0`；tag 前确认三仓 HEAD 与 versions.md 一致 | ⏳ 待用户确认 | 未打 tag；本任务禁止；`docs/versions.md` 不存在 |

## 4. 本次实测命令全集（可复制）

```bash
cd /Users/chenweilun/Workspace/WisdomDesign/android
export GRADLE_USER_HOME=.gradle-t6-home
./gradlew wisdomGate
./gradlew :wisdom-ui:apiDump && git diff --exit-code -- wisdom-ui/api/wisdom-ui.api
./gradlew :wisdom-ui:testDebugUnitTest
./gradlew :wisdom-ui:assembleRelease
./gradlew :wisdom-ui:generatePomFileForMavenPublication
./gradlew :wisdom-ui:generatePomFileForMavenPublication -Pwisdom.version=1.0.0
./gradlew :wisdom-ui:publishToMavenLocal
./gradlew :demo:assembleRelease
git tag -l && git -C ../iOS tag -l && git -C ../wisdomdesign tag -l
```

附：XML 单测计数（43 files / 202 tests / 0 fail / 0 error / 0 skip）由 `wisdom-ui/build/test-results/testDebugUnitTest/*.xml` 统计得到。

## 5. 【未验证】台账（不得写“已通过”）

| 项 | 缺口 | 归属 | 补齐时点 |
| --- | --- | --- | --- |
| TalkBack 闭眼走查 + demo 真机审计（判据②） | 沙箱无真机、无走查记录 | QA + 设计（真机环境） | M6 出口评审前 |
| 37 件 × 浅/深 × 默认/2.0 × LTR/RTL 截图封板（判据③，V1/V14） | 截图插件/任务/基线全缺 | android-dev（插件+源集）+ QA/设计（真机） | M6 出口评审前 |
| `publishToMavenLocal` 发布冒烟（判据⑤，t6 重验仍阻塞） | 沙箱 `~/.m2/repository` 父目录无法创建（exit 1，非代码失败） | 运行环境（开放 `~/.m2` 写权限） | M6 出口评审前 / 可写环境重跑 |
| 性能数字 E2 / m3 dex 占比 / B1/B2（判据⑤/⑦-5） | `:benchmark` 模块与结果 JSON 均不存在 | android-dev | M6 出口前或发布前层专项 |
| iOS 端 `wisdomGate` / `:demo:assembleRelease` / benchmark / 生成物 / tag（判据⑦-2/4/6） | 本轮仅核 Android 仓 | ios-dev | 双端联调前 |
| 设计仓 tag + 三仓 HEAD 与 `versions.md` 一致（判据⑦-1/6） | 设计仓无 tag；`docs/versions.md` 不存在 | 项目负责人 / lead | tag 前 |
| P-1 多选汇总朗读、P-2 双端 tag 时序（冻结文档 §5） | 真源无结论 | 用户 / 设计 / captain | M6 出口评审前拍板 |
| 门禁耗时目标 ≤10 min / ≤5 min warm | 目标值非实测承诺 | tech-lead | 持续观测 |

## 6. 阻塞项与建议补齐路径（按优先级）

1. **版本链接线 —— ✅ 已闭合（t5 修复 / t6 重验）**：`libs.versions.toml:11` 已有 `wisdom = "1.0.0-SNAPSHOT"`，`wisdom-ui/build.gradle.kts:59` 已接线 `-P > env > catalog`；G-6/G-7（及 `WISDOM_VERSION` 附加验证）均已实测通过，无需再作为补齐项。
2. **环境放行 publishToMavenLocal（⑤ 唯一剩余阻塞）**：在 writable 环境重跑；若 Dokka 离线警告仍在，可只验 `generateMetadataFileForMavenPublication` + `pom-default.xml`（本轮已取证 POM 三查通过）。
3. **提交 M6 变更（⑦-3 阻塞）**：由 lead/owner 按 Conventional Commits 提交 `WDAssigneePicker` 实现 + 7 单测 + `api/wisdom-ui.api`（+50）同提交；提交后 `git diff --exit-code` 归零。
4. **截图插件 + 真机走查（②③ 阻塞）**：接 screenshot 插件、产出 37×8 基线；TalkBack 闭眼走查留档。
5. **tag（⑥ 阻塞，用户确认）**：用户/项目负责人确认三仓 HEAD 与 versions.md 一致后，由 **有权限者** 打双端同 tag `v1.0.0`；本任务未创建任何 tag。

## 7. 变更纪律

- 本轮**只新增** `android/docs/M6-EXIT-REPORT.md`（本报告）；未修改源码、构建脚本、ABI、契约或其它目录。
- 未创建/移动/删除 git tag；未 `git commit` / `git push`。
- 未闭合项全部登记为【未验证】/未通过/待确认，未写成“已通过”。
