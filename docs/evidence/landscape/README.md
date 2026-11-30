# 横版截图证据（Android）

来源：openspec change `add-landscape-layout-support`。
- P2（tasks 2.6）：分栏容器 3 档宽 + 空详情/选中态（Robolectric NATIVE 真实渲染）；
- P3（tasks 3.2 / 3.3 Android 半）：8 组件横版截图 + 2 张 golden page（横屏一级页 / iPad 分栏）。

## 1. 分栏容器（tasks 2.6）

由 `WDListDetailScreenshotTest` 生成：`./gradlew :wisdom-ui:testDebugUnitTest --tests '*WDListDetailScreenshotTest*'`
产物目录 `wisdom-ui/build/screenshots/landscape/`。

| 文件 | 容器宽 | 形态 |
| --- | --- | --- |
| `container-390-compact-single.png` | 390 | Compact 单列 |
| `container-700-regular-single.png` | 700 | Regular 单列（< 840） |
| `container-1024-expanded-split-empty.png` | 1024 | Expanded 两栏 · 空详情 |
| `container-1024-expanded-split-selected.png` | 1024 | Expanded 两栏 · 选中详情 |

## 2. 8 组件横版（tasks 3.2）

由 `WDLandscapeComponentScreenshotTest` 生成（命名对齐 iOS `WDLandscapeComponentsSnapshotTests`，
语义对应、不承诺像素一致）：`./gradlew :wisdom-ui:testDebugUnitTest --tests '*WDLandscapeComponentScreenshotTest*'`
产物目录 `wisdom-ui/build/screenshots/landscape/components/`，入库见 [components/](components/)。

| 组件 | 文件 | 断言 |
| --- | --- | --- |
| WDNavigationBar | `landscape-navbar-inline.png` | 横屏大标题降级内联 44 |
| WDTabBar | `landscape-tabbar-bottom.png` | 底部等宽、不转侧轨 |
| WDBottomSheet | `landscape-sheet-ipad-centered.png` | Regular/Expanded 居中卡片 ≤ 480 |
| WDAlert | `landscape-alert-ipad-270.png` | 两档宽均定宽 270 |
| WDListSection / WDListRow | `landscape-list-pane-320.png` | list pane 320 限宽 |
| WDFormRow | `landscape-form-ipad-720-base100.png` / `-ax3.png` | 限宽 720 居中、字体 100%/130% |
| WDCard | `landscape-card-grid-ipad-2col.png` | 列宽由容器计算（2 × ≥300 才两列） |
| WDEmptyState | `landscape-empty-ipad.png` | 限宽居中、文本 ≤ 240 |

## 3. Golden pages（tasks 3.3 Android 半）

由 `WDGoldenPageTest` 生成：`./gradlew :wisdom-ui:testDebugUnitTest --tests '*WDGoldenPageTest*'`
产物目录 `wisdom-ui/build/screenshots/landscape/`。

| 文件 | 尺寸 | 内容 |
| --- | --- | --- |
| `golden-landscape-primary.png` | 844×390 | 手机横屏一级页：单列 + 内联导航 44 + 底部等宽 Tab；Page Spec 声明 maxContentWidth=640 居中 |
| `golden-split-empty.png` | 1024×768 | iPad 分栏：list pane 320 + 空详情（`WDEmptyState`） |
| `golden-split-selected.png` | 1024×768 | iPad 分栏：选中 task-2，详情包含 FormRow + Card |

交互测试（同 `WDGoldenPageTest`）：未选中 = 空详情；点列表行 = 详情；点返回（宿主清空选中）=
回到空详情（design D7：容器不接管导航/状态恢复）。

## 【未验证】

- 真机 / 模拟器像素级截图与深色、AX 字号全矩阵、RTL、多窗口 / Stage Manager、折叠铰链未执行；
- 这些 PNG 是可复现的 JVM 渲染证据，不替代真机走查，也不作为碰像素门禁；
- 两端并排验收由 t7 汇总（本页只提供 Android 半）。
