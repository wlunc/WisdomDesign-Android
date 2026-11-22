package io.github.wlunc.wisdom.components.WDSlider

import io.github.wlunc.wisdom.components.primitives.WDSlider.WDSliderControlledValueName
import io.github.wlunc.wisdom.components.primitives.WDSlider.WDSliderDefaultBounds
import io.github.wlunc.wisdom.components.primitives.WDSlider.WDSliderDefaultStep
import io.github.wlunc.wisdom.components.primitives.WDSlider.WDSliderGeometry
import io.github.wlunc.wisdom.components.primitives.WDSlider.WDSliderStateOrder
import io.github.wlunc.wisdom.components.primitives.WDSlider.WDSliderVisualState
import io.github.wlunc.wisdom.components.primitives.WDSlider.wdSliderVisualState
import io.github.wlunc.wisdom.foundation.generated.WDSize
import io.github.wlunc.wisdom.foundation.generated.WDSpacing
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

/** WDSlider JVM 断言：C-15 / 默认契约 / 量化与 RTL / 几何 / 无障碍档 / U6。 */
class WDSliderTest {
    @Test
    fun `C15_受控值名_value`() {
        assertEquals("value", WDSliderControlledValueName)
    }

    @Test
    fun `契约默认bounds与step`() {
        assertEquals(0f, WDSliderDefaultBounds.start, 0f)
        assertEquals(1f, WDSliderDefaultBounds.endInclusive, 0f)
        assertNull(WDSliderDefaultStep)
    }

    @Test
    fun `量化钳制与离散档`() {
        val bounds = 0f..100f
        assertEquals(0f, WDSliderGeometry.quantize(-5f, bounds, null), 0f)
        assertEquals(100f, WDSliderGeometry.quantize(120f, bounds, null), 0f)
        assertEquals(25f, WDSliderGeometry.quantize(23f, bounds, 25f), 0f)
        assertEquals(50f, WDSliderGeometry.quantize(51f, bounds, 25f), 0f)
        assertEquals(0.5f, WDSliderGeometry.progress(50f, bounds), 0f)
    }

    @Test
    fun `位置映射支持RTL镜像`() {
        val bounds = 0f..10f
        assertEquals(0f, WDSliderGeometry.valueFromPosition(0f, 100f, bounds, null), 0f)
        assertEquals(10f, WDSliderGeometry.valueFromPosition(100f, 100f, bounds, null), 0f)
        assertEquals(10f, WDSliderGeometry.valueFromPosition(0f, 100f, bounds, null, rtl = true), 0f)
        assertEquals(5f, WDSliderGeometry.valueFromPosition(50f, 100f, bounds, null), 0f)
    }

    @Test
    fun `轨道与手柄几何走令牌`() {
        assertEquals(WDSpacing.s1.value * WDSliderGeometry.TRACK_UNITS, WDSliderGeometry.trackHeight().value, 0f)
        assertEquals(WDSize.controlSm.value, WDSliderGeometry.ThumbDiameter.value, 0f)
    }

    @Test
    fun `松手播报一次的档位枚举存在`() {
        assertEquals(
            listOf("Disabled", "Loading", "Pressed", "Focused", "Hover", "Default"),
            WDSliderVisualState.entries.map { it.name },
        )
        assertEquals(6, WDSliderStateOrder.size)
    }

    @Test
    fun `U6_状态优先级_full`() {
        assertEquals(WDSliderStateOrder[0], wdSliderVisualState(disabled = true, loading = true, pressed = true, focused = true, hovered = true))
        assertEquals(WDSliderStateOrder[1], wdSliderVisualState(loading = true, pressed = true, focused = true, hovered = true))
        assertEquals(WDSliderStateOrder[2], wdSliderVisualState(pressed = true, focused = true, hovered = true))
        assertEquals(WDSliderStateOrder[3], wdSliderVisualState(focused = true, hovered = true))
        assertEquals(WDSliderStateOrder[4], wdSliderVisualState(hovered = true))
        assertEquals(WDSliderStateOrder[5], wdSliderVisualState())
    }
}
