package io.github.wlunc.wisdom.demo.catalog

import io.github.wlunc.wisdom.components.composites.WDDatePicker.WDDatePickerMode
import io.github.wlunc.wisdom.components.composites.WDFAB.WDFABShape
import io.github.wlunc.wisdom.components.composites.WDFAB.WDFABSize
import io.github.wlunc.wisdom.components.composites.WDFormRow.WDFormRowLayout
import io.github.wlunc.wisdom.components.composites.WDNavigationBar.WDNavigationBarMode
import io.github.wlunc.wisdom.components.composites.WDNavigationBar.WDNavigationBarStyle
import io.github.wlunc.wisdom.components.composites.WDPicker.WDPickerStyle
import io.github.wlunc.wisdom.components.composites.WDAssigneePicker.WDAssigneePickerSize
import io.github.wlunc.wisdom.components.composites.WDSegmentedControl.WDSegmentedControlStyle
import io.github.wlunc.wisdom.components.primitives.WDButtonSize
import io.github.wlunc.wisdom.components.primitives.WDButtonVariant
import io.github.wlunc.wisdom.components.primitives.WDCard.WDCardStyle
import io.github.wlunc.wisdom.components.primitives.WDChip.WDChipSize
import io.github.wlunc.wisdom.components.primitives.WDStepper.WDStepperSize
import io.github.wlunc.wisdom.components.primitives.WDTextField.WDTextFieldVariant
import io.github.wlunc.wisdom.components.primitives.WDAvatarStack.WDAvatarStackSize
import io.github.wlunc.wisdom.foundation.generated.WDIconName
import io.github.wlunc.wisdom.foundation.icons.WDIconSize

/** 设置面板的一组选项。 */
public data class DemoSettingGroup(
    public val title: String,
    public val options: List<DemoSettingOption>,
)

/** 一个枚举设置项：value 是 ordinal，label 是设置面板与 chips 共用文案。 */
public data class DemoSettingOption(
    public val key: String,
    public val label: String,
    public val values: List<Pair<Int, String>>,
) {
    public fun titleFor(ordinal: Int): String = values.firstOrNull { it.first == ordinal }?.second ?: values.firstOrNull()?.second.orEmpty()
}

private fun enumValues(values: Iterable<Enum<*>>, names: List<String>): List<Pair<Int, String>> {
    val list = values.toList()
    return list.indices.map { it to (names.getOrNull(it) ?: list[it].name) }
}

private fun intValues(vararg labels: String): List<Pair<Int, String>> = labels.indices.map { it to labels[it] }

private val iconValues: List<Pair<Int, String>> =
    WDIconName.entries.indices.map { it to WDIconName.entries[it].name }

/** 按组件返回设置分组；无枚举设置的组件返回空表。 */
public fun DemoComponentId.settingGroups(): List<DemoSettingGroup> = when (this) {
    DemoComponentId.Button -> listOf(
        DemoSettingGroup("外观", listOf(
            DemoSettingOption(DemoSettingKeys.ButtonVariant, "变体", enumValues(WDButtonVariant.entries, listOf("填充", "柔色", "玻璃", "描边", "纯文字", "破坏性"))),
            DemoSettingOption(DemoSettingKeys.ButtonSize, "尺寸", enumValues(WDButtonSize.entries, listOf("小 · 32", "中 · 44", "大 · 52"))),
        ))
    )
    DemoComponentId.IconButton -> listOf(
        DemoSettingGroup("外观", listOf(
            DemoSettingOption(DemoSettingKeys.IconButtonVariant, "变体", listOf(0 to "纯图标", 1 to "实底", 2 to "柔色", 3 to "玻璃", 4 to "描边")),
            DemoSettingOption(DemoSettingKeys.IconButtonSize, "尺寸", enumValues(WDButtonSize.entries, listOf("小 · 32", "中 · 44", "大 · 52"))),
        )),
        DemoSettingGroup("图标", listOf(DemoSettingOption(DemoSettingKeys.IconButtonIcon, "语义名", iconValues))),
    )
    DemoComponentId.TextField -> listOf(
        DemoSettingGroup("外观", listOf(DemoSettingOption(DemoSettingKeys.TextFieldVariant, "形态", enumValues(WDTextFieldVariant.entries, listOf("内嵌", "描边", "玻璃"))))),
    )
    DemoComponentId.Card -> listOf(
        DemoSettingGroup("外观", listOf(DemoSettingOption(DemoSettingKeys.CardStyle, "样式", enumValues(WDCardStyle.entries, listOf("浮起", "描边", "玻璃", "下沉", "媒体"))))),
    )
    DemoComponentId.ListRow -> listOf(
        DemoSettingGroup("槽位", listOf(
            DemoSettingOption(DemoSettingKeys.ListRowLeading, "前导", intValues("无", "图标底座", "头像", "勾选框", "单选圆点")),
            DemoSettingOption(DemoSettingKeys.ListRowTrailing, "尾部", intValues("无", "值文本", "徽标", "头像", "箭头")),
        )),
    )
    DemoComponentId.Icon -> listOf(
        DemoSettingGroup("语义与尺寸", listOf(
            DemoSettingOption(DemoSettingKeys.IconName, "语义名", iconValues),
            DemoSettingOption(DemoSettingKeys.IconSize, "尺寸", enumValues(WDIconSize.entries, listOf("小 16", "中 20", "大 24", "特大 28"))),
        )),
    )
    DemoComponentId.SearchField -> listOf(DemoSettingGroup("形态", listOf(DemoSettingOption(DemoSettingKeys.SearchFieldCancel, "取消按钮", intValues("标准", "带取消")))))
    DemoComponentId.Slider -> listOf(DemoSettingGroup("刻度", listOf(DemoSettingOption(DemoSettingKeys.SliderStep, "步长", intValues("连续", "带刻度")))))
    DemoComponentId.Stepper -> listOf(DemoSettingGroup("档位", listOf(DemoSettingOption(DemoSettingKeys.StepperSize, "尺寸", enumValues(WDStepperSize.entries, listOf("标准", "紧凑"))))))
    DemoComponentId.Chip -> listOf(DemoSettingGroup("档位", listOf(DemoSettingOption(DemoSettingKeys.ChipSize, "尺寸", enumValues(WDChipSize.entries, listOf("标准", "紧凑"))))))
    DemoComponentId.AvatarStack -> listOf(DemoSettingGroup("档位", listOf(DemoSettingOption(DemoSettingKeys.AvatarStackSize, "尺寸", enumValues(WDAvatarStackSize.entries, listOf("小", "中"))))))
    DemoComponentId.SegmentedControl -> listOf(DemoSettingGroup("外观", listOf(DemoSettingOption(DemoSettingKeys.SegmentStyle, "样式", enumValues(WDSegmentedControlStyle.entries, listOf("玻璃", "实底"))))))
    DemoComponentId.Picker -> listOf(DemoSettingGroup("外观", listOf(DemoSettingOption(DemoSettingKeys.PickerStyle, "样式", enumValues(WDPickerStyle.entries, listOf("菜单", "滚轮", "内联"))))))
    DemoComponentId.DatePicker -> listOf(DemoSettingGroup("模式", listOf(DemoSettingOption(DemoSettingKeys.DatePickerMode, "模式", enumValues(WDDatePickerMode.entries, listOf("日期", "时间", "日期 + 时间"))))))
    DemoComponentId.FormRow -> listOf(DemoSettingGroup("布局", listOf(DemoSettingOption(DemoSettingKeys.FormRowLayout, "布局", enumValues(WDFormRowLayout.entries, listOf("左右", "上下"))))))
    DemoComponentId.NavigationBar -> listOf(
        DemoSettingGroup("导航", listOf(
            DemoSettingOption(DemoSettingKeys.NavMode, "模式", enumValues(WDNavigationBarMode.entries, listOf("内联", "标准", "大标题"))),
            DemoSettingOption(DemoSettingKeys.NavStyle, "样式", enumValues(WDNavigationBarStyle.entries, listOf("透明", "玻璃"))),
        )),
    )
    DemoComponentId.TabBar -> listOf(DemoSettingGroup("角标", listOf(DemoSettingOption(DemoSettingKeys.TabBadge, "显示", intValues("无角标", "带角标")))))
    DemoComponentId.Toolbar -> listOf(DemoSettingGroup("容量", listOf(DemoSettingOption(DemoSettingKeys.ToolbarOverflow, "项目数", intValues("4 项", "9 项（更多）")))))
    DemoComponentId.Fab -> listOf(
        DemoSettingGroup("外观", listOf(
            DemoSettingOption(DemoSettingKeys.FabSize, "尺寸", enumValues(WDFABSize.entries, listOf("小", "标准", "大"))),
            DemoSettingOption(DemoSettingKeys.FabShape, "形态", enumValues(WDFABShape.entries, listOf("圆角方", "圆形"))),
            DemoSettingOption(DemoSettingKeys.FabExpandable, "行为", intValues("主操作", "可展开")),
        )),
    )
    DemoComponentId.AssigneePicker -> listOf(DemoSettingGroup("档位", listOf(DemoSettingOption(DemoSettingKeys.AssigneePickerSize, "尺寸", enumValues(WDAssigneePickerSize.entries, listOf("标准", "紧凑"))))))
    else -> emptyList()
}

/** 实时预览上方的配置摘要；只用 ordinal 对应的中文名。 */
public fun DemoSettings.summaryFor(id: DemoComponentId): List<String> =
    id.settingGroups().flatMap { group -> group.options.map { option -> option.titleFor(ordinal(option.key, option.values.lastIndex)) } }