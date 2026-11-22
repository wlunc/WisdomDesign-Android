package io.github.wlunc.wisdom.components.primitives.WDBottomSheet

import androidx.compose.ui.unit.Dp
import io.github.wlunc.wisdom.foundation.generated.WDSize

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
