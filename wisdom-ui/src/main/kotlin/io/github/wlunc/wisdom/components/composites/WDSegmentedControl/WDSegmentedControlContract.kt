package io.github.wlunc.wisdom.components.composites.WDSegmentedControl

/** 冻结签名静态记录：契约 params 并集 / 默认值 / 槽位 / 全量枚举。 */
internal object WDSegmentedControlContract {
    internal val params = listOf("items", "selection", "style")
    internal val defaults = mapOf("style" to "Solid")
    internal val slots = listOf("items")
    internal val enums = mapOf(
        "WDSegmentedControlStyle" to listOf("glass", "solid"),
    )
}
