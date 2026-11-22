package io.github.wlunc.wisdom.components.primitives.WDProgressRing

import androidx.compose.ui.unit.Dp
import io.github.wlunc.wisdom.foundation.generated.WDComponent
import io.github.wlunc.wisdom.foundation.generated.WDMotion
import io.github.wlunc.wisdom.foundation.generated.WDSize
import io.github.wlunc.wisdom.foundation.generated.WDSpacing

/** C-15 #16 canonical：受控值名必须逐字为 value。 */
public const val WDProgressRingControlledValueName: String = "value"

/** U6 状态全序：disabled > loading > pressed > focused > hover > default。 */
internal val WDProgressRingStateOrder: List<String> = listOf(
    "Disabled", "Loading", "Pressed", "Focused", "Hover", "Default",
)

/** 环径锁死；设计 15 的 60/44 直径与 6/5 线宽均由生成令牌表达。 */
internal data class WDProgressRingGeometry(
    internal val diameter: Dp,
    internal val strokeWidth: Dp,
) {
    internal companion object {
        internal val Standard = WDProgressRingGeometry(
            diameter = WDSize.rowHeightComfortable,
            strokeWidth = WDSpacing.s4 + WDSpacing.s1,
        )
        internal val Compact = WDProgressRingGeometry(
            diameter = WDSize.rowHeightCompact,
            strokeWidth = WDSize.sheetHandleHeight + WDSpacing.s1,
        )
        internal const val START_ANGLE_DEGREES: Float = -90f
        internal const val FULL_SWEEP_DEGREES: Float = 360f
        internal const val FULL_PROGRESS: Float = 1f
        internal const val ZERO_PROGRESS: Float = 0f
        internal val EASE_OUT_MILLIS: Int = WDComponent.progressEaseOutMillis
        internal val VALUE_ANIMATION_MILLIS: Int = WDMotion.durationBase
    }
}

internal fun WDProgressRingSize.geometry(): WDProgressRingGeometry = when (this) {
    WDProgressRingSize.Standard -> WDProgressRingGeometry.Standard
    WDProgressRingSize.Compact -> WDProgressRingGeometry.Compact
}

internal fun resolveProgressRingState(
    disabled: Boolean,
    loading: Boolean,
    pressed: Boolean,
    focused: Boolean,
    hovered: Boolean,
): String = when {
    disabled -> WDProgressRingStateOrder[0]
    loading -> WDProgressRingStateOrder[1]
    pressed -> WDProgressRingStateOrder[2]
    focused -> WDProgressRingStateOrder[3]
    hovered -> WDProgressRingStateOrder[4]
    else -> WDProgressRingStateOrder[5]
}

/** 纯 JVM 可断言的受控值解析；value 钳制到 0..1，null = 不确定态。 */
internal data class WDProgressRingProgress(
    internal val target: Float,
    internal val isIndeterminate: Boolean = false,
) {
    internal val isComplete: Boolean get() = !isIndeterminate && target >= WDProgressRingGeometry.FULL_PROGRESS

    internal companion object {
        internal fun resolve(value: Float?): WDProgressRingProgress = if (value == null) {
            WDProgressRingProgress(WDProgressRingGeometry.ZERO_PROGRESS, isIndeterminate = true)
        } else {
            WDProgressRingProgress(coerce(value))
        }

        private fun coerce(value: Float): Float = when {
            value.isNaN() || value <= WDProgressRingGeometry.ZERO_PROGRESS -> WDProgressRingGeometry.ZERO_PROGRESS
            value >= WDProgressRingGeometry.FULL_PROGRESS -> WDProgressRingGeometry.FULL_PROGRESS
            else -> value
        }
    }
}
