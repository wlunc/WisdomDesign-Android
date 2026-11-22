package io.github.wlunc.wisdom.components.primitives.WDSearchField

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.input.VisualTransformation
import io.github.wlunc.wisdom.foundation.accessibility.rememberWDHaptics
import io.github.wlunc.wisdom.foundation.generated.WDIconName
import io.github.wlunc.wisdom.foundation.generated.WDRadius
import io.github.wlunc.wisdom.foundation.generated.WDSize
import io.github.wlunc.wisdom.foundation.generated.WDSpacing
import io.github.wlunc.wisdom.foundation.generated.WDState
import io.github.wlunc.wisdom.foundation.generated.WDType
import io.github.wlunc.wisdom.foundation.icons.WDIconSize
import io.github.wlunc.wisdom.foundation.icons.rememberWDIconResolve
import io.github.wlunc.wisdom.foundation.layout.wdTouchTarget
import io.github.wlunc.wisdom.foundation.theme.WDTheme
import io.github.wlunc.wisdom.foundation.typography.toTextStyle

/** U6 可见状态：本组件无 disabled/loading 入参，只有 pressed/focused/hover 维度。 */
internal enum class WDSearchFieldVisualState { Disabled, Loading, Pressed, Focused, Hover, Default }

/** 供 JVM 单测断言状态优先级（全序串，逐字按 U6）。 */
internal fun wdSearchFieldVisualState(
    disabled: Boolean = false,
    loading: Boolean = false,
    pressed: Boolean = false,
    focused: Boolean = false,
    hovered: Boolean = false,
): WDSearchFieldVisualState = when {
    disabled -> WDSearchFieldVisualState.Disabled
    loading -> WDSearchFieldVisualState.Loading
    pressed -> WDSearchFieldVisualState.Pressed
    focused -> WDSearchFieldVisualState.Focused
    hovered -> WDSearchFieldVisualState.Hover
    else -> WDSearchFieldVisualState.Default
}

/** 是否展示取消按钮：label 与回调同时非空才显示（无取消变体两者皆 null）。 */
internal fun wdSearchFieldCancelVisible(cancelLabel: String?, onCancel: (() -> Unit)?): Boolean =
    cancelLabel != null && onCancel != null

/** 清除按钮是否可见：受控文本非空时展示。 */
internal fun wdSearchFieldClearVisible(text: String): Boolean = text.isNotEmpty()

/**
 * 契约主签名（t2 冻结 §2.1）：受控值 text（C-15 #04）；
 * placeholder 非空以契约为准；label 槽位 = 取消按钮 → cancelLabel。
 */
@Composable
public fun WDSearchField(
    text: String,
    onTextChange: (String) -> Unit,
    placeholder: String,
    modifier: Modifier = Modifier,
    leadingIcon: WDIconName = WDIconName.Search,
    clearAccessibilityLabel: String,
    cancelLabel: String? = null,
    onCancel: (() -> Unit)? = null,
    onSubmit: (() -> Unit)? = null,
) {
    val colors = WDTheme.colors
    val haptics = rememberWDHaptics()
    val source = remember { MutableInteractionSource() }
    val focused by source.collectIsFocusedAsState()
    val state = wdSearchFieldVisualState(focused = focused)
    val showCancel = wdSearchFieldCancelVisible(cancelLabel, onCancel)
    val showClear = wdSearchFieldClearVisible(text)
    val icon = rememberWDIconResolve(leadingIcon, WDIconSize.Md)
    val clearIcon = rememberWDIconResolve(WDIconName.Clear, WDIconSize.Sm)
    val corner = RoundedCornerShape(WDRadius.md)

    BasicTextField(
        value = text,
        onValueChange = onTextChange,
        modifier = modifier.fillMaxWidth().height(WDSearchFieldHeight),
        enabled = true,
        textStyle = WDType.body.toTextStyle().copy(color = colors.textPrimary),
        keyboardOptions = KeyboardOptions.Default,
        keyboardActions = if (onSubmit != null) KeyboardActions(onSearch = { onSubmit() }) else KeyboardActions.Default,
        singleLine = true,
        visualTransformation = VisualTransformation.None,
        interactionSource = source,
        cursorBrush = SolidColor(colors.textBrand),
        decorationBox = { inner ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(WDSearchFieldHeight)
                    .background(colors.fillField, corner)
                    .then(
                        if (state == WDSearchFieldVisualState.Focused) {
                            Modifier.border(WDState.focusRingWidth, colors.textBrand, corner)
                        } else Modifier,
                    )
                    .padding(horizontal = WDSearchFieldHorizontalPadding),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(WDSearchFieldIconGap),
            ) {
                Box(modifier = Modifier.padding(WDSpacing.s1)) {
                    if (icon.vector != null) {
                        Image(
                            imageVector = icon.vector,
                            contentDescription = null,
                            modifier = Modifier.size(icon.placeholderSize),
                            colorFilter = ColorFilter.tint(colors.textTertiary),
                        )
                    } else {
                        Box(modifier = Modifier.size(icon.placeholderSize))
                    }
                }
                Box(modifier = Modifier.weight(1f)) {
                    if (text.isEmpty()) {
                        androidx.compose.foundation.text.BasicText(
                            text = placeholder,
                            style = WDType.body.toTextStyle().copy(color = colors.textTertiary),
                        )
                    }
                    inner()
                }
                if (showClear) {
                    Box(
                        modifier = Modifier
                            .clickable(role = Role.Button) {
                                haptics.press()
                                onTextChange("")
                            }
                            .semantics { contentDescription = clearAccessibilityLabel }
                            .wdTouchTarget(),
                        contentAlignment = Alignment.Center,
                    ) {
                        if (clearIcon.vector != null) {
                            Image(
                                imageVector = clearIcon.vector,
                                contentDescription = null,
                                modifier = Modifier.size(clearIcon.placeholderSize),
                                colorFilter = ColorFilter.tint(colors.textTertiary),
                            )
                        } else {
                            Box(modifier = Modifier.size(clearIcon.placeholderSize))
                        }
                    }
                }
                if (showCancel && cancelLabel != null && onCancel != null) {
                    androidx.compose.foundation.text.BasicText(
                        text = cancelLabel,
                        style = WDType.callout.toTextStyle().copy(color = colors.textBrand),
                        modifier = Modifier
                            .clickable(role = Role.Button) {
                                haptics.press()
                                onCancel()
                            }
                            .semantics { contentDescription = cancelLabel }
                            .wdTouchTarget(),
                    )
                }
            }
        },
    )
}