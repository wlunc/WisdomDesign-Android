package io.github.wlunc.wisdom.demo.previews.input

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import io.github.wlunc.wisdom.demo.catalog.DemoSettingKeys
import io.github.wlunc.wisdom.demo.catalog.DemoSettings
import io.github.wlunc.wisdom.components.composites.WDAssigneePicker.WDAssigneePicker
import io.github.wlunc.wisdom.components.composites.WDAssigneePicker.WDAssigneePickerItem
import io.github.wlunc.wisdom.components.composites.WDAssigneePicker.WDAssigneePickerSize
import io.github.wlunc.wisdom.components.composites.WDAssigneePicker.WDAssigneePickerUnassigned
import io.github.wlunc.wisdom.components.composites.WDDatePicker.WDDatePicker
import io.github.wlunc.wisdom.components.composites.WDDatePicker.WDDatePickerMode
import io.github.wlunc.wisdom.components.composites.WDDatePicker.WDDatePickerQuickOption
import io.github.wlunc.wisdom.components.composites.WDPicker.WDPicker
import io.github.wlunc.wisdom.components.composites.WDPicker.WDPickerOption
import io.github.wlunc.wisdom.components.composites.WDPicker.WDPickerStyle
import io.github.wlunc.wisdom.components.composites.WDSegmentedControl.WDSegmentedControl
import io.github.wlunc.wisdom.components.composites.WDSegmentedControl.WDSegmentedControlItem
import io.github.wlunc.wisdom.components.composites.WDSegmentedControl.WDSegmentedControlStyle
import io.github.wlunc.wisdom.components.primitives.WDAvatar.WDAvatarValue
import io.github.wlunc.wisdom.foundation.generated.WDSpacing
import io.github.wlunc.wisdom.foundation.generated.WDType
import io.github.wlunc.wisdom.foundation.theme.WDTheme
import io.github.wlunc.wisdom.foundation.typography.toTextStyle

@Composable
private fun DemoCaption(text: String, modifier: Modifier = Modifier) {
    BasicText(
        text = text,
        style = WDType.caption1.toTextStyle().copy(color = WDTheme.colors.textTertiary),
        modifier = modifier,
    )
}

/** 读枚举档：缺失 key → 库默认档 ordinal；越界 → clamp 到 values().lastIndex。 */
private fun demoOrdinal(settings: DemoSettings, key: String, fallback: Int, lastIndex: Int): Int =
    settings.enums[key]?.coerceIn(0, lastIndex.coerceAtLeast(0)) ?: fallback

private val demoAssigneeItems = listOf(
    WDAssigneePickerItem("mom", WDAvatarValue.label("妈"), "妈妈", "妈妈"),
    WDAssigneePickerItem("dad", WDAvatarValue.label("爸"), "爸爸", "爸爸"),
    WDAssigneePickerItem("li", WDAvatarValue.label("李"), "小李", "小李"),
    WDAssigneePickerItem("wang", WDAvatarValue.label("王"), "王阿姨", "王阿姨"),
    WDAssigneePickerItem("zhang", WDAvatarValue.label("张"), "张三", "张三"),
    WDAssigneePickerItem("zhao", WDAvatarValue.label("赵"), "赵六", "赵六", isEnabled = false, unavailableReason = "已离开"),
    WDAssigneePickerItem("chen", WDAvatarValue.label("陈"), "陈七", "陈七"),
    WDAssigneePickerItem("liu", WDAvatarValue.label("刘"), "刘八", "刘八"),
)

@Composable
public fun DemoSegmentedControlPreview(modifier: Modifier = Modifier, settings: DemoSettings = DemoSettings()) {
    val styles = WDSegmentedControlStyle.entries
    val style = styles[demoOrdinal(settings, DemoSettingKeys.SegmentStyle, WDSegmentedControlStyle.Solid.ordinal, styles.lastIndex)]
    var selection by remember { mutableStateOf("today") }
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(WDSpacing.s3)) {
        WDSegmentedControl(
            items = listOf(
                WDSegmentedControlItem("today", "今天"),
                WDSegmentedControlItem("week", "本周"),
                WDSegmentedControlItem("all", "全部"),
            ),
            selection = selection,
            onSelectionChange = { selection = it },
            style = style,
        )
        DemoCaption(text = "当前：" + selection)
    }
}

@Composable
public fun DemoPickerPreview(modifier: Modifier = Modifier, settings: DemoSettings = DemoSettings()) {
    val styles = WDPickerStyle.entries
    val style = styles[demoOrdinal(settings, DemoSettingKeys.PickerStyle, WDPickerStyle.Menu.ordinal, styles.lastIndex)]
    var selection by remember { mutableStateOf<String?>("chore") }
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(WDSpacing.s3)) {
        WDPicker(
            selection = selection,
            onSelectionChange = { selection = it },
            label = "分类",
            options = listOf(
                WDPickerOption("chore", "家务"),
                WDPickerOption("task", "任务"),
                WDPickerOption("travel", "出行"),
            ),
            placeholder = "请选择",
            style = style,
        )
        DemoCaption(text = "当前：" + (selection ?: "未选"))
    }
}

@Composable
public fun DemoDatePickerPreview(modifier: Modifier = Modifier, settings: DemoSettings = DemoSettings()) {
    val modes = WDDatePickerMode.entries
    val mode = modes[demoOrdinal(settings, DemoSettingKeys.DatePickerMode, WDDatePickerMode.Date.ordinal, modes.lastIndex)]
    val now = remember { System.currentTimeMillis() }
    val day = 24L * 60 * 60 * 1000
    var date by remember { mutableStateOf<Long?>(now) }
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(WDSpacing.s3)) {
        WDDatePicker(
            date = date,
            onDateChange = { date = it },
            label = if (mode == WDDatePickerMode.Time) "提醒时间" else "截止日期",
            mode = mode,
            placeholder = "请选择日期",
            quickOptions = if (mode == WDDatePickerMode.Date) listOf(
                WDDatePickerQuickOption("today", "今天", now),
                WDDatePickerQuickOption("tomorrow", "明天", now + day),
            ) else emptyList(),
            showsClearButton = true,
            clearAccessibilityLabel = "清除日期",
        )
        DemoCaption(text = "选择：" + (date?.toString() ?: "未选"))
    }
}

@Composable
public fun DemoAssigneePickerPreview(modifier: Modifier = Modifier, settings: DemoSettings = DemoSettings()) {
    val sizes = WDAssigneePickerSize.entries
    val size = sizes[demoOrdinal(settings, DemoSettingKeys.AssigneePickerSize, WDAssigneePickerSize.Standard.ordinal, sizes.lastIndex)]
    var single by remember { mutableStateOf<String?>("mom") }
    var multi by remember { mutableStateOf<Set<String>>(setOf("mom", "dad")) }
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(WDSpacing.s5)) {
        WDAssigneePicker(
            selection = single,
            onSelectionChange = { single = it },
            label = "指派给",
            items = demoAssigneeItems,
            unassigned = WDAssigneePickerUnassigned("未指派", "未指派"),
            size = size,
            positionText = { index, total -> "第 " + index + " 项，共 " + total + " 项" },
        )
        WDAssigneePicker(
            selection = multi,
            onSelectionChange = { multi = it },
            label = "参与人（多选）",
            items = demoAssigneeItems,
            size = size,
        )
        DemoCaption(text = "单选：" + (single ?: "未指派") + " · 多选：" + multi.size + " 人")
    }
}
