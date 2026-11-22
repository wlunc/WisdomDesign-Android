package io.github.wlunc.wisdom.components.primitives.WDSearchField

import io.github.wlunc.wisdom.foundation.generated.WDSize
import io.github.wlunc.wisdom.foundation.generated.WDSpacing

/** C-15 #04 canonical（value→text；14 行改名之一）。 */
public const val WDSearchFieldControlledValueName: String = "text"

/** 字段盒高度恒为 46dp（所有状态不变），与 WDTextField 使用同一令牌。 */
internal val WDSearchFieldHeight: androidx.compose.ui.unit.Dp = WDSize.fieldHeight

/** 图标与文字间距、水平内距全部走间距令牌。 */
internal val WDSearchFieldIconGap: androidx.compose.ui.unit.Dp = WDSpacing.s3
internal val WDSearchFieldHorizontalPadding: androidx.compose.ui.unit.Dp = WDSpacing.s4

/** U6 状态优先级：disabled > loading > pressed > focused > hover > default（本组件无 disabled/loading 入参）。 */
internal val WDSearchFieldStateOrder: List<WDSearchFieldVisualState> = listOf(
    WDSearchFieldVisualState.Disabled,
    WDSearchFieldVisualState.Loading,
    WDSearchFieldVisualState.Pressed,
    WDSearchFieldVisualState.Focused,
    WDSearchFieldVisualState.Hover,
    WDSearchFieldVisualState.Default,
)

/** 搜索字段的纯几何：给定宽度与图标尺寸，返回文本区可用宽度（Float，供 JVM 断言）。 */
internal data class WDSearchFieldGeometry(
    val availableTextWidth: Float,
    val visibleCancel: Boolean,
) {
    internal companion object {
        fun resolve(totalWidth: Float, iconSize: Float, gap: Float, padding: Float, hasCancel: Boolean): WDSearchFieldGeometry {
            val fixed = iconSize + gap * FIXED_SLOT_COUNT + padding * HORIZONTAL_PADDING_FACTOR
            return WDSearchFieldGeometry(
                availableTextWidth = (totalWidth - fixed).coerceAtLeast(0f),
                visibleCancel = hasCancel,
            )
        }
        private const val FIXED_SLOT_COUNT: Int = 2
        private const val HORIZONTAL_PADDING_FACTOR: Float = 2f
    }
}
