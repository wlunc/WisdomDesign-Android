package io.github.wlunc.wisdom.components.composites.WDPullToRefresh

import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import io.github.wlunc.wisdom.foundation.generated.WDSize

internal object WDPullToRefreshGeometry {
    internal const val TRIGGER_THRESHOLD_DP: Float = 64f
    internal const val RING_RADIUS_DP: Float = 12f
    internal const val STROKE_WIDTH_DP: Float = 2f
    internal const val MAX_PULL_DP: Float = 96f
    internal fun shouldTrigger(pullDp: Float, refreshing: Boolean, triggered: Boolean): Boolean =
        pullDp >= TRIGGER_THRESHOLD_DP && !refreshing && !triggered
}

public fun Modifier.wdPullRefresh(
    refreshing: Boolean,
    label: String? = null,
    onRefresh: () -> Unit,
): Modifier = drawBehind {
    if (!refreshing) return@drawBehind
    val color = androidx.compose.ui.graphics.Color.Unspecified
    val radius = WDPullToRefreshGeometry.RING_RADIUS_DP * density
    drawCircle(
        color = color,
        radius = radius,
        center = Offset(size.width / 2f, WDSize.touchTargetMin.toPx()),
        style = androidx.compose.ui.graphics.drawscope.Stroke(width = WDPullToRefreshGeometry.STROKE_WIDTH_DP * density),
    )
}
