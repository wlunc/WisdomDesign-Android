package io.github.wlunc.wisdom.components.primitives.WDEmptyState

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import io.github.wlunc.wisdom.foundation.generated.WDIconName
import io.github.wlunc.wisdom.foundation.generated.WDSize
import io.github.wlunc.wisdom.foundation.generated.WDSpacing
import io.github.wlunc.wisdom.foundation.generated.WDType
import io.github.wlunc.wisdom.foundation.icons.LocalWDIcons
import io.github.wlunc.wisdom.foundation.layout.LocalLayoutMetrics
import io.github.wlunc.wisdom.foundation.layout.WDContentMaxWidth
import io.github.wlunc.wisdom.foundation.theme.WDTheme
import io.github.wlunc.wisdom.foundation.tokens.brush
import io.github.wlunc.wisdom.foundation.typography.toTextStyle

/**
 * 空状态。签名冻结于 android/docs/M4-SIGNATURE-FREEZE.md §2.8。
 * 无 C-15 受控值；图标按 WDIconName 语义键从 LocalWDIcons 注入，缺图保留占位尺寸。
 */
@Composable
public fun WDEmptyState(
    title: String,
    modifier: Modifier = Modifier,
    icon: WDIconName? = null,
    message: String? = null,
    action: WDEmptyStateAction? = null,
) {
    val colors = WDTheme.colors
    val visual = WDEmptyStateVisualState()
    val source = remember { MutableInteractionSource() }
    // P3 横版：只读 metrics（widthClass / content.maxWidth），空状态居中限宽 640/720，不拉满。
    val metrics = LocalLayoutMetrics.current
    WDContentMaxWidth(metrics = metrics, modifier = modifier) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = WDSpacing.s8, vertical = WDSpacing.s9)
                .semantics(mergeDescendants = true) {},
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(WDSpacing.s2),
        ) {
            if (icon != null) {
                val vector = LocalWDIcons.current[icon]
                Box(
                    modifier = Modifier
                        .defaultMinSize(minWidth = WDSize.avatarXl, minHeight = WDSize.avatarXl)
                        .clip(CircleShape)
                        .background(WDTheme.gradients.surface.brush())
                        .clearAndSetSemantics {},
                    contentAlignment = Alignment.Center,
                ) {
                    if (vector != null) {
                        Image(
                            imageVector = vector,
                            contentDescription = null,
                            colorFilter = ColorFilter.tint(colors.textOnSoft),
                        )
                    }
                }
            }
            BasicText(
                text = title,
                modifier = Modifier.widthIn(max = EMPTY_STATE_TEXT_MAX_WIDTH),
                style = WDType.headline.toTextStyle().copy(color = colors.textPrimary, textAlign = TextAlign.Center),
                maxLines = EMPTY_STATE_TITLE_MAX_LINES,
                overflow = TextOverflow.Ellipsis,
            )
            if (message != null) {
                BasicText(
                    text = message,
                    modifier = Modifier.widthIn(max = EMPTY_STATE_TEXT_MAX_WIDTH),
                    style = WDType.subheadline.toTextStyle().copy(color = colors.textSecondary, textAlign = TextAlign.Center),
                    maxLines = EMPTY_STATE_MESSAGE_MAX_LINES,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            if (action != null && visual.interactionEnabled) {
                BasicText(
                    text = action.label,
                    modifier = Modifier
                        .clickable(
                            interactionSource = source,
                            indication = null,
                            onClick = { if (!action.loading) action.onClick() },
                        )
                        .padding(horizontal = WDSpacing.s3, vertical = WDSpacing.s2),
                    style = WDType.callout.toTextStyle().copy(color = colors.textBrand),
                )
            }
        }
    }
}

private val EMPTY_STATE_TEXT_MAX_WIDTH: androidx.compose.ui.unit.Dp =
    WDSpacing.s8 + WDSpacing.s8 + WDSpacing.s8 + WDSpacing.s8 + WDSpacing.s8 + WDSpacing.s8 + WDSpacing.s8 + WDSpacing.s8 + WDSpacing.s8 + WDSpacing.s8 + WDSpacing.s8 + WDSpacing.s8 + WDSpacing.s8 + WDSpacing.s8 + WDSpacing.s8
private const val EMPTY_STATE_TITLE_MAX_LINES: Int = 3
private const val EMPTY_STATE_MESSAGE_MAX_LINES: Int = 2
