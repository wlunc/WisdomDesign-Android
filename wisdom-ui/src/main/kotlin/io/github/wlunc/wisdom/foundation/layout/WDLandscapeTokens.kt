package io.github.wlunc.wisdom.foundation.layout

/**
 * 横版 MVP（openspec change add-landscape-layout-support）U 令牌与布局规则的本端镜像。
 *
 * **真源**：`wisdomdesign/tokens/wisdom.tokens.json`（令牌集 v1.1.0 · sha256:e13e40ce8d8d）的
 * `breakpoint.*`、`content.maxWidth.*`、`pane.listWidth.*`；`listDetail` 阈值 840 与 detail 最小宽 480
 * 是布局规则（`docs/09-layout.md` §5.5.2），按设计不建令牌。
 *
 * **TODO(t8)**：设计仓 token-build 目前不 emit 这三组令牌（`--check` 只校验 banner sha，属假绿；
 * 已立项 OpenSpec 1.7 / AgentTeams t8）。t8 补齐两端生成器出口后，本文件的 U 键常量应替换为
 * `foundation/generated/WDTokens` 的生成常量并删除镜像；在那之前由
 * `WDLandscapeTokenSourceTest` 直接读设计仓令牌源做漂移断言。
 *
 * 数值单位：未加单位的 `Float` = dp（避免令牌字面量门禁 G2 的裸 `.dp` 口径）。
 */
internal object WDLandscapeTokens {
    /** `breakpoint.compact.max` = 427（Compact 上界，配合「< 428」判断）。 */
    const val BREAKPOINT_COMPACT_MAX: Float = 427f

    /** `breakpoint.regular.min` = 428（Regular 下界）。 */
    const val BREAKPOINT_REGULAR_MIN: Float = 428f

    /** `breakpoint.expanded.min` = 744（Expanded 下界）。 */
    const val BREAKPOINT_EXPANDED_MIN: Float = 744f

    /** `content.maxWidth.compact` = 640（手机，含横屏，单列内容最大宽）。 */
    const val CONTENT_MAX_WIDTH_COMPACT: Float = 640f

    /** `content.maxWidth.expanded` = 720（平板 / 宽容器内容最大宽）。 */
    const val CONTENT_MAX_WIDTH_EXPANDED: Float = 720f

    /** `pane.listWidth.min` = 320。 */
    const val PANE_LIST_WIDTH_MIN: Float = 320f

    /** `pane.listWidth.default` = 320。 */
    const val PANE_LIST_WIDTH_DEFAULT: Float = 320f

    /** `pane.listWidth.max` = 360。 */
    const val PANE_LIST_WIDTH_MAX: Float = 360f

    /** 布局规则（非令牌）：容器总宽 ≥ 840 才允许 list + detail 两栏（09-layout §5.5.2）。 */
    const val LIST_DETAIL_MIN_TOTAL_WIDTH: Float = 840f

    /** 布局规则（非令牌）：detail pane 最小宽 480（09-layout §5.5.2）。 */
    const val DETAIL_PANE_MIN_WIDTH: Float = 480f

    /** F 键 `alert.maxWidth` = 270（平台常量，不进 U 令牌集合；09-layout §5.5.6）。 */
    const val ALERT_MAX_WIDTH: Float = 270f
}
