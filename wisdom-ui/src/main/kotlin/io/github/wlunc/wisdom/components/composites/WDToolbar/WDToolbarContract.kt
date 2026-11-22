package io.github.wlunc.wisdom.components.composites.WDToolbar

internal object WDToolbarContract {
    internal val params = listOf("items", "accessibilityLabel", "overflowAccessibilityLabel", "showsTooltips")
    internal val defaults = mapOf("overflowAccessibilityLabel" to "null", "showsTooltips" to "false")
    internal val slots = listOf("items")
    internal val enums = emptyMap<String, List<String>>()
}

