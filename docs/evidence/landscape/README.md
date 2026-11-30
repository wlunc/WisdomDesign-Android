# 横版分栏容器截图证据（Android）

来源：openspec change `add-landscape-layout-support`，tasks **2.6**（Android 分栏容器）。

生成命令（Robolectric NATIVE 图形真实渲染；仓库当前没有 screenshot 插件/真机，
`captureToImage()` 在 Robolectric 下不可用，故由测试用 `decorView.draw(Canvas)` 落 PNG）：

```bash
cd android
./gradlew :wisdom-ui:testDebugUnitTest --tests '*WDListDetailScreenshotTest*'
# 产物：wisdom-ui/build/screenshots/landscape/
```

入库文件（4 张，1024 宽为两栏）：

| 文件 | 容器宽 | 形态 | 说明 |
| --- | --- | --- | --- |
| `container-390-compact-single.png` | 390 | Compact 单列 | list 全宽，无 detail |
| `container-700-regular-single.png` | 700 | Regular 单列 | < 840，不隐式两栏 |
| `container-1024-expanded-split-empty.png` | 1024 | Expanded 两栏 | 未选中：list + 空详情插槽 |
| `container-1024-expanded-split-selected.png` | 1024 | Expanded 两栏 | 选中：list（320）+ detail（≥480） |

同一测试的断言：390/700 左右取样像素一致（单列）；1024 的 list/detail 背景可区分、
list pane = 320dp；Compose 语义树测试 `WDListDetailContainerTest` 另断言 pane 宽 320–360、
detail ≥ 480、840 临界、`variant=single`、受控选中与空详情。

## 【未验证】

- 真机 / 模拟器像素级截图与深色、AX 字号（100%/200%）、RTL 组合矩阵未执行（无设备与 screenshot 插件）；
- 多窗口 / Stage Manager、折叠铰链形态未验证；
- 这些 PNG 是可复现的 JVM 渲染证据，不替代真机走查，也不作为碰像素门禁。
