package io.github.wlunc.wisdom.components.primitives.WDBanner

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import io.github.wlunc.wisdom.foundation.accessibility.rememberWDAnnouncer
import io.github.wlunc.wisdom.foundation.generated.WDIconName
import io.github.wlunc.wisdom.foundation.generated.WDSize
import io.github.wlunc.wisdom.foundation.generated.WDSpacing
import io.github.wlunc.wisdom.foundation.generated.WDRadius
import io.github.wlunc.wisdom.foundation.generated.WDType
import io.github.wlunc.wisdom.foundation.icons.LocalWDIcons
import io.github.wlunc.wisdom.foundation.theme.WDTheme
import io.github.wlunc.wisdom.foundation.typography.toTextStyle

/**
 * 常驻页面提示。签名冻结于 android/docs/M4-SIGNATURE-FREEZE.md §2.7。
 * C-15 #29 例外：受控值保持 visible，不改为 presented。软底（非玻璃）实现。
 */
@Composable
public fun WDBanner(
    visible: Boolean,
    message: String,
    modifier: Modifier = Modifier,
    variant: WDBannerVariant = WDBannerVariant.Info,
    action: WDBannerAction? = null,
    dismissAccessibilityLabel: String? = null,
) {
    if (!visible) return
    val announcer = rememberWDAnnouncer()
    androidx.compose.runtime.LaunchedEffect(message, variant) { announcer.announce(message) }
    BannerRow(
        message = message,
        variant = variant,
        action = action,
        modifier = modifier.fillMaxWidth().padding(WDSpacing.s4),
    )
}

@Composable
private fun BannerRow(
    message: String,
    variant: WDBannerVariant,
    action: WDBannerAction?,
    modifier: Modifier,
) {
    val colors = WDTheme.colors
    val visual = WDBannerVisualState()
    val source = remember { MutableInteractionSource() }
    val shape = RoundedCornerShape(WDRadius.lg)
    val vector = LocalWDIcons.current[bannerIcon(variant)]
    Row(
        modifier = modifier
            .defaultMinSize(minHeight = WDSize.touchTargetMin)
            .clip(shape)
            .background(bannerBackground(variant))
            .border(WDSpacing.s1, colors.borderHairline, shape)
            .padding(WDSpacing.s4)
            .semantics(mergeDescendants = true) {},
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(WDSpacing.s3),
    ) {
        if (vector != null) {
            Image(
                imageVector = vector,
                contentDescription = null,
                modifier = Modifier.clearAndSetSemantics {},
                colorFilter = ColorFilter.tint(bannerAccent(variant)),
            )
        } else {
            Box(Modifier.defaultMinSize(minWidth = WDSize.iconMd, minHeight = WDSize.iconMd).clearAndSetSemantics {})
        }
        BasicText(
            text = message,
            modifier = Modifier.fillMaxWidth(),
            style = WDType.footnote.toTextStyle().copy(color = colors.textPrimary),
            maxLines = BANNER_MAX_LINES,
            overflow = TextOverflow.Ellipsis,
        )
        if (action != null && visual.interactionEnabled) {
            BasicText(
                text = action.label,
                modifier = Modifier.clickable(
                    interactionSource = source,
                    indication = null,
                    onClick = action.onClick,
                )
                    .padding(horizontal = WDSpacing.s2, vertical = WDSpacing.s1),
                style = WDType.caption1.toTextStyle().copy(color = colors.textBrand),
            )
        }
    }
}

@Composable
private fun bannerIcon(variant: WDBannerVariant): WDIconName = when (variant) {
    WDBannerVariant.Info -> WDIconName.InProgress
    WDBannerVariant.Warning -> WDIconName.Overdue
    WDBannerVariant.Danger -> WDIconName.Offline
}

@Composable
private fun bannerBackground(variant: WDBannerVariant): androidx.compose.ui.graphics.Color {
    val colors = WDTheme.colors
    return when (variant) {
        WDBannerVariant.Info -> colors.statusSoftInfo
        WDBannerVariant.Warning -> colors.statusSoftWarning
        WDBannerVariant.Danger -> colors.statusSoftDanger
    }
}

@Composable
private fun bannerAccent(variant: WDBannerVariant): androidx.compose.ui.graphics.Color {
    val colors = WDTheme.colors
    return when (variant) {
        WDBannerVariant.Info -> colors.statusInfo
        WDBannerVariant.Warning -> colors.statusWarning
        WDBannerVariant.Danger -> colors.statusDanger
    }
}

private const val BANNER_MAX_LINES: Int = 2
