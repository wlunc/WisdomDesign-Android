package io.github.wlunc.wisdom.components.composites.WDNavigationBar

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.layout.statusBars
import io.github.wlunc.wisdom.foundation.accessibility.rememberWDHaptics
import io.github.wlunc.wisdom.foundation.generated.WDIconName
import io.github.wlunc.wisdom.foundation.generated.WDSize
import io.github.wlunc.wisdom.foundation.generated.WDSpacing
import io.github.wlunc.wisdom.foundation.generated.WDType
import io.github.wlunc.wisdom.foundation.icons.WDIconSize
import io.github.wlunc.wisdom.foundation.icons.rememberWDIconResolve
import io.github.wlunc.wisdom.foundation.layout.LocalLayoutMetrics
import io.github.wlunc.wisdom.foundation.layout.WDNavigationTitleMode
import io.github.wlunc.wisdom.foundation.layout.wdTouchTarget
import io.github.wlunc.wisdom.foundation.theme.WDTheme
import io.github.wlunc.wisdom.foundation.typography.toTextStyle

public enum class WDNavigationBarMode { Inline, Standard, LargeTitle }
public enum class WDNavigationBarStyle { Transparent, Glass }

public data class WDNavigationBarAction(
    public val id: String,
    public val icon: WDIconName,
    public val accessibilityLabel: String,
    public val action: () -> Unit,
)

internal object WDNavigationBarGeometry {
    internal fun height(mode: WDNavigationBarMode): Float = when (mode) {
        WDNavigationBarMode.Inline -> WDSize.navbarCompact.value
        WDNavigationBarMode.Standard -> WDSize.navbarStandard.value
        WDNavigationBarMode.LargeTitle -> WDSize.navbarStandard.value * 2
    }
    internal fun maxActions(actions: List<WDNavigationBarAction>): Boolean = actions.size <= 2

    /**
     * 横版 P3（design Android 矩阵 / 09-layout §5.5.1）：metrics 要求内联（横屏或 widthClass ≥ regular）
     * ⇒ 强制 Inline 44；否则沿用调用方 mode。纯函数便于单测，不新增公开参数。
     */
    internal fun effectiveMode(
        mode: WDNavigationBarMode,
        navTitleMode: WDNavigationTitleMode,
    ): WDNavigationBarMode =
        if (navTitleMode == WDNavigationTitleMode.Inline) WDNavigationBarMode.Inline else mode
}

@Composable
public fun WDNavigationBar(
    title: String,
    modifier: Modifier = Modifier,
    mode: WDNavigationBarMode = WDNavigationBarMode.Standard,
    style: WDNavigationBarStyle = WDNavigationBarStyle.Transparent,
    backAccessibilityLabel: String? = null,
    onBack: (() -> Unit)? = null,
    actions: List<WDNavigationBarAction> = emptyList(),
) {
    check(WDNavigationBarGeometry.maxActions(actions)) { "WDNavigationBar supports at most 2 actions" }
    // P3 横版：只读 metrics，不自行判断屏幕方向 / 宽档（大标题在横屏或 regular+ 降级内联 44）。
    val metrics = LocalLayoutMetrics.current
    val effectiveMode = WDNavigationBarGeometry.effectiveMode(mode, metrics.navTitleMode)
    val colors = WDTheme.colors
    val haptics = rememberWDHaptics()
    val background = if (style == WDNavigationBarStyle.Glass) colors.surfaceGlassStrong else colors.surfaceCardSolid
    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(WDNavigationBarGeometry.height(effectiveMode).dp)
            .windowInsetsPadding(WindowInsets.statusBars)
            .background(background)
            .padding(horizontal = WDSpacing.s2)
            .semantics(mergeDescendants = true) { contentDescription = title },
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(WDSpacing.s2),
    ) {
        if (backAccessibilityLabel != null && onBack != null) {
            val back = rememberWDIconResolve(WDIconName.Back, WDIconSize.Md)
            Box(modifier = Modifier
                .wdTouchTarget()
                .clickable(role = Role.Button) { haptics.press(); onBack() }
                .semantics { contentDescription = backAccessibilityLabel },
                contentAlignment = Alignment.Center,
            ) {
                val vector = back.vector
                if (vector != null) Image(vector, contentDescription = null, modifier = Modifier.size(back.placeholderSize))
                else Box(Modifier.size(back.placeholderSize))
            }
        }
        BasicText(
            text = title,
            style = if (effectiveMode == WDNavigationBarMode.LargeTitle) WDType.largeTitle.toTextStyle().copy(color = colors.textPrimary)
                else WDType.headline.toTextStyle().copy(color = colors.textPrimary),
            modifier = Modifier.weight(1f),
            maxLines = Int.MAX_VALUE,
        )
        actions.forEach { action ->
            val resolved = rememberWDIconResolve(action.icon, WDIconSize.Md)
            Box(modifier = Modifier
                .wdTouchTarget()
                .clickable(role = Role.Button) { haptics.press(); action.action() }
                .semantics { contentDescription = action.accessibilityLabel },
                contentAlignment = Alignment.Center,
            ) {
                val vector = resolved.vector
                if (vector != null) Image(vector, contentDescription = null, modifier = Modifier.size(resolved.placeholderSize))
                else Box(Modifier.size(resolved.placeholderSize))
            }
        }
    }
}

