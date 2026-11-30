package io.github.wlunc.wisdom.components.primitives.WDCard

import androidx.compose.ui.unit.Dp
import io.github.wlunc.wisdom.foundation.generated.WDSpacing
import io.github.wlunc.wisdom.foundation.layout.WDLayoutMetrics
import io.github.wlunc.wisdom.foundation.layout.WDWidthClass

/**
 * 卡片列数（P3 横版；**内部**，不进 38 组件公开 API，对齐 iOS `WDCardColumns`）。
 *
 * 规则（design Android 矩阵 WDCard 行）：**列宽由容器宽计算，不硬编码列数**——
 * widthClass ≥ regular 且每列 ≥ 300 时才两列；阈值 = 2 × 300 + 栅格间距（space.4 = 12）。
 *
 * 宿主按 [count] 建列；WDCard 自身仍只读 `content.maxWidth` 限宽。
 */
internal object WDCardColumns {
    /** 每列最小宽 300（design Android 矩阵：regular+ 且每列 ≥ 300 才两列）。 */
    internal const val MIN_COLUMN_WIDTH: Float = 300f

    /** 栅格间距 = space.4（12dp）。 */
    internal val spacing: Dp get() = WDSpacing.s4

    /** 容器度量 → 列数（1 或 2）。 */
    internal fun count(metrics: WDLayoutMetrics): Int {
        if (metrics.widthClass == WDWidthClass.Compact) return 1
        val required = MIN_COLUMN_WIDTH * 2f + spacing.value
        return if (metrics.containerWidth.value >= required) 2 else 1
    }
}
