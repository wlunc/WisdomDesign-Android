package io.github.wlunc.wisdom.components.primitives.WDRadio

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import io.github.wlunc.wisdom.foundation.accessibility.WDSemantics
import io.github.wlunc.wisdom.foundation.accessibility.rememberWDHaptics
import io.github.wlunc.wisdom.foundation.generated.WDComponent
import io.github.wlunc.wisdom.foundation.generated.WDState
import io.github.wlunc.wisdom.foundation.generated.WDType
import io.github.wlunc.wisdom.foundation.generated.WDSpacing
import io.github.wlunc.wisdom.foundation.layout.wdTouchTarget
import io.github.wlunc.wisdom.foundation.theme.WDTheme
import io.github.wlunc.wisdom.foundation.typography.toTextStyle

/** U6 可见状态（无 disabled/loading 入参，维度仍按全序串保留）。 */
internal enum class WDRadioVisualState { Disabled, Loading, Pressed, Focused, Hover, Default }

internal fun wdRadioVisualState(
    disabled: Boolean = false,
    loading: Boolean = false,
    pressed: Boolean = false,
    focused: Boolean = false,
    hovered: Boolean = false,
): WDRadioVisualState = when {
    disabled -> WDRadioVisualState.Disabled
    loading -> WDRadioVisualState.Loading
    pressed -> WDRadioVisualState.Pressed
    focused -> WDRadioVisualState.Focused
    hovered -> WDRadioVisualState.Hover
    else -> WDRadioVisualState.Default
}

/** 组标签 + 选项列表的单选；契约主签名（t2 冻结 §2.2）：selection 可空表达未选中初始态。 */
@Composable
public fun WDRadio(
    selection: String?,
    onSelectionChange: (String) -> Unit,
    label: String,
    options: List<WDRadioOption>,
    modifier: Modifier = Modifier,
    size: WDRadioSize = WDRadioSize.Standard,
) {
    val colors = WDTheme.colors
    val haptics = rememberWDHaptics()
    val state = wdRadioVisualState()
    val diameter = WDRadioGeometry.outerDiameter(size)

    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(WDSpacing.s2)) {
        BasicText(
            text = label,
            style = WDType.subheadline.toTextStyle().copy(
                color = if (state == WDRadioVisualState.Disabled) colors.textDisabled else colors.textPrimary,
            ),
        )
        options.forEach { option ->
            val selected = selection == option.id
            Row(
                modifier = Modifier
                    .clickable(role = Role.RadioButton) {
                        // 单选不可取消：点已选项不回调。
                        if (WDRadioGeometry.shouldSelect(selection, option.id)) {
                            haptics.toggle()
                            onSelectionChange(option.id)
                        }
                    }
                    .then(
                        if (option.detail != null) {
                            Modifier.semantics {
                                stateDescription = WDSemantics.join(WDSpacing.s3.value.toString(), option.label, option.detail)
                            }
                        } else Modifier,
                    )
                    .wdTouchTarget(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(WDSpacing.s3),
            ) {
                Box(
                    modifier = Modifier
                        .size(diameter)
                        .clip(CircleShape)
                        .background(if (selected) colors.textBrand else Color.Transparent)
                        .border(WDSpacing.s1, if (selected) colors.textBrand else colors.borderHairlineStrong, CircleShape)
                        .then(
                            if (state == WDRadioVisualState.Focused) {
                                Modifier.border(WDState.focusRingWidth, colors.textBrand, CircleShape)
                            } else Modifier,
                        )
                        .scale(if (state == WDRadioVisualState.Pressed) WDComponent.pressScale else 1f),
                    contentAlignment = Alignment.Center,
                ) {
                    if (selected) {
                        Box(
                            modifier = Modifier
                                .size(WDRadioGeometry.innerDiameter(size))
                                .clip(CircleShape)
                                .background(colors.textOnDark),
                        )
                    }
                }
                Column(verticalArrangement = Arrangement.spacedBy(WDSpacing.s1)) {
                    BasicText(
                        text = option.label,
                        style = WDType.body.toTextStyle().copy(color = colors.textPrimary),
                    )
                    if (option.detail != null) {
                        BasicText(
                            text = option.detail,
                            style = WDType.footnote.toTextStyle().copy(color = colors.textSecondary),
                        )
                    }
                }
            }
        }
    }
}