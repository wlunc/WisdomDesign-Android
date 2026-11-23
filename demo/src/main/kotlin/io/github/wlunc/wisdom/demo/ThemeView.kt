package io.github.wlunc.wisdom.demo

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import io.github.wlunc.wisdom.demo.theme.DemoLaunchCounter
import io.github.wlunc.wisdom.foundation.generated.WDColors
import io.github.wlunc.wisdom.foundation.generated.WDRadius
import io.github.wlunc.wisdom.foundation.generated.WDSize
import io.github.wlunc.wisdom.foundation.generated.WDSpacing
import io.github.wlunc.wisdom.foundation.generated.WDType
import io.github.wlunc.wisdom.foundation.theme.WDTheme
import io.github.wlunc.wisdom.foundation.typography.toTextStyle

private data class DemoTypeSample(
    val name: String,
    val style: TextStyle,
    val zh: String,
    val en: String,
)

private val TYPE_SAMPLES: List<DemoTypeSample> = listOf(
    DemoTypeSample("largeTitle", WDType.largeTitle.toTextStyle(), " wisdom 组件画廊", "Wisdom Gallery"),
    DemoTypeSample("title1", WDType.title1.toTextStyle(), "标题一", "Title One"),
    DemoTypeSample("title2", WDType.title2.toTextStyle(), "标题二", "Title Two"),
    DemoTypeSample("title3", WDType.title3.toTextStyle(), "标题三", "Title Three"),
    DemoTypeSample("headline", WDType.headline.toTextStyle(), "重点内容", "Headline"),
    DemoTypeSample("body", WDType.body.toTextStyle(), "正文内容用于承载主要信息", "Body text carries primary content"),
    DemoTypeSample("callout", WDType.callout.toTextStyle(), "注释文字", "Callout"),
    DemoTypeSample("subheadline", WDType.subheadline.toTextStyle(), "副标题", "Subheadline"),
    DemoTypeSample("footnote", WDType.footnote.toTextStyle(), "脚注文字", "Footnote"),
    DemoTypeSample("caption1", WDType.caption1.toTextStyle(), "说明文字一", "Caption One"),
    DemoTypeSample("caption2", WDType.caption2.toTextStyle(), "说明文字二", "Caption Two"),
    DemoTypeSample("overline", WDType.overline.toTextStyle(), "眉标文字", "OVERLINE"),
)

private val COLOR_SLOTS: List<Pair<String, WDColors.() -> Color>> = listOf(
    "bgCanvas" to { bgCanvas },
    "bgGrouped" to { bgGrouped },
    "surfaceCard" to { surfaceCard },
    "surfaceCardSolid" to { surfaceCardSolid },
    "surfaceCardSunken" to { surfaceCardSunken },
    "surfaceTint" to { surfaceTint },
    "surfaceGlass" to { surfaceGlass },
    "surfaceGlassStrong" to { surfaceGlassStrong },
    "textPrimary" to { textPrimary },
    "textSecondary" to { textSecondary },
    "textTertiary" to { textTertiary },
    "textDisabled" to { textDisabled },
    "textOnLightPrimary" to { textOnLightPrimary },
    "textOnLightSecondary" to { textOnLightSecondary },
    "textOnLightTertiary" to { textOnLightTertiary },
    "textOnSoft" to { textOnSoft },
    "textOnFill" to { textOnFill },
    "textOnDark" to { textOnDark },
    "textBrand" to { textBrand },
    "borderHairline" to { borderHairline },
    "borderHairlineStrong" to { borderHairlineStrong },
    "borderGlassTop" to { borderGlassTop },
    "fillField" to { fillField },
    "fillPressed" to { fillPressed },
    "statusSuccess" to { statusSuccess },
    "statusInfo" to { statusInfo },
    "statusWarning" to { statusWarning },
    "statusDanger" to { statusDanger },
    "statusSoftSuccess" to { statusSoftSuccess },
    "statusSoftInfo" to { statusSoftInfo },
    "statusSoftWarning" to { statusSoftWarning },
    "statusSoftDanger" to { statusSoftDanger },
)

/** 主题 scheme 切换 + launchCount + WDType/WDColors 令牌画廊。 */
@Composable
public fun DemoThemeView(
    darkTheme: Boolean,
    onSchemeChange: (Boolean) -> Unit,
    onBack: () -> Unit,
    onAuditClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val launchCount by DemoLaunchCounter.launchCount.collectAsStateWithLifecycle()
    val colors = WDTheme.colors
    val schemeLabel = if (darkTheme) "dark" else "light"

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(colors.bgCanvas)
            .semantics { contentDescription = "主题与令牌" },
        contentPadding = PaddingValues(
            horizontal = WDSpacing.s5,
            vertical = WDSpacing.s6,
        ),
        verticalArrangement = Arrangement.spacedBy(WDSpacing.s5),
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text("主题与令牌", style = WDType.title2.toTextStyle(), color = colors.textPrimary)
                Text(
                    text = "返回",
                    style = WDType.callout.toTextStyle(),
                    color = colors.textBrand,
                    modifier = Modifier
                        .clickable(onClick = onBack)
                        .padding(WDSpacing.s3)
                        .testTag("theme-back-button")
                        .semantics { contentDescription = "返回目录" },
                )
            }
        }

        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(colors.surfaceCard, RoundedCornerShape(WDRadius.md))
                    .padding(WDSpacing.s5),
                verticalArrangement = Arrangement.spacedBy(WDSpacing.s4),
            ) {
                Text("运行时 scheme", style = WDType.headline.toTextStyle(), color = colors.textPrimary)
                Text(
                    text = "当前 scheme：$schemeLabel",
                    style = WDType.body.toTextStyle(),
                    color = colors.textSecondary,
                    modifier = Modifier.testTag("scheme-label").semantics {
                        contentDescription = "当前 scheme：$schemeLabel"
                    },
                )
                Row(
                    horizontalArrangement = Arrangement.spacedBy(WDSpacing.s3),
                    modifier = Modifier.testTag("scheme-picker"),
                ) {
                    SchemeOption(
                        label = "light",
                        selected = !darkTheme,
                        color = colors.textBrand,
                        onClick = { onSchemeChange(false) },
                    )
                    SchemeOption(
                        label = "dark",
                        selected = darkTheme,
                        color = colors.textBrand,
                        onClick = { onSchemeChange(true) },
                    )
                }
                Text(
                    text = "启动次数：$launchCount",
                    style = WDType.callout.toTextStyle(),
                    color = colors.textSecondary,
                    modifier = Modifier.testTag("launch-count").semantics {
                        contentDescription = "启动次数：$launchCount"
                    },
                )
                Text(
                    text = "打开无障碍审计视口",
                    style = WDType.callout.toTextStyle(),
                    color = colors.textBrand,
                    modifier = Modifier
                        .clickable(onClick = onAuditClick)
                        .padding(WDSpacing.s3)
                        .testTag("audit-viewport-link")
                        .semantics { contentDescription = "打开无障碍审计视口" },
                )
            }
        }

        item {
            Text("Typography · 12 字阶", style = WDType.title3.toTextStyle(), color = colors.textPrimary)
        }

        items(TYPE_SAMPLES.size) { index ->
            val sample = TYPE_SAMPLES[index]
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(colors.surfaceCard, RoundedCornerShape(WDRadius.sm))
                    .padding(horizontal = WDSpacing.s4, vertical = WDSpacing.s3),
                verticalArrangement = Arrangement.spacedBy(WDSpacing.s1),
            ) {
                Text(
                    text = sample.name,
                    style = WDType.caption2.toTextStyle(),
                    color = colors.textTertiary,
                )
                BasicText(text = sample.zh, style = sample.style.copy(color = colors.textPrimary))
                BasicText(text = sample.en, style = sample.style.copy(color = colors.textSecondary))
            }
        }

        item {
            Text("Colors · 32 色槽", style = WDType.title3.toTextStyle(), color = colors.textPrimary)
        }

        items(COLOR_SLOTS.size / 2) { row ->
            Row(horizontalArrangement = Arrangement.spacedBy(WDSpacing.s3)) {
                ColorSlot(COLOR_SLOTS[row * 2], colors)
                ColorSlot(COLOR_SLOTS[row * 2 + 1], colors)
            }
        }
    }
}

@Composable
private fun SchemeOption(label: String, selected: Boolean, color: Color, onClick: () -> Unit) {
    val labelColor = if (selected) color else color.copy(alpha = 0.6f)
    Text(
        text = label,
        style = WDType.callout.toTextStyle().copy(
            color = labelColor,
            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
        ),
        modifier = Modifier
            .clickable(onClick = onClick)
            .background(
                color = color.copy(alpha = if (selected) 0.12f else 0.04f),
                shape = RoundedCornerShape(WDRadius.xs),
            )
            .padding(horizontal = WDSpacing.s5, vertical = WDSpacing.s3)
            .testTag("scheme-picker-$label")
            .semantics { contentDescription = "scheme $label" },
    )
}

@Composable
private fun ColorSlot(slot: Pair<String, WDColors.() -> Color>, colors: WDColors) {
    val (name, colorProvider) = slot
    val color = colors.colorProvider()
    Row(
        modifier = Modifier
            .background(colors.surfaceCard, RoundedCornerShape(WDRadius.sm))
            .padding(WDSpacing.s2),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(WDSpacing.s2),
    ) {
        Box(
            modifier = Modifier
                .size(WDSize.iconLg)
                .background(color, RoundedCornerShape(WDRadius.xs))
                .semantics { contentDescription = "色槽 $name" },
        )
        Text(
            text = name,
            style = WDType.caption2.toTextStyle(),
            color = colors.textSecondary,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
        )
    }
}
