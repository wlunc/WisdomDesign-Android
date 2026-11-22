package io.github.wlunc.wisdom.components.primitives.WDStepper

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import io.github.wlunc.wisdom.foundation.accessibility.rememberWDHaptics
import io.github.wlunc.wisdom.foundation.generated.WDRadius
import io.github.wlunc.wisdom.foundation.generated.WDSpacing
import io.github.wlunc.wisdom.foundation.generated.WDState
import io.github.wlunc.wisdom.foundation.generated.WDType
import io.github.wlunc.wisdom.foundation.layout.wdTouchTarget
import io.github.wlunc.wisdom.foundation.theme.WDTheme
import io.github.wlunc.wisdom.foundation.typography.toTextStyle

/** U6 可见状态（本组件无 disabled/loading 入参；边界禁用键用 enabled=false，属真实不可用）。 */
internal enum class WDStepperVisualState { Disabled, Loading, Pressed, Focused, Hover, Default }

internal fun wdStepperVisualState(
    disabled: Boolean = false,
    loading: Boolean = false,
    pressed: Boolean = false,
    focused: Boolean = false,
    hovered: Boolean = false,
): WDStepperVisualState = when {
    disabled -> WDStepperVisualState.Disabled
    loading -> WDStepperVisualState.Loading
    pressed -> WDStepperVisualState.Pressed
    focused -> WDStepperVisualState.Focused
    hovered -> WDStepperVisualState.Hover
    else -> WDStepperVisualState.Default
}

/** 契约主签名（t2 冻结 §2.4）：受控值 value（C-15 #09）；bounds 必填。 */
@Composable
public fun WDStepper(
    value: Int,
    onValueChange: (Int) -> Unit,
    label: String,
    bounds: ClosedRange<Int>,
    modifier: Modifier = Modifier,
    step: Int = 1,
    size: WDStepperSize = WDStepperSize.Standard,
    unit: String? = null,
) {
    val colors = WDTheme.colors
    val haptics = rememberWDHaptics()
    val state = wdStepperVisualState()
    val buttonSize = WDStepperGeometry.buttonSize(size)
    val canDec = WDStepperGeometry.canDecrement(value, bounds, step)
    val canInc = WDStepperGeometry.canIncrement(value, bounds, step)
    val display = WDStepperGeometry.displayText(value, unit)

    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(WDSpacing.s1)) {
        BasicText(
            text = label,
            style = WDType.subheadline.toTextStyle().copy(color = colors.textPrimary),
        )
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(WDSpacing.s3)) {
            StepperButton(
                text = MINUS,
                enabled = canDec,
                size = buttonSize,
                state = state,
                onClick = {
                    haptics.press()
                    onValueChange(WDStepperGeometry.decrement(value, bounds, step))
                },
            )
            BasicText(
                text = display,
                style = WDType.headline.toTextStyle().copy(color = colors.textPrimary),
                modifier = Modifier.semantics { contentDescription = display },
            )
            StepperButton(
                text = PLUS,
                enabled = canInc,
                size = buttonSize,
                state = state,
                onClick = {
                    haptics.press()
                    onValueChange(WDStepperGeometry.increment(value, bounds, step))
                },
            )
        }
    }
}

@Composable
private fun StepperButton(
    text: String,
    enabled: Boolean,
    size: androidx.compose.ui.unit.Dp,
    state: WDStepperVisualState,
    onClick: () -> Unit,
) {
    val colors = WDTheme.colors
    Box(
        modifier = Modifier
            .size(size)
            .clickable(enabled = enabled, role = Role.Button, onClick = onClick)
            .background(if (enabled) colors.fillField else colors.surfaceCardSunken, RoundedCornerShape(WDRadius.xs))
            .border(
                if (state == WDStepperVisualState.Focused) WDState.focusRingWidth else WDSpacing.s1,
                if (enabled) colors.borderHairlineStrong else colors.textDisabled,
                RoundedCornerShape(WDRadius.xs),
            )
            .graphicsLayer { alpha = if (state == WDStepperVisualState.Disabled) WDState.disabledAlpha / 100f else 1f }
            .then(if (state == WDStepperVisualState.Pressed) Modifier else Modifier)
            .wdTouchTarget(),
        contentAlignment = Alignment.Center,
    ) {
        BasicText(
            text = text,
            style = WDType.headline.toTextStyle().copy(
                color = if (enabled) colors.textPrimary else colors.textDisabled,
            ),
        )
    }
}

private const val MINUS: String = "-"
private const val PLUS: String = "+"