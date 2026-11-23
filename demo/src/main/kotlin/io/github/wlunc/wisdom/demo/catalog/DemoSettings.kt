package io.github.wlunc.wisdom.demo.catalog

/**
 * 详情页配置模型。
 * key 是设置项稳定 id，value 是库组件枚举 values() 的 ordinal。
 */
public data class DemoSettings(
    public val enums: Map<String, Int> = emptyMap(),
) {
    public fun ordinal(key: String, lastIndex: Int): Int =
        (enums[key] ?: 0).coerceIn(0, lastIndex.coerceAtLeast(0))

    public fun flag(key: String): Boolean = (enums[key] ?: 0) != 0

    public fun updated(key: String, ordinal: Int): DemoSettings =
        copy(enums = enums + (key to ordinal))
}

/** 设置项稳定 key。 */
public object DemoSettingKeys {
    public const val ButtonVariant: String = "button.variant"
    public const val ButtonSize: String = "button.size"
    public const val IconButtonSize: String = "iconButton.size"
    public const val IconButtonIcon: String = "iconButton.icon"
    public const val IconButtonVariant: String = "iconButton.variant"
    public const val TextFieldVariant: String = "textField.variant"
    public const val CardStyle: String = "card.style"
    public const val ListRowLeading: String = "listRow.leading"
    public const val ListRowTrailing: String = "listRow.trailing"
    public const val IconName: String = "icon.name"
    public const val IconSize: String = "icon.size"
    public const val SearchFieldCancel: String = "searchField.cancel"
    public const val SliderStep: String = "slider.step"
    public const val StepperSize: String = "stepper.size"
    public const val ChipSize: String = "chip.size"
    public const val AvatarStackSize: String = "avatarStack.size"
    public const val SegmentStyle: String = "segment.style"
    public const val PickerStyle: String = "picker.style"
    public const val DatePickerMode: String = "datePicker.mode"
    public const val FormRowLayout: String = "formRow.layout"
    public const val NavMode: String = "nav.mode"
    public const val NavStyle: String = "nav.style"
    public const val TabBadge: String = "tab.badge"
    public const val ToolbarOverflow: String = "toolbar.overflow"
    public const val FabSize: String = "fab.size"
    public const val FabShape: String = "fab.shape"
    public const val FabExpandable: String = "fab.expandable"
    public const val AssigneePickerSize: String = "assigneePicker.size"
}
