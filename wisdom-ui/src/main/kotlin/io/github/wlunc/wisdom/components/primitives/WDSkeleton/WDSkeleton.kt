package io.github.wlunc.wisdom.components.primitives.WDSkeleton

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import io.github.wlunc.wisdom.foundation.generated.WDSpacing
import io.github.wlunc.wisdom.foundation.theme.WDTheme
import io.github.wlunc.wisdom.foundation.theme.rememberWDEffectsBudget

/** 设计 13 / M4 效果配额 ④：text/list/card 三变体，微光同屏 <=6。 */
@Composable
public fun WDSkeleton(
    modifier: Modifier = Modifier,
    variant: WDSkeletonVariant = WDSkeletonVariant.Text,
    lineCount: Int = WDSkeletonGeometry.DEFAULT_LINE_COUNT,
    accessibilityLabel: String? = null,
) {
    val budget = rememberWDEffectsBudget()
    val shimmer = skeletonShimmerEnabled(0, budget.allowAmbientAnimation)
    val model = WDSkeletonModel(variant, lineCount)
    val shape = RoundedCornerShape(WDSkeletonGeometry.RADIUS)
    val blockColor = WDTheme.colors.surfaceCardSunken
    val highlightColor = WDTheme.colors.surfaceTint
    val label = accessibilityLabel
    val semanticsModifier = if (label == null) {
        Modifier.clearAndSetSemantics {}
    } else {
        Modifier.semantics(mergeDescendants = true) { contentDescription = label }
    }
    val shimmerModifier = Modifier.skeletonShimmer(
        enabled = shimmer,
        blockColor = blockColor,
        highlightColor = highlightColor,
        durationMillis = WDSkeletonGeometry.SHIMMER_MILLIS,
    )
    val block: @Composable (Modifier) -> Unit = { blockModifier ->
        Box(modifier = blockModifier.clip(shape).background(blockColor).then(shimmerModifier))
    }
    Box(modifier = modifier.then(semanticsModifier)) {
        when (variant) {
            WDSkeletonVariant.Text -> TextSkeleton(model.lineCount, block)
            WDSkeletonVariant.List -> ListSkeleton(model.lineCount, block)
            WDSkeletonVariant.Card -> CardSkeleton(block)
        }
    }
}

@Composable
private fun TextSkeleton(lineCount: Int, block: @Composable (Modifier) -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(WDSkeletonGeometry.ITEM_GAP)) {
        repeat(lineCount) { index ->
            block(Modifier.fillMaxWidth(if (index % 2 == 0) 1f else 0.7f).height(WDSkeletonGeometry.TEXT_LINE_HEIGHT))
        }
    }
}

@Composable
private fun ListSkeleton(lineCount: Int, block: @Composable (Modifier) -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(WDSkeletonGeometry.ITEM_GAP)) {
        repeat(lineCount) {
            Row(
                modifier = Modifier.fillMaxWidth().height(WDSkeletonGeometry.LIST_ROW_HEIGHT),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                block(Modifier.size(WDSkeletonGeometry.LIST_AVATAR_SIZE))
                Column(
                    modifier = Modifier.padding(start = WDSpacing.s3),
                    verticalArrangement = Arrangement.spacedBy(WDSpacing.s1),
                ) {
                    block(Modifier.fillMaxWidth(0.8f).height(WDSkeletonGeometry.CARD_LINE_HEIGHT))
                    block(Modifier.fillMaxWidth(0.6f).height(WDSkeletonGeometry.CARD_LINE_HEIGHT))
                }
            }
        }
    }
}

@Composable
private fun CardSkeleton(block: @Composable (Modifier) -> Unit) {
    Column(
        modifier = Modifier.fillMaxWidth().height(WDSkeletonGeometry.CARD_HEIGHT).padding(WDSkeletonGeometry.CARD_PADDING),
        verticalArrangement = Arrangement.spacedBy(WDSkeletonGeometry.ITEM_GAP),
    ) {
        block(Modifier.fillMaxWidth().height(WDSkeletonGeometry.CARD_LINE_HEIGHT))
        block(Modifier.fillMaxWidth().height(WDSkeletonGeometry.CARD_LINE_HEIGHT))
        block(Modifier.fillMaxWidth().height(WDSkeletonGeometry.CARD_BLOCK_HEIGHT))
    }
}

private fun Modifier.skeletonShimmer(
    enabled: Boolean,
    blockColor: Color,
    highlightColor: Color,
    durationMillis: Int,
): Modifier = composed {
    if (!enabled) return@composed this
    val transition = rememberInfiniteTransition(label = "wdSkeletonShimmer")
    val progress by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = durationMillis.coerceAtLeast(0), easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "wdSkeletonShimmerProgress",
    )
    drawBehind {
        val width = size.width
        val center = width * progress
        drawRect(
            brush = Brush.linearGradient(
                colors = listOf(blockColor, highlightColor, blockColor),
                start = Offset(center - width, 0f),
                end = Offset(center + width, size.height),
            ),
        )
    }
}