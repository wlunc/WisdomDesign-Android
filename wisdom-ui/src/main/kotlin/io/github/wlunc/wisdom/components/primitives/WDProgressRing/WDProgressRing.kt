package io.github.wlunc.wisdom.components.primitives.WDProgressRing

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.progressSemantics
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import io.github.wlunc.wisdom.foundation.generated.WDSpacing
import io.github.wlunc.wisdom.foundation.generated.WDType
import io.github.wlunc.wisdom.foundation.theme.WDTheme
import io.github.wlunc.wisdom.foundation.theme.rememberWDEffectsBudget
import io.github.wlunc.wisdom.foundation.typography.toTextStyle

private const val FULL_SCALE: Float = 1f
private const val BOUNCE_SCALE: Float = 1.03f

/** C-15 #16 主入口；环径锁死由 size 控制，环动画同屏配额由 effects budget 控制。 */
@Composable
public fun WDProgressRing(
    value: Float?,
    modifier: Modifier = Modifier,
    size: WDProgressRingSize = WDProgressRingSize.Standard,
    label: String? = null,
    valueText: String? = null,
) {
    val budget = rememberWDEffectsBudget()
    val progress = WDProgressRingProgress.resolve(value)
    val visualState = resolveProgressRingState(
        disabled = false,
        loading = progress.isIndeterminate,
        pressed = false,
        focused = false,
        hovered = false,
    )
    val shownValue = remember(progress.target) { mutableStateOf(progress.target) }
    val semanticsLabel = listOfNotNull(label, valueText).joinToString(WDSpacing.s3.value.toString())
    val semanticsModifier = if (semanticsLabel.isEmpty()) Modifier else Modifier.semantics { contentDescription = semanticsLabel }
    val rangeInfoModifier = if (progress.isIndeterminate) {
        Modifier.progressSemantics()
    } else {
        Modifier.progressSemantics(shownValue.value)
    }
    Row(
        modifier = modifier.then(semanticsModifier).then(rangeInfoModifier),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(modifier = Modifier.size(size.geometry().diameter).semantics(mergeDescendants = true) {}) {
            RingArc(
                progress = shownValue.value,
                geometry = size.geometry(),
                animated = visualState != "Loading" && budget.allowAmbientAnimation,
                complete = progress.isComplete,
            )
        }
        if (label != null || valueText != null) {
            Column(verticalArrangement = Arrangement.spacedBy(WDSpacing.s1)) {
                if (label != null) {
                    BasicText(label, style = WDType.subheadline.toTextStyle().copy(color = WDTheme.colors.textPrimary))
                }
                if (valueText != null) {
                    BasicText(valueText, style = WDType.footnote.toTextStyle().copy(color = WDTheme.colors.textSecondary))
                }
            }
        }
    }
}

@Composable
private fun RingArc(progress: Float, geometry: WDProgressRingGeometry, animated: Boolean, complete: Boolean) {
    val colors = WDTheme.colors
    val arcColor = if (complete) colors.statusSuccess else colors.textBrand
    val scale = if (complete && animated) BOUNCE_SCALE else FULL_SCALE
    Box(
        modifier = Modifier
            .size(geometry.diameter)
            .scale(scale)
            .drawBehind {
                val strokeWidthPx = geometry.strokeWidth.toPx()
                val inset = strokeWidthPx / 2f
                val arcBounds = Size(width = size.width - strokeWidthPx, height = size.height - strokeWidthPx)
                drawArc(
                    color = colors.borderHairline,
                    startAngle = WDProgressRingGeometry.START_ANGLE_DEGREES,
                    sweepAngle = WDProgressRingGeometry.FULL_SWEEP_DEGREES,
                    useCenter = false,
                    topLeft = Offset(inset, inset),
                    size = arcBounds,
                    style = Stroke(width = strokeWidthPx, cap = StrokeCap.Round),
                )
                val sweep = WDProgressRingGeometry.FULL_SWEEP_DEGREES * progress.coerceIn(
                    WDProgressRingGeometry.ZERO_PROGRESS,
                    WDProgressRingGeometry.FULL_PROGRESS,
                )
                if (sweep > WDProgressRingGeometry.ZERO_PROGRESS) {
                    drawArc(
                        color = arcColor,
                        startAngle = WDProgressRingGeometry.START_ANGLE_DEGREES,
                        sweepAngle = sweep,
                        useCenter = false,
                        topLeft = Offset(inset, inset),
                        size = arcBounds,
                        style = Stroke(width = strokeWidthPx, cap = StrokeCap.Round),
                    )
                }
            },
    )
}
