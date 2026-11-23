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
import androidx.compose.foundation.lazy.LazyColumn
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.window.Dialog
import io.github.wlunc.wisdom.foundation.generated.WDRadius
import io.github.wlunc.wisdom.foundation.generated.WDSpacing
import io.github.wlunc.wisdom.foundation.generated.WDType
import io.github.wlunc.wisdom.foundation.layout.wdTouchTarget
import io.github.wlunc.wisdom.foundation.theme.WDTheme
import io.github.wlunc.wisdom.foundation.typography.toTextStyle

/** 枚举设置面板：选项直接更新 DemoSettings，关闭后详情页实时预览读取新配置。 */
@Composable
public fun DemoSettingsPanel(
    component: DemoComponentEntry,
    settings: DemoSettings,
    onSettingsChange: (DemoSettings) -> Unit,
    onDismiss: () -> Unit,
) {
    val colors = WDTheme.colors
    Dialog(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(WDRadius.xl))
                .background(colors.bgCanvas)
                .border(BorderStroke(WDSpacing.s2 / 2, colors.borderHairline), RoundedCornerShape(WDRadius.xl))
                .padding(WDSpacing.s5),
            verticalArrangement = Arrangement.spacedBy(WDSpacing.s4),
        ) {
            Text(
                component.id.rawValue + " 设置",
                style = WDType.title3.toTextStyle(),
                color = colors.textPrimary,
                modifier = Modifier.fillMaxWidth(),
                textAlign = TextAlign.Center,
            )
            LazyColumn(modifier = Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(WDSpacing.s4)) {
                val groups = component.id.settingGroups()
                items(groups.size) { groupIndex ->
                    val group = groups[groupIndex]
                    Column(verticalArrangement = Arrangement.spacedBy(WDSpacing.s2)) {
                        Text(group.title, style = WDType.footnote.toTextStyle(), color = colors.textSecondary)
                        group.options.forEach { option ->
                            DemoSettingOptionRow(option, settings, onSettingsChange)
                        }
                    }
                }
            }
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(WDSpacing.s3)) {
                DemoPanelButton("重置", "settings-reset-button", Modifier.weight(1f)) { onSettingsChange(DemoSettings()) }
                DemoPanelButton("完成", "settings-done-button", Modifier.weight(1f), primary = true, onClick = onDismiss)
            }
        }
    }
}

@Composable
private fun DemoSettingOptionRow(
    option: DemoSettingOption,
    settings: DemoSettings,
    onSettingsChange: (DemoSettings) -> Unit,
) {
    val colors = WDTheme.colors
    val selected = settings.ordinal(option.key, option.values.lastIndex)
    Column(verticalArrangement = Arrangement.spacedBy(WDSpacing.s2)) {
        Text(option.label, style = WDType.subheadline.toTextStyle(), color = colors.textPrimary)
        Row(horizontalArrangement = Arrangement.spacedBy(WDSpacing.s2)) {
            option.values.forEach { value ->
                val isSelected = value.first == selected
                Text(
                    value.second,
                    style = WDType.caption1.toTextStyle(),
                    color = if (isSelected) colors.textOnDark else colors.textSecondary,
                    textAlign = TextAlign.Center,
                    modifier = Modifier
                        .clip(RoundedCornerShape(WDRadius.full))
                        .background(if (isSelected) colors.textBrand else colors.surfaceCardSolid)
                        .clickable { onSettingsChange(settings.updated(option.key, value.first)) }
                        .wdTouchTarget()
                        .testTag("setting-button-" + option.key + "-" + value.first)
                        .semantics { role = Role.Button }
                        .padding(horizontal = WDSpacing.s3, vertical = WDSpacing.s1),
                )
            }
        }
    }
}

@Composable
private fun DemoPanelButton(
    text: String,
    tag: String,
    modifier: Modifier = Modifier,
    primary: Boolean = false,
    onClick: () -> Unit,
) {
    val colors = WDTheme.colors
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(WDRadius.md))
            .background(if (primary) colors.fillField else colors.surfaceCardSolid)
            .clickable(onClick = onClick)
            .wdTouchTarget()
            .testTag(tag)
            .semantics { role = Role.Button },
        contentAlignment = Alignment.Center,
    ) {
        Text(text, style = WDType.subheadline.toTextStyle(), color = if (primary) colors.textBrand else colors.textPrimary)
    }
}