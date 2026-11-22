package io.github.wlunc.wisdom.components.composites.WDNavigationBar

internal object WDNavigationBarContract {
    internal val params = listOf("title", "mode", "style", "backAccessibilityLabel", "onBack", "actions")
    internal val defaults = mapOf("mode" to "Standard", "style" to "Transparent", "backAccessibilityLabel" to "null", "onBack" to "null", "actions" to "emptyList()")
    internal val slots = listOf("title", "leading", "trailing")
    internal val enums = mapOf(
        "WDNavigationBarMode" to listOf("inline", "standard", "largeTitle"),
        "WDNavigationBarStyle" to listOf("transparent", "glass"),
    )
}

