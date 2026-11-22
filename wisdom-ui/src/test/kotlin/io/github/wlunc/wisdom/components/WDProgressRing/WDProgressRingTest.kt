package io.github.wlunc.wisdom.components.WDProgressRing

import io.github.wlunc.wisdom.components.primitives.WDProgressRing.WDProgressRingControlledValueName
import io.github.wlunc.wisdom.components.primitives.WDProgressRing.WDProgressRingGeometry
import io.github.wlunc.wisdom.components.primitives.WDProgressRing.WDProgressRingProgress
import io.github.wlunc.wisdom.components.primitives.WDProgressRing.WDProgressRingSize
import io.github.wlunc.wisdom.components.primitives.WDProgressRing.geometry
import io.github.wlunc.wisdom.components.primitives.WDProgressRing.resolveProgressRingState
import io.github.wlunc.wisdom.foundation.generated.WDSize
import io.github.wlunc.wisdom.foundation.generated.WDSpacing
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class WDProgressRingTest {
    @Test
    fun `C15_受控值名_value`() { assertEquals("value", WDProgressRingControlledValueName) }

    @Test
    fun `尺寸枚举全量且默认档冻结`() {
        assertEquals(listOf("Standard", "Compact"), WDProgressRingSize.entries.map { it.name })
    }

    @Test
    fun `环径锁死几何走令牌`() {
        val standard = WDProgressRingSize.Standard.geometry()
        val compact = WDProgressRingSize.Compact.geometry()
        assertEquals(WDSize.rowHeightComfortable.value, standard.diameter.value, 0f)
        assertEquals((WDSpacing.s4 + WDSpacing.s1).value, standard.strokeWidth.value, 0f)
        assertEquals(WDSize.rowHeightCompact.value, compact.diameter.value, 0f)
        assertEquals((WDSize.sheetHandleHeight + WDSpacing.s1).value, compact.strokeWidth.value, 0f)
    }

    @Test
    fun `受控值钳制与不确定态`() {
        assertEquals(0.4f, WDProgressRingProgress.resolve(0.4f).target, 0f)
        assertEquals(1f, WDProgressRingProgress.resolve(9f).target, 0f)
        assertEquals(0f, WDProgressRingProgress.resolve(-1f).target, 0f)
        assertTrue(WDProgressRingProgress.resolve(null).isIndeterminate)
        assertFalse(WDProgressRingProgress.resolve(0f).isIndeterminate)
        assertTrue(WDProgressRingProgress.resolve(1f).isComplete)
    }

    @Test
    fun `U6_状态优先级_full`() {
        val order = listOf(
            resolveProgressRingState(true, true, true, true, true),
            resolveProgressRingState(false, true, true, true, true),
            resolveProgressRingState(false, false, true, true, true),
            resolveProgressRingState(false, false, false, true, true),
            resolveProgressRingState(false, false, false, false, true),
            resolveProgressRingState(false, false, false, false, false),
        )
        assertEquals(listOf("Disabled", "Loading", "Pressed", "Focused", "Hover", "Default"), order)
    }

    @Test
    fun `起点与整圈角度`() {
        assertEquals(-90f, WDProgressRingGeometry.START_ANGLE_DEGREES, 0f)
        assertEquals(360f, WDProgressRingGeometry.FULL_SWEEP_DEGREES, 0f)
    }
}
