package io.github.wlunc.wisdom.components.primitives.WDProgressBar

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.progressSemantics
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import io.github.wlunc.wisdom.foundation.generated.WDSize
import io.github.wlunc.wisdom.foundation.generated.WDSpacing
import io.github.wlunc.wisdom.foundation.generated.WDType
import io.github.wlunc.wisdom.foundation.theme.WDTheme
import io.github.wlunc.wisdom.foundation.theme.rememberWDEffectsBudget
import io.github.wlunc.wisdom.foundation.typography.toTextStyle
import kotlinx.coroutines.delay

private const val FULL_PROGRESS: Float = 1f
private const val ZERO_PROGRESS: Float = 0f
private const val DISABLED_ALPHA: Float = 0.45f
private const val SEGMENT_WEIGHT: Float = 1f
private const val INDICATOR_WIDTH_FRACTION: Float = 0.35f

/** 设计 15 / C-15 #15 主入口；分段 init 与 value 互斥，completed 钳制到 0..segments。 */
@Composable
public fun WDProgressBar(
    value: Float?,
    modifier: Modifier = Modifier,
    segments: Int? = null,
    completed: Int? = null,
    label: String? = null,
    valueText: String? = null,
) {
    val budget = rememberWDEffectsBudget()
    val visualState = resolveProgressBarState(
        disabled = false,
        loading = value == null && segments == null,
        pressed = false,
        focused = false,
        hovered = false,
    )
    val progress = WDProgressBarProgress.resolve(value, segments, completed)
    val shownValue = remember(progress.target) { mutableStateOf(ZERO_PROGRESS) }
    LaunchedEffect(progress.target) { shownValue.value = progress.target }
    val rangeInfoModifier = if (progress.isIndeterminate) {
        Modifier.progressSemantics()
    } else {
        Modifier.progressSemantics(shownValue.value, ZERO_PROGRESS..FULL_PROGRESS)
    }
    val semanticsLabel = listOfNotNull(label, valueText).joinToString(WDSpacing.s3.value.toString())
    val semanticsModifier = if (semanticsLabel.isEmpty()) Modifier else Modifier.semantics { contentDescription = semanticsLabel }
    val appearance = modifier
        .widthIn(min = WDSize.fieldMinWidth)
        .then(semanticsModifier)
        .then(rangeInfoModifier)
        .alpha(if (visualState == "Disabled") DISABLED_ALPHA else FULL_PROGRESS)

    Column(modifier = appearance, horizontalAlignment = Alignment.Start) {
        if (label != null || valueText != null) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                if (label != null) {
                    BasicText(label, style = WDType.footnote.toTextStyle().copy(color = WDTheme.colors.textSecondary))
                }
                if (valueText != null) {
                    BasicText(valueText, style = WDType.footnote.toTextStyle().copy(color = WDTheme.colors.textSecondary))
                }
            }
        }
        when {
            progress.isSegmented -> SegmentedTrack(progress.segments, progress.completed)
            progress.isIndeterminate -> IndeterminateTrack(enabled = budget.allowAmbientAnimation)
            else -> DeterminateTrack(shownValue.value)
        }
    }
}

@Composable
private fun DeterminateTrack(progress: Float) {
    val colors = WDTheme.colors
    val fill = if (progress >= FULL_PROGRESS) colors.statusSuccess else colors.textBrand
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(WDProgressBarGeometry.TRACK_HEIGHT)
            .clip(RoundedCornerShape(WDProgressBarGeometry.RADIUS))
            .background(colors.surfaceCardSunken),
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth(progress.coerceIn(ZERO_PROGRESS, FULL_PROGRESS))
                .height(WDProgressBarGeometry.TRACK_HEIGHT)
                .clip(RoundedCornerShape(WDProgressBarGeometry.RADIUS))
                .background(fill),
        )
    }
}

@Composable
private fun SegmentedTrack(segments: Int, completed: Int) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(WDProgressBarGeometry.SEGMENT_GAP),
    ) {
        repeat(segments) { index ->
            Box(
                modifier = Modifier
                    .weight(SEGMENT_WEIGHT)
                    .height(WDProgressBarGeometry.TRACK_HEIGHT)
                    .clip(RoundedCornerShape(WDProgressBarGeometry.RADIUS))
                    .background(
                        if (index < completed) WDTheme.colors.statusSuccess else WDTheme.colors.surfaceCardSunken,
                    ),
            )
        }
    }
}

@Composable
private fun IndeterminateTrack(enabled: Boolean) {
    val trackColor = WDTheme.colors.surfaceCardSunken
    val fillColor = WDTheme.colors.textBrand
    if (!enabled) {
        Box(
            modifier = Modifier
                .fillMaxWidth(INDICATOR_WIDTH_FRACTION)
                .height(WDProgressBarGeometry.TRACK_HEIGHT)
                .clip(RoundedCornerShape(WDProgressBarGeometry.RADIUS))
                .background(fillColor),
        )
        return
    }
    var visible by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        delay(WDProgressBarGeometry.INDICATOR_DELAY_MILLIS.toLong())
        visible = true
    }
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(WDProgressBarGeometry.TRACK_HEIGHT)
            .clip(RoundedCornerShape(WDProgressBarGeometry.RADIUS))
            .background(trackColor),
    ) {
        if (visible) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(INDICATOR_WIDTH_FRACTION)
                    .height(WDProgressBarGeometry.TRACK_HEIGHT)
                    .clip(RoundedCornerShape(WDProgressBarGeometry.RADIUS))
                    .background(fillColor),
            )
        }
    }
}