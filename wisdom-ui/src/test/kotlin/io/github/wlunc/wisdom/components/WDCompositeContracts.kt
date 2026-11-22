package io.github.wlunc.wisdom.components

public enum class WDCompositeFrozenStyle { Glass, Solid, Menu, Wheel, Inline, Date, Time, DateAndTime, Horizontal, Vertical, InlineNav, Standard, LargeTitle, Transparent, Small, Large, Circle, RoundedSquare }

/** M5 九件 composites 冻结签名与契约表的 JVM 可测镜像，源码逐行来自 android/docs/M5-SIGNATURE-FREEZE.md §2.7–§2.15。 */
public object WDCompositeContracts {
    private fun e(vararg cases: String) = cases.toList()
    public val params: Map<String, List<String>> = mapOf(
        "WDSegmentedControl" to listOf("items", "selection", "style"),
        "WDPicker" to listOf("selection", "label", "options", "placeholder", "style"),
        "WDDatePicker" to listOf("date", "label", "mode", "placeholder", "bounds", "quickOptions", "range", "showsClearButton", "clearAccessibilityLabel"),
        "WDFormRow" to listOf("label", "layout", "helper", "error", "requiredLabel", "control"),
        "WDPullRefresh" to listOf("refreshing", "label", "onRefresh"),
        "WDNavigationBar" to listOf("title", "mode", "style", "backAccessibilityLabel", "onBack", "actions"),
        "WDTabBar" to listOf("items", "selection"),
        "WDToolbar" to listOf("items", "accessibilityLabel", "overflowAccessibilityLabel", "showsTooltips"),
        "WDFAB" to listOf("icon", "accessibilityLabel", "size", "shape", "actions", "action"),
    )
    public val defaults: Map<String, Map<String, String>> = mapOf(
        "WDSegmentedControl" to mapOf("style" to "Solid"),
        "WDPicker" to mapOf("placeholder" to "null", "style" to "Menu"),
        "WDDatePicker" to mapOf("mode" to "Date", "placeholder" to "null", "bounds" to "null", "quickOptions" to "emptyList()", "range" to "null", "showsClearButton" to "false", "clearAccessibilityLabel" to "null"),
        "WDFormRow" to mapOf("layout" to "Horizontal", "helper" to "null", "error" to "null", "requiredLabel" to "null"),
        "WDPullRefresh" to mapOf("label" to "null"),
        "WDNavigationBar" to mapOf("mode" to "Standard", "style" to "Transparent", "backAccessibilityLabel" to "null", "onBack" to "null", "actions" to "emptyList()"),
        "WDTabBar" to emptyMap(),
        "WDToolbar" to mapOf("overflowAccessibilityLabel" to "null", "showsTooltips" to "false"),
        "WDFAB" to mapOf("size" to "Standard", "shape" to "RoundedSquare", "actions" to "emptyList()", "action" to "null"),
    )
    public val enums: Map<String, List<String>> = mapOf(
        "WDSegmentedControlStyle" to e("glass", "solid"),
        "WDPickerStyle" to e("menu", "wheel", "inline"),
        "WDDatePickerMode" to e("date", "time", "dateAndTime"),
        "WDFormRowLayout" to e("horizontal", "vertical"),
        "WDNavigationBarMode" to e("inline", "standard", "largeTitle"),
        "WDNavigationBarStyle" to e("transparent", "glass"),
        "WDFABSize" to e("small", "standard", "large"),
        "WDFABShape" to e("roundedSquare", "circle"),
    )
    public val controlledValues: Map<String, String> = mapOf(
        "WDSegmentedControl" to "selection",
        "WDPicker" to "selection",
        "WDDatePicker" to "date",
        "WDTabBar" to "selection",
        "WDPullRefresh" to "refreshing",
    )
}

