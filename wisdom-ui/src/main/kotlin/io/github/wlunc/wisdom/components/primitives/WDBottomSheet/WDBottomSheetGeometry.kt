package io.github.wlunc.wisdom.components.primitives.WDBottomSheet

import androidx.compose.ui.unit.Dp
import io.github.wlunc.wisdom.foundation.generated.WDSize
import io.github.wlunc.wisdom.foundation.layout.WDLayoutMetrics
import io.github.wlunc.wisdom.foundation.layout.WDWidthClass
import io.github.wlunc.wisdom.foundation.layout.isMeasured

/** 冻结几何与 detent 解析（纯 JVM 可断言，全部来自生成令牌）。 */
public object WDBottomSheetGeometry {
    public val maxWidth: Dp get() = WDSize.sheetMaxWidth
    public val cornerRadius: Dp get() = WDSize.sheetCornerRadius
    public val handleWidth: Dp get() = WDSize.sheetHandleWidth
    public val handleHeight: Dp get() = WDSize.sheetHandleHeight
    public val handleTopOffset: Dp get() = WDSize.sheetHandleTopOffset

    public fun fraction(detent: WDBottomSheetDetent): Float = detent.fraction

    /** initialDetent 不在 detents 集合时回落到集合内第一个可展示档。 */
    public fun resolveInitial(detents: WDBottomSheetDetents, initialDetent: WDBottomSheetDetent): WDBottomSheetDetent =
        if (detents.contains(initialDetent)) initialDetent else detents.available.first()

    /** 高度比例钳制；Half=0.5 / Large=0.92 由 detent 携带。 */
    public fun clampedFraction(detent: WDBottomSheetDetent): Float =
        detent.fraction.coerceIn(WDBottomSheetDetent.Half.fraction, WDBottomSheetDetent.Large.fraction)
}

/**
 * 横版底部面板几何（P3，内部；对齐 iOS `WDBottomSheetMetrics`，不进公开 API）。
 *
 * Compact：贴底全宽；Regular / Expanded：居中卡片，上限 `sheet.maxWidth`（480）。
 * 未注入适配层（[isMeasured] = false）返回 null ⇒ 组件走旧 1.1 路径，像素不变。
 */
internal object WDBottomSheetMetrics {
    internal fun panelWidth(containerWidth: Dp, metrics: WDLayoutMetrics): Dp? {
        if (!metrics.isMeasured) return null
        val cap = if (metrics.widthClass == WDWidthClass.Compact) containerWidth else metrics.sheetMaxWidth
        return minOf(containerWidth, cap)
    }
}
