package io.github.wlunc.wisdom.demo.catalog

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import io.github.wlunc.wisdom.components.primitives.WDIcon
import io.github.wlunc.wisdom.foundation.generated.WDIconName
import io.github.wlunc.wisdom.foundation.generated.WDRadius
import io.github.wlunc.wisdom.foundation.generated.WDSize
import io.github.wlunc.wisdom.foundation.generated.WDSpacing
import io.github.wlunc.wisdom.foundation.generated.WDType
import io.github.wlunc.wisdom.foundation.layout.wdTouchTarget
import io.github.wlunc.wisdom.foundation.theme.WDTheme
import io.github.wlunc.wisdom.foundation.tokens.brush
import io.github.wlunc.wisdom.foundation.typography.toTextStyle

/** 组件列表页：Hero + 组合场景 + 4 分类 section + footer + 顶部主题按钮。 */
@Composable
public fun DemoComponentListView(
    onComponentClick: (DemoComponentEntry) -> Unit,
    onScenarioClick: (String) -> Unit,
    onThemeClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = WDTheme.colors
    val gradients = WDTheme.gradients
    LazyColumn(
        modifier = modifier.fillMaxWidth().background(colors.bgCanvas),
        verticalArrangement = Arrangement.spacedBy(WDSpacing.s5),
    ) {
        item(key = "hero") {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = WDSpacing.s5)
                    .clip(RoundedCornerShape(WDRadius.xl))
                    .background(gradients.surface.brush())
                    .border(BorderStroke(WDSpacing.s2 / 2, colors.borderHairline), RoundedCornerShape(WDRadius.xl))
                    .padding(WDSpacing.s5),
                verticalArrangement = Arrangement.spacedBy(WDSpacing.s4),
            ) {
                Row(verticalAlignment = Alignment.Top, horizontalArrangement = Arrangement.spacedBy(WDSpacing.s4)) {
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(WDSpacing.s2)) {
                        Text("WISDOM UI", style = WDType.overline.toTextStyle(), color = colors.textOnSoft)
                        Text("组件目录", style = WDType.title1.toTextStyle(), color = colors.textOnSoft)
                        Text(
                            "按类别浏览组件，或从「组合场景」查看容器与组件的联合使用。",
                            style = WDType.subheadline.toTextStyle(),
                            color = colors.textOnSoft,
                        )
                    }
                    Box(
                        modifier = Modifier.size(WDSize.avatarXxl).clip(RoundedCornerShape(WDRadius.lg)).background(gradients.fill.brush()),
                        contentAlignment = Alignment.Center,
                    ) {
                        WDIcon(icon = WDIconName.Chore, size = WDSize.iconLg, tint = colors.textOnDark)
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(WDSpacing.s2)) {
                    DemoMetric(DemoComponentCatalog.totalCount.toString(), "已实现", Modifier.weight(1f))
                    DemoMetric(DemoCategory.entries.size.toString(), "类别", Modifier.weight(1f))
                    DemoMetric(DemoScenarioCatalog.entries.size.toString(), "组合场景", Modifier.weight(1f))
                }
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                    DemoThemeButton(onClick = onThemeClick)
                }
            }
        }
        item(key = "scenarios") {
            DemoListSectionHeader(
                icon = WDIconName.Sort,
                title = "组合场景",
                subtitle = "容器与组件的联合使用",
                count = DemoScenarioCatalog.entries.size,
                modifier = Modifier.padding(horizontal = WDSpacing.s5),
            )
            Column(
                modifier = Modifier.padding(horizontal = WDSpacing.s5),
                verticalArrangement = Arrangement.spacedBy(WDSpacing.s2),
            ) {
                DemoScenarioCatalog.entries.forEach { scenario ->
                    DemoScenarioRow(scenario, onClick = { onScenarioClick(scenario.id) })
                }
            }
        }
        DemoCategory.entries.forEach { category ->
            val categoryEntries = DemoComponentCatalog.entries(category)
            item(key = "category-" + category.rawValue) {
                if (categoryEntries.isNotEmpty()) {
                    DemoListSectionHeader(
                        icon = category.icon,
                        title = category.title,
                        subtitle = category.subtitle,
                        count = categoryEntries.size,
                        modifier = Modifier.padding(horizontal = WDSpacing.s5),
                    )
                }
            }
            items(categoryEntries, key = { entry -> "component-" + category.rawValue + "-" + entry.id.rawValue }) { entry ->
                DemoComponentRow(
                    entry = entry,
                    onClick = { onComponentClick(entry) },
                    modifier = Modifier.padding(horizontal = WDSpacing.s5),
                )
            }
        }
        item(key = "footer") {
            val footerColors = WDTheme.colors
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = WDSpacing.s5)
                    .padding(bottom = WDSpacing.s8)
                    .clip(RoundedCornerShape(WDRadius.lg))
                    .background(footerColors.surfaceCardSunken)
                    .padding(WDSpacing.s4),
                verticalArrangement = Arrangement.spacedBy(WDSpacing.s2),
            ) {
                Text("关于这个 demo", style = WDType.footnote.toTextStyle(), color = footerColors.textPrimary)
                Text(
                    "当前覆盖 M2–M6 的 37 件组件与 5 个组合场景。主题与令牌、无障碍审计视口在顶部主题入口里。",
                    style = WDType.caption1.toTextStyle(),
                    color = footerColors.textTertiary,
                )
            }
        }
    }
}

@Composable
private fun DemoMetric(value: String, label: String, modifier: Modifier = Modifier) {
    val colors = WDTheme.colors
    Column(
        modifier = modifier.clip(RoundedCornerShape(WDRadius.sm)).background(colors.surfaceCardSolid.copy(alpha = 0.72f)).padding(horizontal = WDSpacing.s3, vertical = WDSpacing.s2),
        verticalArrangement = Arrangement.spacedBy(WDSpacing.s1),
    ) {
        Text(value, style = WDType.title3.toTextStyle(), color = colors.textOnSoft)
        Text(label, style = WDType.caption1.toTextStyle(), color = colors.textOnSoft)
    }
}

@Composable
private fun DemoListSectionHeader(icon: WDIconName, title: String, subtitle: String, count: Int, modifier: Modifier = Modifier) {
    val colors = WDTheme.colors
    Row(
        modifier = modifier.fillMaxWidth().padding(bottom = WDSpacing.s3),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(WDSpacing.s3),
    ) {
        DemoIconBadge(icon)
        Column(modifier = Modifier.weight(1f)) {
            Text(title, style = WDType.title3.toTextStyle(), color = colors.textPrimary)
            Text(subtitle, style = WDType.caption1.toTextStyle(), color = colors.textSecondary)
        }
        DemoInfoPill(count.toString() + " 个")
    }
}

@Composable
private fun DemoScenarioRow(scenario: DemoScenario, onClick: () -> Unit) {
    val colors = WDTheme.colors
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(WDRadius.lg))
            .background(colors.surfaceCard)
            .border(BorderStroke(WDSpacing.s2 / 2, colors.borderHairline), RoundedCornerShape(WDRadius.lg))
            .clickable(onClick = onClick)
            .wdTouchTarget()
            .testTag("scenario-row-" + scenario.id)
            .semantics { role = Role.Button }
            .padding(WDSpacing.s4),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(WDSpacing.s4),
    ) {
        DemoIconBadge(scenario.icon)
        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(WDSpacing.s1)) {
            Row(horizontalArrangement = Arrangement.spacedBy(WDSpacing.s2), verticalAlignment = Alignment.CenterVertically) {
                Text(scenario.title, style = WDType.headline.toTextStyle(), color = colors.textPrimary)
                DemoInfoPill("场景")
            }
            Text(scenario.subtitle, style = WDType.caption1.toTextStyle(), color = colors.textSecondary, maxLines = 2, overflow = TextOverflow.Ellipsis)
        }
        WDIcon(icon = WDIconName.Disclose, size = WDSize.iconSm, tint = colors.textTertiary)
    }
}

@Composable
private fun DemoComponentRow(entry: DemoComponentEntry, onClick: () -> Unit, modifier: Modifier = Modifier) {
    val colors = WDTheme.colors
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(WDRadius.lg))
            .background(colors.surfaceCard)
            .border(BorderStroke(WDSpacing.s2 / 2, colors.borderHairline), RoundedCornerShape(WDRadius.lg))
            .clickable(onClick = onClick)
            .wdTouchTarget()
            .testTag("component-row-" + entry.id.rawValue)
            .semantics { role = Role.Button }
            .padding(WDSpacing.s4),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(WDSpacing.s4),
    ) {
        DemoIconBadge(entry.icon)
        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(WDSpacing.s1)) {
            Row(horizontalArrangement = Arrangement.spacedBy(WDSpacing.s2), verticalAlignment = Alignment.CenterVertically) {
                Text(entry.id.rawValue, style = WDType.headline.toTextStyle(), color = colors.textPrimary)
                if (entry.hasEnumSettings) DemoInfoPill("可配置")
            }
            Text(entry.summary, style = WDType.caption1.toTextStyle(), color = colors.textSecondary, maxLines = 2, overflow = TextOverflow.Ellipsis)
        }
        WDIcon(icon = WDIconName.Disclose, size = WDSize.iconSm, tint = colors.textTertiary)
    }
}

@Composable
private fun DemoThemeButton(onClick: () -> Unit) {
    val colors = WDTheme.colors
    Box(
        modifier = Modifier
            .size(WDSize.touchTargetMin)
            .clip(RoundedCornerShape(WDRadius.md))
            .background(colors.surfaceTint)
            .clickable(onClick = onClick)
            .wdTouchTarget()
            .testTag("theme-button")
            .semantics { role = Role.Button },
        contentAlignment = Alignment.Center,
    ) {
        WDIcon(icon = WDIconName.Photo, size = WDSize.iconLg, tint = colors.textOnSoft, contentDescription = "主题与令牌")
    }
}
