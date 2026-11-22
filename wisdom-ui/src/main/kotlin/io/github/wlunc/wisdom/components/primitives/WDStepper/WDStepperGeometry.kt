package io.github.wlunc.wisdom.components.primitives.WDStepper

import io.github.wlunc.wisdom.foundation.generated.WDSize

/** 可 JVM 单测的步进逻辑与几何（所有尺寸来自令牌）。 */
internal object WDStepperGeometry {
    /** 按钮边长：standard 用 controlMd(44)，compact 用 controlSm(32)。 */
    internal fun buttonSize(size: WDStepperSize): androidx.compose.ui.unit.Dp = when (size) {
        WDStepperSize.Standard -> WDSize.controlMd
        WDStepperSize.Compact -> WDSize.controlSm
    }

    /** 单步递增：到上界不再前进（边界禁用对应键，调用方据此设 enabled）。 */
    internal fun increment(value: Int, bounds: ClosedRange<Int>, step: Int): Int =
        (value + step).coerceAtMost(bounds.endInclusive)

    internal fun decrement(value: Int, bounds: ClosedRange<Int>, step: Int): Int =
        (value - step).coerceAtLeast(bounds.start)

    internal fun canIncrement(value: Int, bounds: ClosedRange<Int>, step: Int): Boolean =
        value < bounds.endInclusive && step > 0

    internal fun canDecrement(value: Int, bounds: ClosedRange<Int>, step: Int): Boolean =
        value > bounds.start && step > 0

    /** 展示文案：unit 为空时只有数字；非空时用空格连接（分隔符为调用方给的 unit 自带语义）。 */
    internal fun displayText(value: Int, unit: String?): String =
        if (unit.isNullOrEmpty()) value.toString() else "$value $unit"
}
