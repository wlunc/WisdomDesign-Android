package io.github.wlunc.wisdom.components

import java.io.File
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/** 九件 composites 的源码级契约测试：冻结签名、B6、全量枚举、C-15、G10/L-B。 */
class WDCompositesSourceTest {
    private val root: File = run {
        var dir = File(".").absoluteFile
        repeat(8) {
            val candidate = File(dir, "android/wisdom-ui/src/main/kotlin/io/github/wlunc/wisdom/components/composites")
            if (candidate.exists()) return@run candidate
            dir = dir.parentFile ?: return@run error("root not found")
        }
        error("root not found")
    }

    private fun src(component: String): String = root.walkTopDown()
        .filter { it.isFile && it.name == (if (component == "WDPullRefresh") "WDPullToRefresh" else component) + ".kt" }
        .firstOrNull()?.readText() ?: error("missing source: $component")

    private fun signature(component: String): String {
        val text = src(component)
        val start = if (component == "WDPullRefresh") text.indexOf("public fun Modifier.wdPullRefresh(")
            else text.indexOf("public fun $component(")
        assertTrue("missing $component signature", start >= 0)
        val end = if (component == "WDPullRefresh") text.indexOf("): Modifier", start) else text.indexOf(") {", start)
        assertTrue("unterminated $component signature", end > start)
        return text.substring(start, end)
    }

    @Test fun `frozen signature param order for all nine`() {
        val expected = mapOf(
            "WDSegmentedControl" to listOf("items", "selection", "onSelectionChange", "modifier", "style"),
            "WDPicker" to listOf("selection", "onSelectionChange", "label", "options", "modifier", "placeholder", "style"),
            "WDDatePicker" to listOf("date", "onDateChange", "label", "modifier", "mode", "placeholder", "bounds", "quickOptions", "range", "showsClearButton", "clearAccessibilityLabel"),
            "WDFormRow" to listOf("label", "modifier", "layout", "helper", "error", "requiredLabel", "control"),
            "WDPullRefresh" to listOf("refreshing", "label", "onRefresh"),
            "WDNavigationBar" to listOf("title", "modifier", "mode", "style", "backAccessibilityLabel", "onBack", "actions"),
            "WDTabBar" to listOf("items", "selection", "onSelectionChange", "modifier"),
            "WDToolbar" to listOf("items", "accessibilityLabel", "modifier", "overflowAccessibilityLabel", "showsTooltips"),
            "WDFAB" to listOf("icon", "accessibilityLabel", "modifier", "size", "shape", "actions", "action"),
        )
        assertEquals(9, expected.size)
        expected.forEach { (component, params) ->
            val sig = signature(component)
            var cursor = 0
            params.forEach { param ->
                val hit = sig.indexOf("$param:", cursor)
                assertTrue("$component missing or out-of-order $param", hit >= 0)
                cursor = hit + param.length
            }
        }
    }

    @Test fun `frozen defaults and all enum cases`() {
        assertTrue(src("WDSegmentedControl").contains("style: WDSegmentedControlStyle = WDSegmentedControlStyle.Solid"))
        assertTrue(src("WDPicker").contains("style: WDPickerStyle = WDPickerStyle.Menu"))
        assertTrue(src("WDDatePicker").contains("mode: WDDatePickerMode = WDDatePickerMode.Date"))
        assertTrue(src("WDFormRow").contains("layout: WDFormRowLayout = WDFormRowLayout.Horizontal"))
        assertTrue(src("WDNavigationBar").contains("mode: WDNavigationBarMode = WDNavigationBarMode.Standard"))
        assertTrue(src("WDFAB").contains("shape: WDFABShape = WDFABShape.RoundedSquare"))
        val enums = mapOf(
            "WDSegmentedControlStyle" to listOf("glass", "solid"),
            "WDPickerStyle" to listOf("menu", "wheel", "inline"),
            "WDDatePickerMode" to listOf("date", "time", "dateAndTime"),
            "WDFormRowLayout" to listOf("horizontal", "vertical"),
            "WDNavigationBarMode" to listOf("inline", "standard", "largeTitle"),
            "WDNavigationBarStyle" to listOf("transparent", "glass"),
            "WDFABSize" to listOf("small", "standard", "large"),
            "WDFABShape" to listOf("roundedSquare", "circle"),
        )
        assertEquals(8, enums.size)
        val hosts = mapOf(
            "WDSegmentedControlStyle" to "WDSegmentedControl",
            "WDPickerStyle" to "WDPicker",
            "WDDatePickerMode" to "WDDatePicker",
            "WDFormRowLayout" to "WDFormRow",
            "WDNavigationBarMode" to "WDNavigationBar",
            "WDNavigationBarStyle" to "WDNavigationBar",
            "WDFABSize" to "WDFAB",
            "WDFABShape" to "WDFAB",
        )
        assertEquals(8, hosts.size)
        val all = root.walkTopDown().filter { it.isFile && it.extension == "kt" }.joinToString("\n") { it.readText() }
        enums.forEach { (name, cases) ->
            assertTrue("missing $name", all.contains("enum class $name"))
            val block = all.substringAfter("enum class $name {").substringBefore("}")
            cases.forEach { c ->
                val kotlinCase = c.replaceFirstChar { it.uppercase() }
                assertTrue("$name missing $kotlinCase", block.contains(kotlinCase))
            }
        }
    }

    @Test fun `B6 date picker full implementation`() {
        val s = src("WDDatePicker")
        listOf("range: ClosedRange<Long>?", "showsClearButton: Boolean = false", "clearAccessibilityLabel: String? = null", "android.app.DatePickerDialog", "isMutuallyExclusive(date, range)", "datePicker.minDate = it.start", "datePicker.maxDate = it.endInclusive", "onDateChange(null)")
            .forEach { assertTrue("WDDatePicker missing $it", s.contains(it)) }
    }

    @Test fun `controlled value names and duplicate guards`() {
        assertTrue(signature("WDSegmentedControl").contains("selection:"))
        assertTrue(signature("WDPicker").contains("selection:"))
        assertTrue(signature("WDDatePicker").contains("date:"))
        assertTrue(signature("WDTabBar").contains("selection:"))
        assertTrue(signature("WDPullRefresh").contains("refreshing:"))
        assertFalse(src("WDPullRefresh").contains("isRefreshing:"))
        listOf("WDSegmentedControl", "WDPicker", "WDTabBar").forEach { c ->
            assertTrue("$c missing duplicate guard", src(c).contains("shouldCallback"))
        }
    }

    @Test fun `G10 and L-B boundaries`() {
        val insets = root.walkTopDown().filter { it.isFile && it.extension == "kt" && it.readText().contains("WindowInsets") }.toList()
        assertEquals(2, insets.size)
        assertTrue(insets.any { it.name == "WDNavigationBar.kt" })
        assertTrue(insets.any { it.name == "WDTabBar.kt" })
        root.walkTopDown().filter { it.isFile && it.extension == "kt" }.forEach { f ->
            val t = f.readText()
            assertFalse(f.name, t.contains("R.string."))
            assertFalse(f.name, Regex("""Color\(0x""").containsMatchIn(t))
            assertFalse(f.name, t.contains("androidx.compose.material3"))
            assertFalse(f.name, t.contains("@Preview"))
        }
    }
}