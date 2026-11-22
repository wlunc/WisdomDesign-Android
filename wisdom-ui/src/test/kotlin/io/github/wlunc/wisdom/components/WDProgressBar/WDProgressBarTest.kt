package io.github.wlunc.wisdom.components.WDProgressBar

import io.github.wlunc.wisdom.components.primitives.WDProgressBar.WDProgressBarControlledValueName
import io.github.wlunc.wisdom.components.primitives.WDProgressBar.WDProgressBarGeometry
import io.github.wlunc.wisdom.components.primitives.WDProgressBar.WDProgressBarProgress
import io.github.wlunc.wisdom.components.primitives.WDProgressBar.resolveProgressBarState
import io.github.wlunc.wisdom.foundation.generated.WDComponent
import io.github.wlunc.wisdom.foundation.generated.WDMotion
import io.github.wlunc.wisdom.foundation.generated.WDSize
import io.github.wlunc.wisdom.foundation.generated.WDSpacing
import io.github.wlunc.wisdom.foundation.generated.WDRadius
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class WDProgressBarTest {
    @Test
    fun `C15_受控值名_value`() { assertEquals("value", WDProgressBarControlledValueName) }

    @Test
    fun `确定态钳制与完成态`() {
        assertEquals(0.25f, WDProgressBarProgress.determinate(0.25f).target, 0f)
        assertEquals(1f, WDProgressBarProgress.determinate(4f).target, 0f)
        assertEquals(0f, WDProgressBarProgress.determinate(-2f).target, 0f)
        assertTrue(WDProgressBarProgress.determinate(1f).isComplete)
    }

    @Test
    fun `分段初始化与钳制`() {
        val p = WDProgressBarProgress.segmented(segments = 5, completed = 9)
        assertTrue(p.isSegmented)
        assertEquals(5, p.segments)
        assertEquals(5, p.completed)
        assertEquals(1f, p.target, 0f)
        assertEquals(0, WDProgressBarProgress.segmented(0, 3).segments)
        assertEquals(0, WDProgressBarProgress.segmented(3, -1).completed)
    }

    @Test
    fun `value 与分段互斥且不确定态语义一致`() {
        val p = WDProgressBarProgress.resolve(0.6f, 3, 1)
        assertEquals(0.6f, p.target, 0f)
        assertFalse(p.isSegmented)
        assertTrue(WDProgressBarProgress.resolve(null, null, null).isIndeterminate)
        assertFalse(WDProgressBarProgress.resolve(null, 2, 1).isIndeterminate)
    }

    @Test
    fun `U6_状态优先级_full`() {
        val order = listOf(
            resolveProgressBarState(true, true, true, true, true),
            resolveProgressBarState(false, true, true, true, true),
            resolveProgressBarState(false, false, true, true, true),
            resolveProgressBarState(false, false, false, true, true),
            resolveProgressBarState(false, false, false, false, true),
            resolveProgressBarState(false, false, false, false, false),
        )
        assertEquals(listOf("Disabled", "Loading", "Pressed", "Focused", "Hover", "Default"), order)
    }

    @Test
    fun `设计15_几何与动效令牌`() {
        assertEquals(WDSize.iconSm.value - WDSpacing.s4.value, WDProgressBarGeometry.TRACK_HEIGHT.value, 0f)
        assertEquals(WDSize.fieldMinWidth.value, WDProgressBarGeometry.MIN_WIDTH.value, 0f)
        assertEquals(WDSpacing.s1.value, WDProgressBarGeometry.SEGMENT_GAP.value, 0f)
        assertEquals(WDRadius.xs.value, WDProgressBarGeometry.RADIUS.value, 0f)
        assertEquals(WDComponent.progressEaseOutMillis, WDProgressBarGeometry.EASE_OUT_MILLIS)
        assertEquals(WDMotion.durationBase, WDProgressBarGeometry.VALUE_ANIMATION_MILLIS)
    }
}
