package io.github.wlunc.wisdom.components.composites.WDFormRow

internal object WDFormRowContract {
    internal val params = listOf("label", "layout", "helper", "error", "requiredLabel", "control")
    internal val defaults = mapOf("layout" to "Horizontal", "helper" to "null", "error" to "null", "requiredLabel" to "null")
    internal val slots = listOf("label", "control")
    internal val enums = mapOf("WDFormRowLayout" to listOf("horizontal", "vertical"))
}

