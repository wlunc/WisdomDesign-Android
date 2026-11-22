package io.github.wlunc.wisdom.components.primitives.WDSkeleton

import androidx.compose.ui.unit.Dp
import io.github.wlunc.wisdom.foundation.generated.WDComponent
import io.github.wlunc.wisdom.foundation.generated.WDMotion
import io.github.wlunc.wisdom.foundation.generated.WDRadius
import io.github.wlunc.wisdom.foundation.generated.WDSize
import io.github.wlunc.wisdom.foundation.generated.WDSpacing

/** 效果配额 ④：骨架微光同屏上限 6；第 7 个起走静态灰块。 */
public const val WDSkeletonShimmerQuota: Int = 6

/** U6 状态全序：disabled > loading > pressed > focused > hover > default。 */
internal val WDSkeletonStateOrder: List<String> = listOf(
    "Disabled", "Loading", "Pressed", "Focused", "Hover", "Default",
)

/** 设计 13：全部形状/间距/圆角由生成令牌表达；lineCount 是契约真源键。 */
internal object WDSkeletonGeometry {
    internal val TEXT_LINE_HEIGHT: Dp = WDSize.iconSm - WDSpacing.s2
    internal val TEXT_LINE_GAP: Dp = WDSpacing.s3
    internal val TEXT_LINE_WIDTH: Dp = WDSize.fieldMinWidth
    internal val LIST_ROW_HEIGHT: Dp = WDSize.rowHeightCompact
    internal val LIST_AVATAR_SIZE: Dp = WDSize.avatarSm
    internal val CARD_HEIGHT: Dp = WDSize.rowHeightComfortable + WDSize.avatarXxl
    internal val CARD_LINE_HEIGHT: Dp = WDSize.iconSm - WDSpacing.s2
    internal val CARD_BLOCK_HEIGHT: Dp = WDSize.fieldHeight
    internal val CARD_PADDING: Dp = WDSpacing.s5
    internal val ITEM_GAP: Dp = WDSpacing.s3
    internal val RADIUS: Dp = WDRadius.sm
    internal const val DEFAULT_LINE_COUNT: Int = 3
    internal const val MAX_LINE_COUNT: Int = 6
    internal val SHIMMER_MILLIS: Int = WDComponent.skeletonShimmerMillis
    internal val REDUCED_MILLIS: Int = WDMotion.durationReduced
}

internal data class WDSkeletonModel(
    internal val variant: WDSkeletonVariant,
    internal val requestedLineCount: Int,
    internal val lineCount: Int = requestedLineCount.coerceIn(1, WDSkeletonGeometry.MAX_LINE_COUNT),
) {
    internal val blockCount: Int get() = when (variant) {
        WDSkeletonVariant.Text -> lineCount
        WDSkeletonVariant.List -> lineCount
        WDSkeletonVariant.Card -> lineCount + 2
    }
}

/** 内部配额判定纯函数：第 quota+1 个实例或减弱动效 → 静态灰块。 */
internal fun skeletonShimmerEnabled(instanceOrdinal: Int, allowAmbientAnimation: Boolean): Boolean =
    allowAmbientAnimation && instanceOrdinal < WDSkeletonShimmerQuota

internal fun resolveSkeletonState(
    disabled: Boolean,
    loading: Boolean,
    pressed: Boolean,
    focused: Boolean,
    hovered: Boolean,
): String = when {
    disabled -> WDSkeletonStateOrder[0]
    loading -> WDSkeletonStateOrder[1]
    pressed -> WDSkeletonStateOrder[2]
    focused -> WDSkeletonStateOrder[3]
    hovered -> WDSkeletonStateOrder[4]
    else -> WDSkeletonStateOrder[5]
}
