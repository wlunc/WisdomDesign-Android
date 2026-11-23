package io.github.wlunc.wisdom.demo.previews.structure

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import io.github.wlunc.wisdom.components.composites.WDFormRow.WDFormRow
import io.github.wlunc.wisdom.components.composites.WDFormRow.WDFormRowLayout
import io.github.wlunc.wisdom.components.primitives.WDCheckbox.WDCheckbox
import io.github.wlunc.wisdom.components.primitives.WDDivider.WDDivider
import io.github.wlunc.wisdom.components.primitives.WDDivider.WDDividerStyle
import io.github.wlunc.wisdom.components.primitives.WDIcon
import io.github.wlunc.wisdom.components.primitives.WDListRow.WDListRow
import io.github.wlunc.wisdom.components.primitives.WDListSection.WDListSection
import io.github.wlunc.wisdom.components.primitives.WDListSection.WDListSectionAction
import io.github.wlunc.wisdom.components.primitives.WDListSection.WDListSectionItemID
import io.github.wlunc.wisdom.components.primitives.WDSwitch.WDSwitch
import io.github.wlunc.wisdom.demo.catalog.DemoSettings
import io.github.wlunc.wisdom.foundation.generated.WDIconName
import io.github.wlunc.wisdom.foundation.generated.WDSize
import io.github.wlunc.wisdom.foundation.generated.WDSpacing
import io.github.wlunc.wisdom.foundation.generated.WDType
import io.github.wlunc.wisdom.foundation.theme.WDTheme
import io.github.wlunc.wisdom.foundation.typography.toTextStyle

@Composable
private fun DemoActionText(text: String, onClick: () -> Unit, modifier: Modifier = Modifier) {
    BasicText(
        text = text,
        modifier = modifier.clickable(onClickLabel = text, onClick = onClick),
        style = WDType.caption1.toTextStyle().copy(color = WDTheme.colors.textBrand),
    )
}

@Composable
fun DemoDividerPreview(modifier: Modifier = Modifier, settings: DemoSettings = DemoSettings()) {
    var inset by remember { mutableStateOf(false) }
    val style = if (inset) WDDividerStyle.Inset else WDDividerStyle.Full
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(WDSpacing.s3),
    ) {
        BasicText(
            "上方内容",
            style = WDType.subheadline.toTextStyle().copy(color = WDTheme.colors.textSecondary),
        )
        WDDivider(style = style)
        BasicText(
            "下方内容",
            style = WDType.subheadline.toTextStyle().copy(color = WDTheme.colors.textSecondary),
        )
        DemoActionText(
            if (inset) "当前：内缩分隔线（点我切换通栏）" else "当前：通栏分隔线（点我切换内缩）",
            onClick = { inset = !inset },
            modifier = Modifier.padding(top = WDSpacing.s3),
        )
    }
}

private data class DemoSectionTask(val id: Int, val title: String, val subtitle: String)

@Composable
fun DemoListSectionPreview(modifier: Modifier = Modifier, settings: DemoSettings = DemoSettings()) {
    val items = listOf(
        DemoSectionTask(1, "整理储物间", "今天 18:00 前"),
        DemoSectionTask(2, "擦窗", "已完成"),
        DemoSectionTask(3, "更换床单", "明天"),
    )
    var selection by remember {
        mutableStateOf(setOf(WDListSectionItemID(items[1])))
    }
    var headerActionCount by remember { mutableIntStateOf(0) }
    WDListSection<DemoSectionTask>(
        items = items,
        selection = selection,
        onSelectionChange = { selection = it },
        header = "今天",
        headerAction = WDListSectionAction("全部（$headerActionCount）") { headerActionCount += 1 },
        modifier = modifier.fillMaxWidth(),
        row = { item, context ->
            WDListRow(
                title = item.title,
                subtitle = item.subtitle,
                leading = { WDIcon(WDIconName.Task, contentDescription = "家务任务", size = WDSize.iconLg) },
                onClick = {
                    val id = WDListSectionItemID(item)
                    selection = if (id in selection) selection - id else selection + id
                },
                selected = context.isSelected,
                showsSeparator = !context.isLast,
            )
        },
        footer = {
            BasicText(
                "共 ${items.size} 项 · 已选 ${selection.size} 项（点击行切换选择）",
                style = WDType.footnote.toTextStyle().copy(color = WDTheme.colors.textSecondary),
            )
        },
    )
}

@Composable
fun DemoFormRowPreview(modifier: Modifier = Modifier, settings: DemoSettings = DemoSettings()) {
    val layouts = WDFormRowLayout.entries.toTypedArray()
    val ordinal = settings.enums["formRow.layout"] ?: 0
    val layout = layouts[ordinal.coerceIn(0, layouts.lastIndex)]
    var checked by remember { mutableStateOf(true) }
    var enabled by remember { mutableStateOf(true) }
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(WDSpacing.s5),
    ) {
        WDFormRow(
            label = "每日提醒",
            modifier = Modifier.fillMaxWidth(),
            layout = layout,
            helper = "开启后会在每天 09:00 提醒",
        ) {
            WDSwitch(on = checked, label = "每日提醒", onCheckedChange = { checked = it })
        }
        WDFormRow(
            label = "共享给家人",
            modifier = Modifier.fillMaxWidth(),
            layout = layout,
            error = if (enabled) null else "至少保留一位成员可见",
        ) {
            WDCheckbox(checked = enabled, onCheckedChange = { enabled = it }, label = "共享给家人")
        }
        BasicText(
            "布局：$layout（由设置面板切换 formRow.layout）",
            style = WDType.caption1.toTextStyle().copy(color = WDTheme.colors.textSecondary),
        )
    }
}
