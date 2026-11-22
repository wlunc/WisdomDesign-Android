package io.github.wlunc.wisdom.components.composites.WDFAB

internal object WDFABContract {
    internal val params = listOf("icon", "accessibilityLabel", "size", "shape", "actions", "action")
    internal val defaults = mapOf("size" to "Standard", "shape" to "RoundedSquare", "actions" to "emptyList()", "action" to "null")
    internal val slots = listOf("icon", "label")
    internal val enums = mapOf(
        "WDFABSize" to listOf("small", "standard", "large"),
        "WDFABShape" to listOf("roundedSquare", "circle"),
    )
}

