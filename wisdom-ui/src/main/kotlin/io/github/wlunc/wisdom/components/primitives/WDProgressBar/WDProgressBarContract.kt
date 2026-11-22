package io.github.wlunc.wisdom.components.primitives.WDProgressBar

import androidx.compose.ui.unit.Dp
import io.github.wlunc.wisdom.foundation.generated.WDComponent
import io.github.wlunc.wisdom.foundation.generated.WDMotion
import io.github.wlunc.wisdom.foundation.generated.WDSize
import io.github.wlunc.wisdom.foundation.generated.WDSpacing
import io.github.wlunc.wisdom.foundation.generated.WDRadius

/** C-15 #15 canonical：受控值名必须逐字为 value。 */
public const val WDProgressBarControlledValueName: String = "value"

/** U6 状态全序：disabled > loading > pressed > focused > hover > default。 */
internal val WDProgressBarStateOrder: List<String> = listOf(
    "Disabled", "Loading", "Pressed", "Focused", "Hover", "Default",
)

/** 设计 15 的冻结几何：全部由既有令牌组合表达，不写裸 dp。 */
internal object WDProgressBarGeometry {
    internal val TRACK_HEIGHT: Dp = WDSize.iconSm - WDSpacing.s4
    internal val MIN_WIDTH: Dp = WDSize.fieldMinWidth
    internal val SEGMENT_GAP: Dp = WDSpacing.s1
    internal val RADIUS: Dp = WDRadius.xs
    internal const val PROGRESS_ANIMATION_MILLIS: Int = 240
    internal const val COMPLETE_ANIMATION_MILLIS: Int = 300
    internal const val INDICATOR_CYCLE_MILLIS: Int = 1400
    internal const val INDICATOR_DELAY_MILLIS: Int = 1000
    internal val EASE_OUT_MILLIS: Int = WDComponent.progressEaseOutMillis
    internal val VALUE_ANIMATION_MILLIS: Int = WDMotion.durationBase
}

internal fun resolveProgressBarState(
    disabled: Boolean,
    loading: Boolean,
    pressed: Boolean,
    focused: Boolean,
    hovered: Boolean,
): String = when {
    disabled -> WDProgressBarStateOrder[0]
    loading -> WDProgressBarStateOrder[1]
    pressed -> WDProgressBarStateOrder[2]
    focused -> WDProgressBarStateOrder[3]
    hovered -> WDProgressBarStateOrder[4]
    else -> WDProgressBarStateOrder[5]
}

/** 纯 JVM 可断言的受控值/分段解析；value 优先，completed 钳制到 0..segments。 */
internal data class WDProgressBarProgress(
    internal val target: Float,
    internal val segments: Int = 0,
    internal val completed: Int = 0,
    internal val isSegmented: Boolean = false,
    internal val isIndeterminate: Boolean = false,
) {
    internal val isComplete: Boolean get() = !isIndeterminate && target >= FULL_PROGRESS

    internal companion object {
        private const val FULL_PROGRESS: Float = 1f
        private const val ZERO_PROGRESS: Float = 0f
        private const val MAX_SEGMENTS: Int = 15

        internal fun determinate(value: Float?): WDProgressBarProgress =
            if (value == null) indeterminate() else WDProgressBarProgress(coerce(value))

        internal fun segmented(segments: Int?, completed: Int?): WDProgressBarProgress {
            val count = (segments ?: 0).coerceIn(0, MAX_SEGMENTS)
            val done = (completed ?: 0).coerceIn(0, count)
            val target = if (count == 0) ZERO_PROGRESS else coerce(done.toFloat() / count.toFloat())
            return WDProgressBarProgress(
                target = target,
                segments = count,
                completed = done,
                isSegmented = true,
            )
        }

        internal fun indeterminate(): WDProgressBarProgress = WDProgressBarProgress(
            target = ZERO_PROGRESS,
            isIndeterminate = true,
        )

        /** 契约并集：value 与 segments/completed 互斥；确定态 value 优先。 */
        internal fun resolve(value: Float?, segments: Int?, completed: Int?): WDProgressBarProgress = when {
            value != null -> determinate(value)
            segments != null || completed != null -> segmented(segments, completed)
            else -> indeterminate()
        }

        private fun coerce(value: Float): Float = when {
            value.isNaN() || value <= ZERO_PROGRESS -> ZERO_PROGRESS
            value >= FULL_PROGRESS -> FULL_PROGRESS
            else -> value
        }
    }
}
