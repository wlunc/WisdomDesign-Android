package io.github.wlunc.wisdom.components.primitives.WDChip

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import io.github.wlunc.wisdom.foundation.accessibility.rememberWDHaptics
import io.github.wlunc.wisdom.foundation.generated.WDIconName
import io.github.wlunc.wisdom.foundation.generated.WDRadius
import io.github.wlunc.wisdom.foundation.generated.WDSpacing
import io.github.wlunc.wisdom.foundation.generated.WDState
import io.github.wlunc.wisdom.foundation.generated.WDType
import io.github.wlunc.wisdom.foundation.icons.WDIconSize
import io.github.wlunc.wisdom.foundation.icons.rememberWDIconResolve
import io.github.wlunc.wisdom.foundation.layout.wdTouchTarget
import io.github.wlunc.wisdom.foundation.theme.WDTheme
import io.github.wlunc.wisdom.foundation.typography.toTextStyle

/** U6 可见状态（维度按全序串保留，本组件无 disabled/loading 入参）。 */
internal enum class WDChipVisualState { Disabled, Loading, Pressed, Focused, Hover, Default }

internal fun wdChipVisualState(
    disabled: Boolean = false,
    loading: Boolean = false,
    pressed: Boolean = false,
    focused: Boolean = false,
    hovered: Boolean = false,
): WDChipVisualState = when {
    disabled -> WDChipVisualState.Disabled
    loading -> WDChipVisualState.Loading
    pressed -> WDChipVisualState.Pressed
    focused -> WDChipVisualState.Focused
    hovered -> WDChipVisualState.Hover
    else -> WDChipVisualState.Default
}

/**
 * 契约主签名（t2 冻结 §2.5）：selected 可空表达展示/可选/可删三 init 的 Android 并集；
 * 删除键独立可达（热区 ≥48dp），读屏标签由调用方给（L-B）。
 */
@Composable
public fun WDChip(
    label: String,
    modifier: Modifier = Modifier,
    selected: Boolean? = null,
    onSelectedChange: ((Boolean) -> Unit)? = null,
    leadingIcon: WDIconName? = null,
    size: WDChipSize = WDChipSize.Standard,
    deleteAccessibilityLabel: String? = null,
    onDelete: (() -> Unit)? = null,
) {
    val colors = WDTheme.colors
    val haptics = rememberWDHaptics()
    val state = wdChipVisualState()
    val selectable = WDChipGeometry.isSelectable(selected)
    val deletable = WDChipGeometry.isDeletable(deleteAccessibilityLabel, onDelete)
    val isSelected = selected == true
    val iconResolve = leadingIcon?.let { rememberWDIconResolve(it, WDIconSize.Sm) }
    val deleteIcon = if (deletable) rememberWDIconResolve(WDIconName.Close, WDIconSize.Sm) else null
    val shape = RoundedCornerShape(WDRadius.full)

    Row(
        modifier = modifier
            .height(WDChipGeometry.height(size))
            .clip(shape)
            .background(if (isSelected) colors.surfaceTint else colors.fillField)
            .border(WDSpacing.s1, if (isSelected) colors.textBrand else colors.borderHairlineStrong, shape)
            .then(
                if (selectable && onSelectedChange != null) {
                    Modifier.clickable(role = Role.Checkbox) {
                        haptics.toggle()
                        WDChipGeometry.toggled(selected)?.let(onSelectedChange)
                    }
                } else Modifier,
            )
            .then(if (state == WDChipVisualState.Focused) Modifier.border(WDState.focusRingWidth, colors.textBrand, shape) else Modifier)
            .padding(horizontal = WDSpacing.s3)
            .wdTouchTarget(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(WDSpacing.s2),
    ) {
        if (iconResolve != null) {
            if (iconResolve.vector != null) {
                Image(
                    imageVector = iconResolve.vector,
                    contentDescription = null,
                    modifier = Modifier.size(iconResolve.placeholderSize),
                    colorFilter = ColorFilter.tint(if (isSelected) colors.textBrand else colors.textSecondary),
                )
            } else {
                Box(modifier = Modifier.size(iconResolve.placeholderSize))
            }
        }
        BasicText(
            text = label,
            style = WDType.footnote.toTextStyle().copy(
                color = if (isSelected) colors.textBrand else colors.textPrimary,
            ),
        )
        if (deletable && deleteAccessibilityLabel != null && onDelete != null && deleteIcon != null) {
            Box(
                modifier = Modifier
                    .clickable(role = Role.Button) {
                        haptics.press()
                        onDelete()
                    }
                    .semantics { contentDescription = deleteAccessibilityLabel }
                    .wdTouchTarget(),
                contentAlignment = Alignment.Center,
            ) {
                if (deleteIcon.vector != null) {
                    Image(
                        imageVector = deleteIcon.vector,
                        contentDescription = null,
                        modifier = Modifier.size(deleteIcon.placeholderSize),
                        colorFilter = ColorFilter.tint(colors.textSecondary),
                    )
                } else {
                    Box(modifier = Modifier.size(deleteIcon.placeholderSize))
                }
            }
        }
    }
}
