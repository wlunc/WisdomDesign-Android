package io.github.wlunc.wisdom.components.composites.WDDatePicker

internal object WDDatePickerContract {
    internal val params = listOf(
        "date", "label", "mode", "placeholder", "bounds", "quickOptions",
        "range", "showsClearButton", "clearAccessibilityLabel",
    )
    internal val defaults = mapOf(
        "mode" to "Date", "placeholder" to "null", "bounds" to "null",
        "quickOptions" to "emptyList()", "range" to "null",
        "showsClearButton" to "false", "clearAccessibilityLabel" to "null",
    )
    internal val slots = listOf("label")
    internal val enums = mapOf("WDDatePickerMode" to listOf("date", "time", "dateAndTime"))
}
