package io.github.wlunc.wisdom.components.primitives.WDSlider

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.progressSemantics
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.semantics.setProgress
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.IntOffset
import io.github.wlunc.wisdom.foundation.accessibility.rememberWDHaptics
import io.github.wlunc.wisdom.foundation.generated.WDRadius
import io.github.wlunc.wisdom.foundation.generated.WDSpacing
import io.github.wlunc.wisdom.foundation.generated.WDState
import io.github.wlunc.wisdom.foundation.generated.WDType
import io.github.wlunc.wisdom.foundation.theme.WDTheme
import io.github.wlunc.wisdom.foundation.typography.toTextStyle

/** U6 可见状态（维度按全序串保留，主入口不暴露 disabled/loading）。 */
internal enum class WDSliderVisualState { Disabled, Loading, Pressed, Focused, Hover, Default }

internal fun wdSliderVisualState(
    disabled: Boolean = false,
    loading: Boolean = false,
    pressed: Boolean = false,
    focused: Boolean = false,
    hovered: Boolean = false,
): WDSliderVisualState = when {
    disabled -> WDSliderVisualState.Disabled
    loading -> WDSliderVisualState.Loading
    pressed -> WDSliderVisualState.Pressed
    focused -> WDSliderVisualState.Focused
    hovered -> WDSliderVisualState.Hover
    else -> WDSliderVisualState.Default
}

/**
 * 契约主签名（t2 冻结 §2.3）：受控值 value（C-15 #08）；
 * onEditingChanged(false) 仅在松手时触发一次，调用方据此播报一次（M5 无障碍断言）。
 */
@Composable
public fun WDSlider(
    value: Float,
    onValueChange: (Float) -> Unit,
    label: String,
    modifier: Modifier = Modifier,
    bounds: ClosedFloatingPointRange<Float> = 0f..1f,
    step: Float? = null,
    onEditingChanged: ((Boolean) -> Unit)? = null,
) {
    val colors = WDTheme.colors
    val haptics = rememberWDHaptics()
    val rtl = LocalLayoutDirection.current == LayoutDirection.Rtl
    val quantized = WDSliderGeometry.quantize(value, bounds, step)
    val progress = WDSliderGeometry.progress(quantized, bounds)
    val state = wdSliderVisualState()

    Column(modifier = modifier, horizontalAlignment = Alignment.Start) {
        BasicText(
            text = label,
            style = WDType.subheadline.toTextStyle().copy(color = colors.textPrimary),
        )
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxWidth()
                .progressSemantics(quantized, bounds)
                .semantics(mergeDescendants = true) {
                    setProgress(label) { newValue ->
                        onValueChange(WDSliderGeometry.quantize(newValue, bounds, step))
                        true
                    }
                },
            contentAlignment = Alignment.CenterStart,
        ) {
            val trackWidthPx = constraints.maxWidth.toFloat()
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(WDSliderGeometry.trackHeight())
                    .clip(RoundedCornerShape(WDRadius.full))
                    .background(colors.surfaceCardSunken),
            )
            Box(
                modifier = Modifier
                    .fillMaxWidth(progress)
                    .height(WDSliderGeometry.trackHeight())
                    .clip(RoundedCornerShape(WDRadius.full))
                    .background(if (state == WDSliderVisualState.Disabled) colors.textDisabled else colors.textBrand),
            )
            val thumbPx = with(LocalDensity.current) { WDSliderGeometry.ThumbDiameter.toPx() }
            val usablePx = (trackWidthPx - thumbPx).coerceAtLeast(0f)
            val thumbFraction = if (rtl) 1f - progress else progress
            val thumbOffsetPx = (thumbFraction * usablePx).toInt()
            Box(
                modifier = Modifier
                    .offset { IntOffset(x = thumbOffsetPx, y = 0) }
                    .size(WDSliderGeometry.ThumbDiameter)
                    .clip(CircleShape)
                    .background(colors.textOnDark)
                    .then(
                        if (state == WDSliderVisualState.Focused) {
                            Modifier.border(WDState.focusRingWidth, colors.textBrand, CircleShape)
                        } else Modifier,
                    )
                    .pointerInput(bounds, step, rtl) {
                        awaitEachGesture {
                            val down = awaitFirstDown(requireUnconsumed = false)
                            down.consume()
                            onEditingChanged?.invoke(true)
                            var last = WDSliderGeometry.quantize(value, bounds, step)
                            do {
                                val event = awaitPointerEvent()
                                val position = event.changes.first().position.x
                                val next = WDSliderGeometry.valueFromPosition(
                                    position = position,
                                    width = trackWidthPx,
                                    bounds = bounds,
                                    step = step,
                                    rtl = rtl,
                                )
                                if (next != last) {
                                    last = next
                                    onValueChange(next)
                                }
                                event.changes.forEach { it.consume() }
                            } while (event.changes.first().pressed)
                            // 松手：一次触觉 + 一次 onEditingChanged(false)，不按帧播报。
                            haptics.press()
                            onEditingChanged?.invoke(false)
                        }
                    },
            )
        }
    }
}