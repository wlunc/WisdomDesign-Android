package io.github.wlunc.wisdom.components.primitives.WDRadio

import androidx.compose.ui.unit.Dp
import io.github.wlunc.wisdom.foundation.generated.WDSize
import io.github.wlunc.wisdom.foundation.generated.WDSpacing

/** 可 JVM 单测的几何：外圆直径全部走令牌组合（标准 26dp / 紧凑 22dp；内点比例固定）。 */
internal object WDRadioGeometry {
    internal const val INNER_RATIO: Float = 0.5f

    internal fun outerDiameter(size: WDRadioSize): Dp = when (size) {
        WDRadioSize.Standard -> WDSize.checkbox
        WDRadioSize.Compact -> WDSize.checkbox - WDSpacing.s2
    }

    internal fun innerDiameter(size: WDRadioSize): Dp = outerDiameter(size) * INNER_RATIO

    /** 单选不可取消：点已选项不回调。 */
    internal fun shouldSelect(current: String?, tappedId: String): Boolean = current != tappedId

    /** 空数组断言（debug）：选项列表为空时不应尝试选中任何项。 */
    internal fun firstId(options: List<WDRadioOption>): String? = options.firstOrNull()?.id
}
