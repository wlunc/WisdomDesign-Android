package io.github.wlunc.wisdom.components.primitives.WDSlider

import androidx.compose.ui.unit.Dp
import io.github.wlunc.wisdom.foundation.generated.WDSize
import io.github.wlunc.wisdom.foundation.generated.WDSpacing
import kotlin.math.roundToInt

/** 可 JVM 单测的几何与步进逻辑：Float 载体（F 登记），步进步长可空。 */
internal object WDSliderGeometry {
    /** 轨道高度与手柄直径都来自令牌，禁止裸 dp。 */
    internal const val TRACK_UNITS: Int = 2
    internal fun trackHeight(): Dp = WDSpacing.s1 * TRACK_UNITS
    internal val ThumbDiameter: Dp = WDSize.controlSm

    /** 把任意 value 钳制到 bounds 并按 step 量化；step == null 表示连续档。 */
    internal fun quantize(value: Float, bounds: ClosedFloatingPointRange<Float>, step: Float?): Float {
        val clamped = value.coerceIn(bounds)
        if (step == null || step <= 0f) return clamped
        val steps = ((clamped - bounds.start) / step).roundToInt()
        return (bounds.start + steps * step).coerceIn(bounds)
    }

    /** 位置（px）→ 值；rtl = true 时左右翻转。 */
    internal fun valueFromPosition(
        position: Float,
        width: Float,
        bounds: ClosedFloatingPointRange<Float>,
        step: Float?,
        rtl: Boolean = false,
    ): Float {
        if (width <= 0f) return bounds.start
        val fraction = (position / width).coerceIn(0f, 1f)
        val effective = if (rtl) 1f - fraction else fraction
        val raw = bounds.start + (bounds.endInclusive - bounds.start) * effective
        return quantize(raw, bounds, step)
    }

    /** 值 → 0..1 进度（供轨道绘制与 progressSemantics）。 */
    internal fun progress(value: Float, bounds: ClosedFloatingPointRange<Float>): Float {
        val span = bounds.endInclusive - bounds.start
        return if (span <= 0f) 0f else ((value - bounds.start) / span).coerceIn(0f, 1f)
    }
}
