package io.github.wlunc.wisdom.components.composites.WDStatusSelector

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import io.github.wlunc.wisdom.components.primitives.WDIcon
import io.github.wlunc.wisdom.foundation.accessibility.WDSemantics
import io.github.wlunc.wisdom.foundation.accessibility.rememberWDHaptics
import io.github.wlunc.wisdom.foundation.generated.WDSize
import io.github.wlunc.wisdom.foundation.generated.WDSpacing
import io.github.wlunc.wisdom.foundation.generated.WDType
import io.github.wlunc.wisdom.foundation.theme.WDTheme
import io.github.wlunc.wisdom.foundation.typography.toTextStyle

internal object WDStatusSelectorGeometry {
    /** 设计 38 §3: 容器视觉高 32 (size.control.sm). */
    internal val containerHeight: Dp = WDSize.controlSm

    /**
     * 容器内边距 3 (设计 38 §3). 令牌阶梯没有 3 (space.1=2, space.2=4, space.3=8),
     * 用 space.1 与 space.2 的中点表达, 值 = 3dp 不变.
     */
    internal val containerInset: Dp = (WDSpacing.s1 + WDSpacing.s2) / 2f

    /** 选中段高 26 = 容器 32 减去上下内边距各 3 (设计 38 §3). */
    internal val pillHeight: Dp = containerHeight - containerInset * 2f

    /** 单段最小宽 56 (设计 38 §3) = 触控下限 48 + space.3 呼吸. */
    internal val minSegmentWidth: Dp = WDSize.touchTargetMin + WDSpacing.s3
}

/**
 * 状态选择器（38）。选中即写、点已选不重复；不做拖动、不做滑动指示块。
 *
 * 视觉 32（WDSize.controlSm）居中，热区 48（WDSize.touchTargetMin）；选中段
 * status-soft 底 + status 图标 + text.on-soft 文字。组标签必填；位置措辞由调用方注入。
 */
@Composable
public fun WDStatusSelector(
    options: List<WDStatusOption>,
    selection: String,
    onSelectionChange: (String) -> Unit,
    label: String,
    modifier: Modifier = Modifier,
    positionText: ((Int, Int) -> String)? = null,
    positionSeparator: String = "",
) {
    require(options.size in 2..4) { "WDStatusSelector requires 2..4 options" }
    val colors = WDTheme.colors
    val haptics = rememberWDHaptics()

    Box(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = WDSize.touchTargetMin),
        contentAlignment = Alignment.Center,
    ) {
        // 视觉容器：32 高；外层热区 48，不改变视觉高度。
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(WDStatusSelectorGeometry.containerHeight)
                .clip(CircleShape)
                .background(colors.fillField)
                .padding(horizontal = WDStatusSelectorGeometry.containerInset),
        ) {}

        // 触控层：48 高，每段独立 selectable。
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(WDSize.touchTargetMin)
                .selectableGroup()
                .semantics { contentDescription = label },
        ) {
            options.forEachIndexed { index, option ->
                val selected = option.id == selection
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .widthIn(min = WDStatusSelectorGeometry.minSegmentWidth)
                        .selectable(
                            selected = selected,
                            role = Role.RadioButton,
                            onClick = {
                                if (option.id != selection) {
                                    haptics.toggle()
                                    onSelectionChange(option.id)
                                }
                            },
                        ),
                    contentAlignment = Alignment.Center,
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(WDStatusSelectorGeometry.pillHeight)
                            .clip(CircleShape)
                            .background(if (selected) softFill(option.tone) else Color.Transparent)
                            .padding(horizontal = WDSpacing.s1),
                        horizontalArrangement = Arrangement.spacedBy(WDSpacing.s2),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        WDIcon(
                            icon = option.icon,
                            tint = if (selected) toneColor(option.tone) else colors.textTertiary,
                            size = WDSize.iconSm,
                        )
                        BasicText(
                            text = positionLabel(option, index, options.size, positionText, positionSeparator),
                            style = WDType.footnote.toTextStyle().copy(
                                color = if (selected) colors.textOnSoft else colors.textSecondary,
                                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                            ),
                            maxLines = 1,
                        )
                    }
                }
            }
        }
    }
}

private fun positionLabel(
    option: WDStatusOption,
    index: Int,
    count: Int,
    positionText: ((Int, Int) -> String)?,
    separator: String,
): String = positionText?.let {
    WDSemantics.positional(option.label, it(index + 1, count), separator)
} ?: option.label

@Composable
private fun softFill(tone: WDStatusTone): Color {
    val colors = WDTheme.colors
    return when (tone) {
        WDStatusTone.Success -> colors.statusSoftSuccess
        WDStatusTone.Warning -> colors.statusSoftWarning
        WDStatusTone.Danger -> colors.statusSoftDanger
    }
}

@Composable
private fun toneColor(tone: WDStatusTone): Color {
    val colors = WDTheme.colors
    return when (tone) {
        WDStatusTone.Success -> colors.statusSuccess
        WDStatusTone.Warning -> colors.statusWarning
        WDStatusTone.Danger -> colors.statusDanger
    }
}
