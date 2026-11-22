package io.github.wlunc.wisdom.components.composites.WDFAB

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import io.github.wlunc.wisdom.foundation.accessibility.rememberWDHaptics
import io.github.wlunc.wisdom.foundation.generated.WDIconName
import io.github.wlunc.wisdom.foundation.generated.WDRadius
import io.github.wlunc.wisdom.foundation.generated.WDSize
import io.github.wlunc.wisdom.foundation.generated.WDSpacing
import io.github.wlunc.wisdom.foundation.icons.WDIconSize
import io.github.wlunc.wisdom.foundation.icons.rememberWDIconResolve
import io.github.wlunc.wisdom.foundation.layout.wdTouchTarget
import io.github.wlunc.wisdom.foundation.theme.WDTheme
import io.github.wlunc.wisdom.foundation.typography.toTextStyle

public enum class WDFABSize { Small, Standard, Large }
public enum class WDFABShape { RoundedSquare, Circle }

public data class WDFABAction(
    public val id: String,
    public val icon: WDIconName,
    public val label: String,
    public val action: () -> Unit,
)

internal object WDFABGeometry {
    internal const val MAX_ACTIONS: Int = 4
    internal fun visualSize(size: WDFABSize): Float = when (size) {
        WDFABSize.Small -> WDSize.touchTargetMin.value
        WDFABSize.Standard -> WDSize.touchTargetMin.value + WDSpacing.s10.value
        WDFABSize.Large -> WDSize.touchTargetMin.value + WDSpacing.s10.value + WDSpacing.s5.value
    }
    internal fun validActions(actions: List<WDFABAction>): Boolean = actions.size <= MAX_ACTIONS
}

@Composable
public fun WDFAB(
    icon: WDIconName,
    accessibilityLabel: String,
    modifier: Modifier = Modifier,
    size: WDFABSize = WDFABSize.Standard,
    shape: WDFABShape = WDFABShape.RoundedSquare,
    actions: List<WDFABAction> = emptyList(),
    action: (() -> Unit)? = null,
) {
    check(WDFABGeometry.validActions(actions)) { "WDFAB supports at most 4 actions" }
    val colors = WDTheme.colors
    val haptics = rememberWDHaptics()
    val resolved = rememberWDIconResolve(icon, WDIconSize.Lg)
    val visual = WDFABGeometry.visualSize(size)
    val clip = if (shape == WDFABShape.Circle) CircleShape else RoundedCornerShape(WDRadius.fab)
    Box(modifier = modifier.wdTouchTarget(), contentAlignment = Alignment.BottomEnd) {
        Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(WDSpacing.s2)) {
            if (actions.isNotEmpty()) {
                actions.reversed().forEach { extra ->
                    val extraIcon = rememberWDIconResolve(extra.icon, WDIconSize.Md)
                    Box(
                        modifier = Modifier
                            .size(WDSize.touchTargetMin)
                            .clip(CircleShape)
                            .background(colors.surfaceCardSolid)
                            .clickable(role = Role.Button) { haptics.press(); extra.action() }
                            .semantics { contentDescription = extra.label },
                        contentAlignment = Alignment.Center,
                    ) {
                        val vector = extraIcon.vector
                        if (vector != null) Image(vector, contentDescription = null, modifier = Modifier.size(extraIcon.placeholderSize))
                        else Box(Modifier.size(extraIcon.placeholderSize))
                    }
                }
            }
            Box(
                modifier = Modifier
                    .size(visual.dp)
                    .clip(clip)
                    .background(colors.textBrand)
                    .clickable(role = Role.Button) {
                        haptics.press()
                        if (actions.isEmpty()) action?.invoke()
                    }
                    .semantics { contentDescription = accessibilityLabel },
                contentAlignment = Alignment.Center,
            ) {
                val vector = resolved.vector
                if (vector != null) Image(vector, contentDescription = null, modifier = Modifier.size(resolved.placeholderSize))
                else Box(Modifier.size(resolved.placeholderSize))
            }
        }
    }
}

