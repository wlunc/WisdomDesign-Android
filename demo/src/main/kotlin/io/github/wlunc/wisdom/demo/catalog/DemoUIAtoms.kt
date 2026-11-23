package io.github.wlunc.wisdom.demo.catalog

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import io.github.wlunc.wisdom.components.primitives.WDIcon
import io.github.wlunc.wisdom.foundation.generated.WDIconName
import io.github.wlunc.wisdom.foundation.generated.WDRadius
import io.github.wlunc.wisdom.foundation.generated.WDSize
import io.github.wlunc.wisdom.foundation.generated.WDSpacing
import io.github.wlunc.wisdom.foundation.generated.WDType
import io.github.wlunc.wisdom.foundation.icons.WDIconSize
import io.github.wlunc.wisdom.foundation.icons.dp
import io.github.wlunc.wisdom.foundation.theme.WDTheme
import io.github.wlunc.wisdom.foundation.tokens.brush
import io.github.wlunc.wisdom.foundation.typography.toTextStyle

/** 详情页标题 / 分区 / 胶囊等通用原子。 */
@Composable
public fun DemoSection(
    title: String,
    subtitle: String? = null,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    val colors = WDTheme.colors
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(WDRadius.xl))
            .background(colors.surfaceCard)
            .border(BorderStroke(WDSpacing.s2 / 2, colors.borderHairline), RoundedCornerShape(WDRadius.xl))
            .padding(WDSpacing.s5),
        verticalArrangement = Arrangement.spacedBy(WDSpacing.s4),
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(WDSpacing.s1)) {
            Text(text = title, style = WDType.title3.toTextStyle(), color = colors.textPrimary)
            if (!subtitle.isNullOrBlank()) {
                Text(text = subtitle, style = WDType.caption1.toTextStyle(), color = colors.textSecondary)
            }
        }
        content()
    }
}

/** 实时预览画布：分组底色 + 品牌渐变角，保证玻璃档位可辨识。 */
@Composable
public fun DemoPreviewCanvas(
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    val colors = WDTheme.colors
    val gradients = WDTheme.gradients
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(WDSize.rowHeightComfortable * 2 + WDSpacing.s8)
            .clip(RoundedCornerShape(WDRadius.lg))
            .background(colors.bgGrouped),
    ) {
        Box(
            modifier = Modifier
                .size(WDSize.avatarXxl * 2)
                .align(Alignment.TopEnd)
                .background(gradients.surface.brush(), CircleShape),
        )
        Box(
            modifier = Modifier
                .matchParentSize()
                .padding(WDSpacing.s5),
            contentAlignment = Alignment.Center,
        ) {
            content()
        }
    }
}

/** 当前配置摘要小胶囊，testTag 为 config-chip-{index}。 */
@Composable
public fun DemoConfigChips(values: List<String>, modifier: Modifier = Modifier) {
    val colors = WDTheme.colors
    val scroll = rememberScrollState()
    Row(
        modifier = modifier
            .fillMaxWidth()
            .horizontalScroll(scroll),
        horizontalArrangement = Arrangement.spacedBy(WDSpacing.s2),
    ) {
        values.forEachIndexed { index, value ->
            Text(
                text = value,
                style = WDType.caption1.toTextStyle(),
                color = colors.textOnSoft,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier
                    .clip(RoundedCornerShape(WDRadius.full))
                    .background(colors.surfaceTint)
                    .padding(horizontal = WDSpacing.s3, vertical = WDSpacing.s1)
                    .semantics { contentDescription = "配置：$value" },
            )
        }
    }
}

/** 列表 / 详情头部的信息胶囊。 */
@Composable
public fun DemoInfoPill(text: String, modifier: Modifier = Modifier) {
    val colors = WDTheme.colors
    Text(
        text = text,
        style = WDType.caption1.toTextStyle(),
        color = colors.textOnSoft,
        modifier = modifier
            .clip(RoundedCornerShape(WDRadius.full))
            .background(colors.surfaceTint)
            .padding(horizontal = WDSpacing.s3, vertical = WDSpacing.s1),
    )
}

/** 详情分区中的小圆点。 */
@Composable
public fun DemoBullet() {
    Box(
        modifier = Modifier
            .size(WDSpacing.s2 + WDSpacing.s1)
            .clip(CircleShape)
            .background(WDTheme.colors.textBrand),
    )
}

/** 一组示例行共用的白色底座。 */
@Composable
public fun DemoRowGroup(content: @Composable () -> Unit) {
    val colors = WDTheme.colors
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(WDRadius.md))
            .background(colors.surfaceCardSolid)
            .border(BorderStroke(WDSpacing.s2 / 2, colors.borderHairline), RoundedCornerShape(WDRadius.md)),
    ) {
        content()
    }
}

/** 组件图标底座：统一 42dp 视觉块。 */
@Composable
public fun DemoIconBadge(icon: WDIconName, size: WDIconSize = WDIconSize.Md) {
    val colors = WDTheme.colors
    Box(
        modifier = Modifier
            .size(WDSize.avatarLg + WDSpacing.s2)
            .clip(RoundedCornerShape(WDRadius.sm))
            .background(colors.surfaceTint),
        contentAlignment = Alignment.Center,
    ) {
        WDIcon(icon = icon, size = size.dp, tint = colors.textOnSoft)
    }
}