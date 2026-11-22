package io.github.wlunc.wisdom.components.composites.WDSegmentedControl

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import io.github.wlunc.wisdom.foundation.accessibility.rememberWDHaptics
import io.github.wlunc.wisdom.foundation.generated.WDMotion
import io.github.wlunc.wisdom.foundation.generated.WDRadius
import io.github.wlunc.wisdom.foundation.generated.WDSize
import io.github.wlunc.wisdom.foundation.generated.WDSpacing
import io.github.wlunc.wisdom.foundation.generated.WDType
import io.github.wlunc.wisdom.foundation.theme.WDTheme
import io.github.wlunc.wisdom.foundation.typography.toTextStyle

/** 分段控件外形：M5 冻结 §2.7（glass / solid，默认 Solid）。 */
public enum class WDSegmentedControlStyle { Glass, Solid }

/** 段数据：ID 为 String，文案由调用方给（L-B）。 */
public data class WDSegmentedControlItem(
    public val id: String,
    public val label: String,
)

/** 可 JVM 单测的纯几何：容器 38 / 段最小 56 / 2–5 段。 */
internal object WDSegmentedControlGeometry {
    internal const val MIN_SEGMENTS: Int = 2
    internal const val MAX_SEGMENTS: Int = 5
    internal const val MIN_SEGMENT_WIDTH_DP: Int = 56
    internal const val CONTAINER_HEIGHT_DP: Int = 38

    internal fun isValidCount(count: Int): Boolean = count in MIN_SEGMENTS..MAX_SEGMENTS

    internal fun selectedIndex(selection: String?, items: List<WDSegmentedControlItem>): Int? =
        items.indexOfFirst { it.id == selection }.takeIf { it >= 0 }

    internal fun shouldCallback(itemId: String, selection: String?): Boolean = itemId != selection
}

/**
 * 分段控件（冻结签名 §2.7）：受控值 selection；重复选择不回调。
 * 指示块位置用弹簧动画；glass 档只取语义色 surfaceGlassStrong，不自选档位。
 */
@Composable
public fun WDSegmentedControl(
    items: List<WDSegmentedControlItem>,
    selection: String?,
    onSelectionChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    style: WDSegmentedControlStyle = WDSegmentedControlStyle.Solid,
) {
    if (items.isEmpty()) return
    val count = items.size
    check(count in WDSegmentedControlGeometry.MIN_SEGMENTS..WDSegmentedControlGeometry.MAX_SEGMENTS) {
        "WDSegmentedControl requires 2..5 segments"
    }
    val colors = WDTheme.colors
    val haptics = rememberWDHaptics()
    val activeIndex = WDSegmentedControlGeometry.selectedIndex(selection, items)
    val indicatorX by animateFloatAsState(
        targetValue = (activeIndex?.coerceAtLeast(0) ?: 0).toFloat(),
        animationSpec = WDMotion.springSnappy,
    )
    val containerShape = RoundedCornerShape(WDRadius.md)
    val background = if (style == WDSegmentedControlStyle.Glass) colors.surfaceGlassStrong else colors.fillField
    Row(
        modifier = modifier
            .height(WDSize.touchTargetMin - WDSpacing.s5)
            .fillMaxWidth()
            .clip(containerShape)
            .background(background)
            .padding(WDSpacing.s1)
            .semantics(mergeDescendants = true) {},
    ) {
        items.forEachIndexed { index, item ->
            val selected = item.id == selection
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .widthIn(min = WDSize.touchTargetMin)
                    .clip(RoundedCornerShape(WDRadius.sm))
                    .then(
                        if (selected || (activeIndex == null && index == indicatorX.toInt())) {
                            Modifier.drawBehind {
                                drawRoundRect(
                                    color = colors.surfaceCardSolid,
                                    cornerRadius = CornerRadius(WDRadius.sm.toPx()),
                                )
                            }
                        } else Modifier,
                    )
                    .clickable(role = Role.Tab) {
                        haptics.press()
                        if (WDSegmentedControlGeometry.shouldCallback(item.id, selection)) onSelectionChange(item.id)
                    }
                    .semantics { this.selected = selected },
                contentAlignment = Alignment.Center,
            ) {
                BasicText(
                    text = item.label,
                    style = WDType.subheadline.toTextStyle().copy(
                        color = if (selected) colors.textPrimary else colors.textSecondary,
                        textAlign = TextAlign.Center,
                    ),
                    maxLines = Int.MAX_VALUE,
                )
            }
        }
    }
}
