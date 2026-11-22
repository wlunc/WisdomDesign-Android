package io.github.wlunc.wisdom.components.primitives.WDToast

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import io.github.wlunc.wisdom.components.primitives.WDIcon
import io.github.wlunc.wisdom.foundation.accessibility.rememberWDAnnouncer
import io.github.wlunc.wisdom.foundation.generated.WDIconName
import io.github.wlunc.wisdom.foundation.generated.WDMotion
import io.github.wlunc.wisdom.foundation.generated.WDSpacing
import io.github.wlunc.wisdom.foundation.generated.WDSize
import io.github.wlunc.wisdom.foundation.generated.WDType
import io.github.wlunc.wisdom.foundation.theme.WDTheme
import io.github.wlunc.wisdom.foundation.typography.toTextStyle
import kotlinx.coroutines.delay

/**
 * 非阻塞轻提示。签名冻结于 android/docs/M4-SIGNATURE-FREEZE.md §2.6。
 * C-15 #28 受控值 = presented；durationMillis 是真源 durationMilliseconds 的 Android 副本名。
 * 库内零文案：message / action.label / onDismiss 均由调用方提供。
 */
@Composable
public fun WDToast(
    presented: Boolean,
    message: String,
    modifier: Modifier = Modifier,
    variant: WDToastVariant = WDToastVariant.Neutral,
    action: WDToastAction? = null,
    durationMillis: Int = WDToastTiming.DEFAULT_DURATION_MILLIS,
    onDismiss: (() -> Unit)? = null,
) {
    if (!presented) return
    val currentDismiss by rememberUpdatedState(onDismiss)
    val countdown = WDToastTiming.resolve(durationMillis, action != null)
    var countdownKey by remember { mutableStateOf(0) }
    var paused by remember { mutableStateOf(false) }
    var remaining by remember { mutableStateOf(countdown) }
    val announcer = rememberWDAnnouncer()
    LaunchedEffect(message, variant, action, countdown) {
        remaining = countdown
        announcer.announce(message)
    }
    LaunchedEffect(countdownKey, countdown, paused) {
        if (paused) return@LaunchedEffect
        var left = remaining.coerceAtLeast(0)
        while (left > 0) {
            val step = minOf(left, WDMotion.durationInstant)
            delay(step.toLong())
            left -= step
            remaining = left
        }
        if (!paused) currentDismiss?.invoke()
    }
    AnimatedVisibility(visible = true, enter = fadeIn(), exit = fadeOut()) {
        ToastCard(
            message = message,
            variant = variant,
            action = action,
            modifier = modifier
                .fillMaxWidth()
                .padding(horizontal = WDSpacing.s5, vertical = WDSpacing.s5)
                .semantics(mergeDescendants = false) { liveRegion = LiveRegionMode.Polite },
            onAction = {
                action?.onClick?.invoke()
                currentDismiss?.invoke()
            },
            onHover = { hovering ->
                paused = hovering
                countdownKey += 1
            },
        )
    }
}

@Composable
private fun ToastCard(
    message: String,
    variant: WDToastVariant,
    action: WDToastAction?,
    modifier: Modifier,
    onAction: () -> Unit,
    onHover: (Boolean) -> Unit,
) {
    val colors = WDTheme.colors
    val visual = WDToastVisualState()
    val source = remember { MutableInteractionSource() }
    Row(
        modifier = modifier
            .widthIn(max = WDSize.tooltipMaxWidth)
            .defaultMinSize(minHeight = WDSize.fieldHeight)
            .clip(CircleShape)
            .background(colors.surfaceCardSolid)
            .border(WDSpacing.s1, colors.borderHairline, CircleShape)
            .padding(horizontal = WDSpacing.s5, vertical = WDSpacing.s3)
            .localWdHover(onHover)
            .semantics(mergeDescendants = true) {},
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(WDSpacing.s3),
    ) {
        Box(Modifier.clearAndSetSemantics {}) {
            WDIcon(icon = toastIcon(variant), tint = toastAccent(variant), size = WDSize.iconSm)
        }
        BasicText(
            text = message,
            modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite },
            style = WDType.footnote.toTextStyle().copy(color = colors.textPrimary),
            maxLines = TOAST_MAX_LINES,
            overflow = TextOverflow.Ellipsis,
        )
        if (action != null && visual.interactionEnabled) {
            BasicText(
                text = action.label,
                modifier = Modifier.clickable(
                    interactionSource = source,
                    indication = null,
                    onClick = onAction,
                )
                    .padding(horizontal = WDSpacing.s2, vertical = WDSpacing.s1),
                style = WDType.caption1.toTextStyle().copy(color = colors.textBrand),
            )
        }
    }
}

@Composable
private fun toastIcon(variant: WDToastVariant): WDIconName = when (variant) {
    WDToastVariant.Neutral -> WDIconName.InProgress
    WDToastVariant.Success -> WDIconName.Done
    WDToastVariant.Warning -> WDIconName.Overdue
    WDToastVariant.Danger -> WDIconName.Offline
}

@Composable
private fun toastAccent(variant: WDToastVariant): androidx.compose.ui.graphics.Color {
    val colors = WDTheme.colors
    return when (variant) {
        WDToastVariant.Neutral -> colors.textBrand
        WDToastVariant.Success -> colors.statusSuccess
        WDToastVariant.Warning -> colors.statusWarning
        WDToastVariant.Danger -> colors.statusDanger
    }
}

private const val TOAST_MAX_LINES: Int = 2
/** M4 组件内部悬停入口：仅指针 Enter/Exit 回调，不读主题、不制造第二个按下态。 */
private fun Modifier.localWdHover(onHover: (Boolean) -> Unit): Modifier = this.pointerInput(onHover) {
    awaitPointerEventScope {
        var hovering = false
        while (true) {
            val event = awaitPointerEvent()
            when (event.type) {
                androidx.compose.ui.input.pointer.PointerEventType.Enter -> if (!hovering) { hovering = true; onHover(true) }
                androidx.compose.ui.input.pointer.PointerEventType.Exit -> if (hovering) { hovering = false; onHover(false) }
                else -> Unit
            }
        }
    }
}
