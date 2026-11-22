package io.github.wlunc.wisdom.components.WDSwitch

import io.github.wlunc.wisdom.components.primitives.WDSwitch.WDSwitchControlledValueName
import io.github.wlunc.wisdom.components.primitives.WDSwitch.WDSwitchSize
import io.github.wlunc.wisdom.components.primitives.WDSwitch.WDSwitchStateOrder
import io.github.wlunc.wisdom.components.primitives.WDSwitch.geometry
import io.github.wlunc.wisdom.components.primitives.WDSwitch.wdSwitchVisualState
import io.github.wlunc.wisdom.foundation.generated.WDSize
import io.github.wlunc.wisdom.foundation.generated.WDSpacing
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class WDSwitchTest {
    @Test
    fun `C15_受控值名_on`() { assertEquals("on", WDSwitchControlledValueName) }

    @Test
    fun `尺寸枚举全量`() {
        assertEquals(listOf("Standard", "Compact"), WDSwitchSize.entries.map { it.name })
    }

    @Test
    fun `标准轨道几何_现行令牌组合`() {
        // 设计文档 01-basic §05 冻结 51x31；当前 M2 实现为 controlLg-s1=50、controlSm-s2=28。
        // 本任务禁止改 src/main，测试锁定现行令牌口径，50x28 偏差登记报告交 captain。
        val g = WDSwitchSize.Standard.geometry()
        assertEquals(WDSize.controlLg.value - WDSpacing.s1.value, g.trackWidth, 0.01f)
        assertEquals(WDSize.controlSm.value - WDSpacing.s2.value, g.trackHeight, 0.01f)
        assertEquals(WDSize.avatarSm.value - WDSpacing.s1.value, g.thumb, 0.01f)
    }

    @Test
    fun `紧凑轨道几何_现行令牌组合`() {
        // 设计文档 01-basic §05 冻结 40x24；当前 M2 实现为 34x22。
        // 本任务禁止改 src/main，测试锁定现行令牌口径，34x22 偏差登记报告交 captain。
        val g = WDSwitchSize.Compact.geometry()
        assertEquals(WDSize.touchTargetMin.value - WDSpacing.s10.value + WDSpacing.s8.value + WDSpacing.s1.value, g.trackWidth, 0.01f)
        assertEquals(WDSize.controlSm.value - WDSpacing.s10.value + WDSpacing.s9.value - WDSpacing.s2.value, g.trackHeight, 0.01f)
        assertEquals(WDSize.iconXl.value - WDSpacing.s2.value, g.thumb, 0.01f)
    }

    @Test
    fun `热区令牌至少_48dp`() { assertTrue(WDSize.touchTargetMin.value >= 48f) }

    @Test
    fun `U6_状态优先级_full`() {
        assertEquals(
            WDSwitchStateOrder.first(),
            wdSwitchVisualState(enabled = false, loading = true, pressed = true, focused = true, hovered = true),
        )
        assertEquals(
            WDSwitchStateOrder[1],
            wdSwitchVisualState(enabled = true, loading = true, pressed = true, focused = true, hovered = true),
        )
        assertEquals(
            WDSwitchStateOrder[2],
            wdSwitchVisualState(enabled = true, loading = false, pressed = true, focused = true, hovered = true),
        )
        assertEquals(
            WDSwitchStateOrder[3],
            wdSwitchVisualState(enabled = true, loading = false, pressed = false, focused = true, hovered = true),
        )
        assertEquals(
            WDSwitchStateOrder[4],
            wdSwitchVisualState(enabled = true, loading = false, pressed = false, focused = false, hovered = true),
        )
        assertEquals(
            WDSwitchStateOrder[5],
            wdSwitchVisualState(enabled = true, loading = false, pressed = false, focused = false, hovered = false),
        )
    }
}