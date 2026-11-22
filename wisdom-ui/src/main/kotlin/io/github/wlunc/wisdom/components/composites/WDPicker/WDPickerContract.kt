package io.github.wlunc.wisdom.components.composites.WDPicker

internal object WDPickerContract {
    internal val params = listOf("selection", "label", "options", "placeholder", "style")
    internal val defaults = mapOf("placeholder" to "null", "style" to "Menu")
    internal val slots = listOf("label", "options")
    internal val enums = mapOf("WDPickerStyle" to listOf("menu", "wheel", "inline"))
}
