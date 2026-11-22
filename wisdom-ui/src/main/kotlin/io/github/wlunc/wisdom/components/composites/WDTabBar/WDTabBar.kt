package io.github.wlunc.wisdom.components.composites.WDTabBar

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import io.github.wlunc.wisdom.components.primitives.WDBadge.WDBadgeValue
import io.github.wlunc.wisdom.foundation.accessibility.rememberWDHaptics
import io.github.wlunc.wisdom.foundation.generated.WDIconName
import io.github.wlunc.wisdom.foundation.generated.WDRadius
import io.github.wlunc.wisdom.foundation.generated.WDSize
import io.github.wlunc.wisdom.foundation.generated.WDSpacing
import io.github.wlunc.wisdom.foundation.generated.WDType
import io.github.wlunc.wisdom.foundation.icons.WDIconSize
import io.github.wlunc.wisdom.foundation.icons.rememberWDIconResolve
import io.github.wlunc.wisdom.foundation.layout.wdTouchTarget
import io.github.wlunc.wisdom.foundation.theme.WDTheme
import io.github.wlunc.wisdom.foundation.typography.toTextStyle

public data class WDTabBarItem(
    public val id: String,
    public val icon: WDIconName,
    public val label: String,
    public val badge: WDBadgeValue? = null,
)

internal object WDTabBarGeometry {
    internal fun uniqueIds(items: List<WDTabBarItem>): Boolean = items.map { it.id }.toSet().size == items.size
    internal fun shouldCallback(id: String, selection: String): Boolean = id != selection
}

@Composable
public fun WDTabBar(
    items: List<WDTabBarItem>,
    selection: String,
    onSelectionChange: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    check(WDTabBarGeometry.uniqueIds(items)) { "WDTabBar item ids must be unique" }
    val colors = WDTheme.colors
    val haptics = rememberWDHaptics()
    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(WDSize.tabbarHeight)
            .windowInsetsPadding(WindowInsets.navigationBars)
            .clip(RoundedCornerShape(WDRadius.lg))
            .background(colors.surfaceCardSolid)
            .padding(horizontal = WDSpacing.s2),
        horizontalArrangement = Arrangement.SpaceEvenly,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        items.forEach { item ->
            val selected = item.id == selection
            val resolved = rememberWDIconResolve(item.icon, WDIconSize.Md)
            Column(
                modifier = Modifier
                    .weight(1f)
                    .wdTouchTarget()
                    .clickable(role = Role.Tab) {
                        haptics.press()
                        if (WDTabBarGeometry.shouldCallback(item.id, selection)) onSelectionChange(item.id)
                    }
                    .semantics { this.selected = selected; contentDescription = item.label },
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                val vector = resolved.vector
                if (vector != null) Image(vector, contentDescription = null, modifier = Modifier.size(resolved.placeholderSize))
                else Box(Modifier.size(resolved.placeholderSize))
                BasicText(
                    text = item.label,
                    style = WDType.caption1.toTextStyle().copy(color = if (selected) colors.textBrand else colors.textSecondary),
                )
            }
        }
    }
}

