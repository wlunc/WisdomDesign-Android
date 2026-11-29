package io.github.wlunc.wisdom.components.WDStatusSelector

import io.github.wlunc.wisdom.components.composites.WDStatusSelector.WDStatusOption
import io.github.wlunc.wisdom.components.composites.WDStatusSelector.WDStatusSelectorGeometry
import io.github.wlunc.wisdom.components.composites.WDStatusSelector.WDStatusTone
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

class WDStatusSelectorTest {
    private fun src(): String =
        File("src/main/kotlin/io/github/wlunc/wisdom/components/composites/WDStatusSelector/WDStatusSelector.kt").readText()

    @Test
    fun signatureContract() {
        val signature = src().substringAfter("public fun WDStatusSelector(").substringBefore(") {")
        listOf(
            "options: List<WDStatusOption>",
            "selection: String",
            "onSelectionChange: (String) -> Unit",
            "label: String",
            "modifier: Modifier = Modifier",
            "positionText: ((Int, Int) -> String)? = null",
            "positionSeparator: String = \"\"",
        ).forEach { assertTrue("missing $it", signature.contains(it)) }
    }

    @Test
    fun optionAndToneValueSemantics() {
        val option = WDStatusOption("full", "充足", io.github.wlunc.wisdom.foundation.generated.WDIconName.StatusAvailable, WDStatusTone.Success)
        assertEquals("full", option.id)
        assertEquals("充足", option.label)
        assertEquals(WDStatusTone.Success, option.tone)
        assertEquals(3, WDStatusTone.entries.size)
    }

    @Test
    fun designGeometryValuesUnchanged() {
        // 设计 38 §3: 容器 32 / 内边距 3 / 选中段 26 / 单段最小 56.
        // G2 禁止裸 dp, 几何值用既有令牌组合表达; 这里锁定组合结果与设计值逐一相等.
        assertEquals(32f, WDStatusSelectorGeometry.containerHeight.value, 0.001f)
        assertEquals(3f, WDStatusSelectorGeometry.containerInset.value, 0.001f)
        assertEquals(26f, WDStatusSelectorGeometry.pillHeight.value, 0.001f)
        assertEquals(56f, WDStatusSelectorGeometry.minSegmentWidth.value, 0.001f)
    }

    @Test
    fun radioSemanticsAndTouchTarget() {
        val s = src()
        assertTrue(s.contains("selectableGroup()"))
        assertTrue(s.contains("role = Role.RadioButton"))
        assertTrue(s.contains("WDSize.touchTargetMin"))
        assertTrue(s.contains("WDSize.controlSm"))
        assertTrue(s.contains("statusSoftSuccess"))
        assertTrue(s.contains("WDSemantics.positional"))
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
