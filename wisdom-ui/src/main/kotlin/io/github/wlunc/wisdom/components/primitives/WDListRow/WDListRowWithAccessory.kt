package io.github.wlunc.wisdom.components.primitives.WDListRow

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import io.github.wlunc.wisdom.foundation.accessibility.WDSemantics
import io.github.wlunc.wisdom.foundation.accessibility.rememberWDHaptics
import io.github.wlunc.wisdom.foundation.generated.WDComponent
import io.github.wlunc.wisdom.foundation.generated.WDSize
import io.github.wlunc.wisdom.foundation.generated.WDSpacing
import io.github.wlunc.wisdom.foundation.generated.WDType
import io.github.wlunc.wisdom.foundation.layout.WDLayoutDensity
import io.github.wlunc.wisdom.foundation.layout.wdTouchTarget
import io.github.wlunc.wisdom.foundation.theme.WDTheme
import io.github.wlunc.wisdom.foundation.typography.toTextStyle

internal object WDListRowWithAccessoryGeometry {
    /**
     * 横排到纵排的实现断点 360dp (设计 18-A §6 只给 ViewThatFits 的「放不下就纵排」, 无设计值).
     * 令牌集没有布局断点键, 这里用间距阶梯拼出 360 = 7 x space.10 + space.7 (值不变);
     * 待令牌批次补布局断点键后, 在 t17 报告登记的位置替换为单一令牌.
     */
    internal val stackedBreakpoint: Dp = WDSpacing.s10 * 7f + WDSpacing.s7
}

/**
 * 带行尾 accessory 的列表行（18-A）。
 *
 * 与 WDListRow 的差异：文字区与 accessory 是两个独立语义节点；行点击只覆盖文字区，
 * 不覆盖 accessory；AX3 / 窄屏时纵排（文字在上、accessory 第二行）。
 * 外层不 mergeDescendants，避免把 selector 并进整行。
 */
@Composable
public fun WDListRowWithAccessory(
    title: String,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    onClick: (() -> Unit)? = null,
    selected: Boolean = false,
    leading: (@Composable () -> Unit)? = null,
    showsSeparator: Boolean = true,
    accessibilityLabel: String? = null,
    density: WDLayoutDensity? = null,
    accessory: @Composable () -> Unit,
) {
    val colors = WDTheme.colors
    val haptics = rememberWDHaptics()
    val label = accessibilityLabel ?: WDSemantics.join(WDSpacing.s3.value.toString(), title, subtitle.orEmpty())
    val rowHeight = if (subtitle == null) WDSize.touchTargetMin else WDSize.rowHeightComfortable
    val fontScale = LocalDensity.current.fontScale

    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(if (selected) colors.surfaceTint else colors.surfaceCardSolid),
    ) {
        BoxWithConstraints(modifier = Modifier.fillMaxWidth().heightIn(min = rowHeight)) {
            val stacked = maxWidth < WDListRowWithAccessoryGeometry.stackedBreakpoint ||
                fontScale >= WDComponent.layoutBreakFontScale
            if (stacked) {
                Column(
                    modifier = Modifier.fillMaxWidth().padding(WDSpacing.s5),
                ) {
                    TextArea(
                        title = title,
                        subtitle = subtitle,
                        leading = leading,
                        selected = selected,
                        label = label,
                        onClick = onClick,
                        haptics = haptics,
                        modifier = Modifier.fillMaxWidth(),
                    )
                    Spacer(modifier = Modifier.height(WDSpacing.s3))
                    Box(modifier = Modifier.fillMaxWidth()) { accessory() }
                }
            } else {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = WDSpacing.s5, vertical = WDSpacing.s3),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    TextArea(
                        title = title,
                        subtitle = subtitle,
                        leading = leading,
                        selected = selected,
                        label = label,
                        onClick = onClick,
                        haptics = haptics,
                        modifier = Modifier.weight(1f),
                    )
                    Spacer(modifier = Modifier.width(WDSpacing.s4))
                    Box { accessory() }
                }
            }
        }
        if (showsSeparator) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(WDSpacing.s1)
                    .background(colors.borderHairline)
                    .clearAndSetSemantics {},
            )
        }
    }
}

@Composable
private fun TextArea(
    title: String,
    subtitle: String?,
    leading: (@Composable () -> Unit)?,
    selected: Boolean,
    label: String,
    onClick: (() -> Unit)?,
    haptics: io.github.wlunc.wisdom.foundation.accessibility.WDHaptics,
    modifier: Modifier,
) {
    val interactionSource = remember { MutableInteractionSource() }
    val clickModifier = if (onClick != null) {
        Modifier.clickable(
            interactionSource = interactionSource,
            indication = null,
            role = Role.Button,
        ) { haptics.press(); onClick() }
    } else {
        Modifier
    }
    Row(
        modifier = modifier
            .wdTouchTarget()
            .then(clickModifier)
            .semantics(mergeDescendants = true) {
                this.selected = selected
                contentDescription = label
            },
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (leading != null) {
            leading()
            Spacer(modifier = Modifier.width(WDSpacing.s3))
        }
        Column(modifier = Modifier.weight(1f)) {
            BasicText(
                text = title,
                style = WDType.subheadline.toTextStyle().copy(color = WDTheme.colors.textPrimary),
                maxLines = 1,
            )
            if (subtitle != null) {
                BasicText(
                    text = subtitle,
                    style = WDType.caption1.toTextStyle().copy(color = WDTheme.colors.textSecondary),
                    maxLines = 1,
                )
            }
        }
    }
}
