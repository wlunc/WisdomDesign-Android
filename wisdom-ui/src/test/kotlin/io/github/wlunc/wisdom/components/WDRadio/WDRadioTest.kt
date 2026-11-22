package io.github.wlunc.wisdom.components.WDRadio

import io.github.wlunc.wisdom.components.primitives.WDRadio.WDRadioControlledValueName
import io.github.wlunc.wisdom.components.primitives.WDRadio.WDRadioDefaultSize
import io.github.wlunc.wisdom.components.primitives.WDRadio.WDRadioGeometry
import io.github.wlunc.wisdom.components.primitives.WDRadio.WDRadioOption
import io.github.wlunc.wisdom.components.primitives.WDRadio.WDRadioSize
import io.github.wlunc.wisdom.components.primitives.WDRadio.WDRadioStateOrder
import io.github.wlunc.wisdom.components.primitives.WDRadio.WDRadioVisualState
import io.github.wlunc.wisdom.components.primitives.WDRadio.wdRadioVisualState
import io.github.wlunc.wisdom.foundation.generated.WDSize
import io.github.wlunc.wisdom.foundation.generated.WDSpacing
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/** WDRadio JVM 断言：C-15 / B7 枚举 / 几何 / 单选不可取消 / U6 / 数据类。 */
class WDRadioTest {
    @Test
    fun `C15_受控值名_selection`() {
        assertEquals("selection", WDRadioControlledValueName)
    }

    @Test
    fun `B7_尺寸枚举全量且默认standard`() {
        assertEquals(listOf("standard", "compact"), WDRadioSize.entries.map { it.name.lowercase() })
        assertEquals(WDRadioSize.Standard, WDRadioDefaultSize)
    }

    @Test
    fun `外圆几何标准26紧凑22走令牌`() {
        assertEquals(WDSize.checkbox.value, WDRadioGeometry.outerDiameter(WDRadioSize.Standard).value, 0f)
        assertEquals(WDSize.checkbox.value - WDSpacing.s2.value, WDRadioGeometry.outerDiameter(WDRadioSize.Compact).value, 0f)
        assertEquals(26f, WDRadioGeometry.outerDiameter(WDRadioSize.Standard).value, 0.5f)
        assertEquals(22f, WDRadioGeometry.outerDiameter(WDRadioSize.Compact).value, 0.5f)
        assertEquals(
            WDRadioGeometry.outerDiameter(WDRadioSize.Standard).value * WDRadioGeometry.INNER_RATIO,
            WDRadioGeometry.innerDiameter(WDRadioSize.Standard).value, 0.01f,
        )
    }

    @Test
    fun `单选不可取消且空列表无首项`() {
        assertTrue(WDRadioGeometry.shouldSelect(null, "a"))
        assertFalse(WDRadioGeometry.shouldSelect("a", "a"))
        assertTrue(WDRadioGeometry.shouldSelect("a", "b"))
        assertNull(WDRadioGeometry.firstId(emptyList()))
        assertEquals("a", WDRadioGeometry.firstId(listOf(WDRadioOption("a", "A"))))
    }

    @Test
    fun `选项数据类id与可选detail`() {
        val option = WDRadioOption("id-1", "标签", "说明")
        assertEquals("id-1", option.id)
        assertEquals("标签", option.label)
        assertEquals("说明", option.detail)
        assertNull(WDRadioOption("id-2", "无说明").detail)
        assertEquals(option, WDRadioOption("id-1", "标签", "说明"))
    }

    @Test
    fun `U6_状态优先级_full`() {
        assertEquals(WDRadioStateOrder[0], wdRadioVisualState(disabled = true, loading = true, pressed = true, focused = true, hovered = true))
        assertEquals(WDRadioStateOrder[1], wdRadioVisualState(loading = true, pressed = true, focused = true, hovered = true))
        assertEquals(WDRadioStateOrder[2], wdRadioVisualState(pressed = true, focused = true, hovered = true))
        assertEquals(WDRadioStateOrder[3], wdRadioVisualState(focused = true, hovered = true))
        assertEquals(WDRadioStateOrder[4], wdRadioVisualState(hovered = true))
        assertEquals(WDRadioStateOrder[5], wdRadioVisualState())
        assertEquals(6, WDRadioVisualState.entries.size)
    }
}
