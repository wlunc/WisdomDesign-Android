package io.github.wlunc.wisdom.components.WDStepper

import io.github.wlunc.wisdom.components.primitives.WDStepper.WDStepperControlledValueName
import io.github.wlunc.wisdom.components.primitives.WDStepper.WDStepperDefaultSize
import io.github.wlunc.wisdom.components.primitives.WDStepper.WDStepperDefaultStep
import io.github.wlunc.wisdom.components.primitives.WDStepper.WDStepperDefaultUnit
import io.github.wlunc.wisdom.components.primitives.WDStepper.WDStepperGeometry
import io.github.wlunc.wisdom.components.primitives.WDStepper.WDStepperSize
import io.github.wlunc.wisdom.components.primitives.WDStepper.WDStepperStateOrder
import io.github.wlunc.wisdom.components.primitives.WDStepper.WDStepperVisualState
import io.github.wlunc.wisdom.components.primitives.WDStepper.wdStepperVisualState
import io.github.wlunc.wisdom.foundation.generated.WDSize
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/** WDStepper JVM 断言：C-15 / 枚举与默认 / 边界 / 几何 / 单位文案 / U6。 */
class WDStepperTest {
    @Test
    fun `C15_受控值名_value`() {
        assertEquals("value", WDStepperControlledValueName)
    }

    @Test
    fun `尺寸枚举与契约默认`() {
        assertEquals(listOf("standard", "compact"), WDStepperSize.entries.map { it.name.lowercase() })
        assertEquals(1, WDStepperDefaultStep)
        assertEquals(WDStepperSize.Standard, WDStepperDefaultSize)
        assertNull(WDStepperDefaultUnit)
    }

    @Test
    fun `边界禁用与步进`() {
        val bounds = 0..5
        assertFalse(WDStepperGeometry.canDecrement(0, bounds, 1))
        assertFalse(WDStepperGeometry.canIncrement(5, bounds, 1))
        assertTrue(WDStepperGeometry.canDecrement(1, bounds, 1))
        assertTrue(WDStepperGeometry.canIncrement(4, bounds, 1))
        assertEquals(0, WDStepperGeometry.decrement(0, bounds, 1))
        assertEquals(5, WDStepperGeometry.increment(5, bounds, 1))
        assertEquals(3, WDStepperGeometry.increment(1, bounds, 2))
        assertFalse(WDStepperGeometry.canIncrement(1, bounds, 0))
    }

    @Test
    fun `按钮几何走令牌`() {
        assertEquals(WDSize.controlMd.value, WDStepperGeometry.buttonSize(WDStepperSize.Standard).value, 0f)
        assertEquals(WDSize.controlSm.value, WDStepperGeometry.buttonSize(WDStepperSize.Compact).value, 0f)
    }

    @Test
    fun `单位文案调用方给`() {
        assertEquals("3", WDStepperGeometry.displayText(3, null))
        assertEquals("3 份", WDStepperGeometry.displayText(3, "份"))
    }

    @Test
    fun `U6_状态优先级_full`() {
        assertEquals(
            listOf("Disabled", "Loading", "Pressed", "Focused", "Hover", "Default"),
            WDStepperVisualState.entries.map { it.name },
        )
        assertEquals(WDStepperStateOrder[0], wdStepperVisualState(disabled = true, loading = true, pressed = true, focused = true, hovered = true))
        assertEquals(WDStepperStateOrder[1], wdStepperVisualState(loading = true, pressed = true, focused = true, hovered = true))
        assertEquals(WDStepperStateOrder[2], wdStepperVisualState(pressed = true, focused = true, hovered = true))
        assertEquals(WDStepperStateOrder[3], wdStepperVisualState(focused = true, hovered = true))
        assertEquals(WDStepperStateOrder[4], wdStepperVisualState(hovered = true))
        assertEquals(WDStepperStateOrder[5], wdStepperVisualState())
    }
}
