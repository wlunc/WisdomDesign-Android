package io.github.wlunc.wisdom.components

import java.io.File
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class WDCompositeBLogicTest {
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
        .firstOrNull()?.readText() ?: error(component)

    @Test fun `frozen source signature shape`() {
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
        expected.forEach { (component, params) ->
            val s = src(component)
            val start = if (component == "WDPullRefresh") s.indexOf("public fun Modifier.wdPullRefresh(") else s.indexOf("public fun $component(")
            assertTrue("$component signature start", start >= 0)
            val end = if (component == "WDPullRefresh") s.indexOf("): Modifier", start) else s.indexOf(") {", start)
            assertTrue("$component signature end", end > start)
            val sig = s.substring(start, end)
            params.forEach { param -> assertTrue("$component missing $param", Regex("""\b$param\s*:""").containsMatchIn(sig)) }
        }
    }

    @Test fun `selection callbacks guard duplicate taps`() {
        listOf("WDSegmentedControl", "WDPicker", "WDTabBar").forEach { c ->
            assertTrue(src(c).contains("shouldCallback"))
            assertTrue(src(c).contains("haptics.press()"))
        }
    }

    @Test fun `date mutually exclusive and bounds applied`() {
        val s = src("WDDatePicker")
        listOf("isMutuallyExclusive(date, range)", "datePicker.minDate = it.start", "datePicker.maxDate = it.endInclusive", "onDateChange(null)")
            .forEach { assertTrue(s.contains(it)) }
    }

    @Test fun `G10 only two composite files touch WindowInsets`() {
        val insets = root.walkTopDown().filter { it.isFile && it.extension == "kt" && it.readText().contains("WindowInsets") }.toList()
        assertEquals(2, insets.size)
        assertTrue(insets.any { it.name == "WDNavigationBar.kt" })
        assertTrue(insets.any { it.name == "WDTabBar.kt" })
    }

    @Test fun `composite files contain no strings raw colors m3 or previews`() {
        root.walkTopDown().filter { it.isFile && it.extension == "kt" }.forEach { f ->
            val t = f.readText()
            assertFalse(f.name, t.contains("R.string."))
            assertFalse(f.name, Regex("""Color\(0x""").containsMatchIn(t))
            assertFalse(f.name, t.contains("androidx.compose.material3"))
            assertFalse(f.name, t.contains("@Preview"))
        }
    }
}