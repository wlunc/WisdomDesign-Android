# P3 横版 8 组件截图（Android）

由 `WDLandscapeComponentScreenshotTest` 生成（Robolectric NATIVE 图形真实渲染 Compose）：

```bash
cd android
./gradlew :wisdom-ui:testDebugUnitTest --tests '*WDLandscapeComponentScreenshotTest*'
# 产物：wisdom-ui/build/screenshots/landscape/components/
```

命名与 iOS `WDLandscapeComponentsSnapshotTests` 基线同名（语义对应，不承诺像素一致）：

| 文件 | 场景 | UI 断言（`WDLandscapeComponentTest`） |
| --- | --- | --- |
| `landscape-navbar-inline.png` | 844×120，横屏 `largeTitle` 传入 | 强制内联 44；未注入时保持 112 |
| `landscape-tabbar-bottom.png` | 844×180 | 栏高 56、四项等宽、点击命中与选中态 |
| `landscape-sheet-ipad-centered.png` | 1024×520 | Expanded 内容宽 448（卡片 480） |
| `landscape-alert-ipad-270.png` | 1024×520 | 内容宽 230（卡片 270），两档宽同值 |
| `landscape-list-pane-320.png` | 320×420 | 行/区 320 限宽；分栏不套整版 640/720 |
| `landscape-form-ipad-720-base100.png` | 1024×360，字体 100% | 限宽 720 居中；标签与控件同行 |
| `landscape-form-ipad-720-ax3.png` | 1024×420，fontScale 1.3 | 限宽不裁剪 |
| `landscape-card-grid-ipad-2col.png` | 1024×560 | `WDCardColumns`：2 × ≥300 才两列 |
| `landscape-empty-ipad.png` | 1024×320 | 限宽 720 居中；文本 ≤ 240 |

## 【未验证】

- 深色、RTL、AX 全矩阵、真机走查未执行；
- 组件层只读 `LocalLayoutMetrics`（源码扫描 `WDLandscapeComponentSourceTest`），
  未注入适配层时保持旧 1.1 路径（`isMeasured = false`）。
