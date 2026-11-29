package io.github.wlunc.wisdom.components.WDListRow

import io.github.wlunc.wisdom.components.primitives.WDListRow.WDListRowWithAccessoryGeometry
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

class WDListRowWithAccessoryTest {
    private fun src(): String =
        File("src/main/kotlin/io/github/wlunc/wisdom/components/primitives/WDListRow/WDListRowWithAccessory.kt").readText()

    @Test
    fun signatureContract() {
        val signature = src().substringAfter("public fun WDListRowWithAccessory(").substringBefore(") {")
        listOf(
            "title: String",
            "modifier: Modifier = Modifier",
            "subtitle: String? = null",
            "onClick: (() -> Unit)? = null",
            "selected: Boolean = false",
            "leading: (@Composable () -> Unit)? = null",
            "showsSeparator: Boolean = true",
            "accessibilityLabel: String? = null",
            "density: WDLayoutDensity? = null",
            "accessory: @Composable () -> Unit",
        ).forEach { assertTrue("missing $it", signature.contains(it)) }
    }

    @Test
    fun stackedBreakpointStays360() {
        // 实现断点 360dp (设计 18-A §6 无设计值): 令牌组合结果必须与改动前逐值相同.
        assertEquals(360f, WDListRowWithAccessoryGeometry.stackedBreakpoint.value, 0.001f)
    }

    @Test
    fun splitFocusAndNoMergeOnOuter() {
        val s = src()
        assertTrue(s.contains("semantics(mergeDescendants = true)"))
        assertTrue(s.contains("accessory()"))
        assertTrue(s.contains("layoutBreakFontScale"))
        assertTrue(s.contains("BoxWithConstraints"))
        assertTrue(s.contains("TextArea"))
    }

    @Test
    fun noBareColorMaterialOrPreview() {
        val s = src()
        assertFalse(s.contains("Color(0x"))
        assertFalse(s.contains("androidx.compose.material3"))
        assertFalse(s.contains("@Preview"))
        assertFalse(s.contains("stringResource"))
    }
}
