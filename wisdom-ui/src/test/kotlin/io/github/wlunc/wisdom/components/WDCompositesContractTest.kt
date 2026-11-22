package io.github.wlunc.wisdom.components

import java.io.File
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class WDCompositesContractTest {
    private val root: File = run {
        var dir = File(".").absoluteFile
        repeat(8) {
            val candidate = File(dir, "android/wisdom-ui/src/main/kotlin/io/github/wlunc/wisdom/components/composites")
            if (candidate.exists()) return@run candidate
            dir = dir.parentFile ?: return@run error("root not found")
        }
        error("root not found")
    }

    private fun source(component: String): String {
        val componentDir = if (component == "WDPullRefresh") "WDPullToRefresh" else component
        return root.walkTopDown().filter { it.isFile && it.name == componentDir + ".kt" }.firstOrNull()?.readText()
            ?: error("missing source: $component")
    }

    private fun signature(component: String): String {
        val src = source(component)
        val start = if (component == "WDPullRefresh") src.indexOf("public fun Modifier.wdPullRefresh(")
            else src.indexOf("public fun $component(")
        assertTrue("missing $component signature", start >= 0)
        val end = if (component == "WDPullRefresh") src.indexOf("): Modifier", start)
            else src.indexOf(") {", start)
        assertTrue("unterminated $component signature", end > start)
        return src.substring(start, end)
    }

    @Test fun `frozen params and defaults for nine components`() {
        assertEquals(9, WDCompositeContracts.params.size)
        WDCompositeContracts.params.forEach { (component, params) ->
            val sig = signature(component)
            params.forEach { param -> assertTrue("$component missing $param", sig.contains("$param:")) }
        }
        assertTrue(source("WDSegmentedControl").contains("style: WDSegmentedControlStyle = WDSegmentedControlStyle.Solid"))
        assertTrue(source("WDPicker").contains("placeholder: String? = null"))
        assertTrue(source("WDDatePicker").contains("showsClearButton: Boolean = false"))
        assertTrue(source("WDToolbar").contains("showsTooltips: Boolean = false"))
    }

    @Test fun `B6 date picker full range clear signature`() {
        val sig = signature("WDDatePicker")
        listOf("range: ClosedRange<Long>?", "showsClearButton: Boolean = false", "clearAccessibilityLabel: String? = null")
            .forEach { assertTrue("missing $it", sig.contains(it)) }
        assertTrue(source("WDDatePicker").contains("android.app.DatePickerDialog"))
    }

    @Test fun `all enum cases normalized to contract`() {
        val all = root.walkTopDown().filter { it.isFile && it.extension == "kt" }.joinToString("\n") { it.readText() }
        mapOf(
            "WDSegmentedControlStyle" to listOf("Glass", "Solid"),
            "WDPickerStyle" to listOf("Menu", "Wheel", "Inline"),
            "WDDatePickerMode" to listOf("Date", "Time", "DateAndTime"),
            "WDFormRowLayout" to listOf("Horizontal", "Vertical"),
            "WDNavigationBarMode" to listOf("Inline", "Standard", "LargeTitle"),
            "WDNavigationBarStyle" to listOf("Transparent", "Glass"),
            "WDFABSize" to listOf("Small", "Standard", "Large"),
            "WDFABShape" to listOf("RoundedSquare", "Circle"),
        ).forEach { (name, cases) ->
            val normalized = cases.map { c -> c.replace(Regex("[A-Z]")) { m -> m.value.lowercase() } }
            assertEquals(WDCompositeContracts.enums[name]?.map { it.lowercase() }, normalized.map { it.lowercase() })
            assertTrue("missing $name", all.contains("enum class $name"))
            val block = all.substringAfter("enum class $name {").substringBefore("}")
            cases.forEach { assertTrue("$name missing $it", block.contains(it)) }
        }
    }

    @Test fun `controlled value names match C15 canonical`() {
        WDCompositeContracts.controlledValues.forEach { (component, name) ->
            assertTrue("$component missing $name", signature(component).contains("$name:"))
        }
        assertFalse(source("WDPullRefresh").contains("isRefreshing:"))
        assertFalse(signature("WDDatePicker").contains("onValueChange"))
    }

    @Test fun `G10 insets limited to two bars`() {
        val allowed = setOf("WDNavigationBar", "WDTabBar")
        root.walkTopDown().filter { it.isFile && it.extension == "kt" }.forEach { file ->
            if (file.readText().contains("WindowInsets")) {
                assertTrue("G10 violation: ${file.name}", allowed.any { file.name.contains(it) })
            }
        }
    }
}
