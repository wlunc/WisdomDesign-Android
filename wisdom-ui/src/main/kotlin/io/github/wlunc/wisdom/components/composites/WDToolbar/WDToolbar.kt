package io.github.wlunc.wisdom.components.composites.WDToolbar

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import io.github.wlunc.wisdom.foundation.accessibility.rememberWDHaptics
import io.github.wlunc.wisdom.foundation.generated.WDIconName
import io.github.wlunc.wisdom.foundation.generated.WDSize
import io.github.wlunc.wisdom.foundation.generated.WDSpacing
import io.github.wlunc.wisdom.foundation.generated.WDType
import io.github.wlunc.wisdom.foundation.icons.WDIconSize
import io.github.wlunc.wisdom.foundation.icons.rememberWDIconResolve
import io.github.wlunc.wisdom.foundation.layout.wdTouchTarget
import io.github.wlunc.wisdom.foundation.theme.WDTheme
import io.github.wlunc.wisdom.foundation.typography.toTextStyle

public data class WDToolbarItem(
    public val id: String,
    public val icon: WDIconName,
    public val accessibilityLabel: String,
    public val isSelected: Boolean = false,
    public val isEnabled: Boolean = true,
    public val action: () -> Unit,
)

internal object WDToolbarGeometry {
    internal const val MAX_ITEMS: Int = 7
    internal fun needsOverflow(items: List<WDToolbarItem>): Boolean = items.size > MAX_ITEMS
    internal fun uniqueIds(items: List<WDToolbarItem>): Boolean = items.map { it.id }.toSet().size == items.size
}

@Composable
public fun WDToolbar(
    items: List<WDToolbarItem>,
    accessibilityLabel: String,
    modifier: Modifier = Modifier,
    overflowAccessibilityLabel: String? = null,
    showsTooltips: Boolean = false,
) {
    check(WDToolbarGeometry.uniqueIds(items)) { "WDToolbar item ids must be unique" }
    if (WDToolbarGeometry.needsOverflow(items)) {
        check(overflowAccessibilityLabel != null) { "WDToolbar: overflowAccessibilityLabel required when items > 7" }
    }
    val colors = WDTheme.colors
    val haptics = rememberWDHaptics()
    var tooltip by remember { mutableStateOf<String?>(null) }
    val visible = if (WDToolbarGeometry.needsOverflow(items)) items.take(WDToolbarGeometry.MAX_ITEMS) else items
    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(WDSize.touchTargetMin + WDSpacing.s2)
            .background(colors.surfaceCardSolid)
            .padding(horizontal = WDSpacing.s2)
            .semantics(mergeDescendants = true) { contentDescription = accessibilityLabel },
        horizontalArrangement = Arrangement.SpaceEvenly,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        visible.forEach { item ->
            val resolved = rememberWDIconResolve(item.icon, WDIconSize.Md)
            Box(
                modifier = Modifier
                    .wdTouchTarget()
                    .clickable(enabled = item.isEnabled, role = Role.Button) {
                        if (tooltip == null) { haptics.press(); item.action() }
                        tooltip = null
                    }
                    .semantics { contentDescription = item.accessibilityLabel },
                contentAlignment = Alignment.Center,
            ) {
                val vector = resolved.vector
                if (vector != null) Image(vector, contentDescription = null, modifier = Modifier.size(resolved.placeholderSize))
                else Box(Modifier.size(resolved.placeholderSize))
            }
            if (showsTooltips && tooltip == item.accessibilityLabel) {
                BasicText(
                    text = item.accessibilityLabel,
                    style = WDType.caption2.toTextStyle().copy(color = colors.textOnDark),
                    modifier = Modifier.background(colors.textPrimary).padding(WDSpacing.s1),
                )
            }
        }
        if (WDToolbarGeometry.needsOverflow(items)) {
            val overflow = rememberWDIconResolve(WDIconName.More, WDIconSize.Md)
            Box(
                modifier = Modifier
                    .wdTouchTarget()
                    .clickable(role = Role.Button) { haptics.press() }
                    .semantics { contentDescription = overflowAccessibilityLabel!! },
                contentAlignment = Alignment.Center,
            ) {
                val vector = overflow.vector
                if (vector != null) Image(vector, contentDescription = null, modifier = Modifier.size(overflow.placeholderSize))
                else Box(Modifier.size(overflow.placeholderSize))
            }
        }
    }
}

