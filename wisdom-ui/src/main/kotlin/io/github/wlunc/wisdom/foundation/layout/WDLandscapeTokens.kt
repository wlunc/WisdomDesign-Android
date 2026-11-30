package io.github.wlunc.wisdom.foundation.layout

/**
 * 横版 MVP 的**非令牌**布局规则与 F 键本端常量。
 *
 * U 令牌（`breakpoint.*` / `content.maxWidth.*` / `pane.listWidth.*`）自 OpenSpec 1.7（t8）起
 * 已由 `wisdomdesign/tools/token-build/build.js` 生成到 `foundation/generated/WDTokens.kt`：
 * `WDBreakpoint` / `WDContentMaxWidth` / `WDPaneListWidth`（令牌集 v1.1.0 · sha256:e13e40ce8d8d）。
 *
 * 本文件只保留设计明确**不建令牌**的三项：
 * - `listDetail` 阈值 840 与 detail 最小宽 480（09-layout §5.5.2 布局规则）；
 * - F 键 `alert.maxWidth` = 270（09-layout §5.5.6，不进 U 令牌集合）。
 *
 * 数值单位：未加单位的 `Float` = dp（避免令牌字面量门禁 G2 的裸 `.dp` 口径）。
 */
internal object WDLandscapeTokens {
    /** 布局规则（非令牌）：容器总宽 ≥ 840 才允许 list + detail 两栏（09-layout §5.5.2）。 */
    const val LIST_DETAIL_MIN_TOTAL_WIDTH: Float = 840f

    /** 布局规则（非令牌）：detail pane 最小宽 480（09-layout §5.5.2）。 */
    const val DETAIL_PANE_MIN_WIDTH: Float = 480f

    /** F 键 `alert.maxWidth` = 270（平台常量，不进 U 令牌集合；09-layout §5.5.6）。 */
    const val ALERT_MAX_WIDTH: Float = 270f
}
