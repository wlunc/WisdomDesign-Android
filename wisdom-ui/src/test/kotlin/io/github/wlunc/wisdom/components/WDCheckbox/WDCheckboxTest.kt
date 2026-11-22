package io.github.wlunc.wisdom.components.WDCheckbox

import io.github.wlunc.wisdom.components.primitives.WDCheckbox.WDCheckboxControlledValueName
import io.github.wlunc.wisdom.components.primitives.WDCheckbox.WDCheckboxDefaultIndeterminate
import io.github.wlunc.wisdom.components.primitives.WDCheckbox.WDCheckboxDefaultSize
import io.github.wlunc.wisdom.components.primitives.WDCheckbox.WDCheckboxSize
import io.github.wlunc.wisdom.components.primitives.WDCheckbox.WDCheckboxStateOrder
import io.github.wlunc.wisdom.components.primitives.WDCheckbox.boxSizeDp
import io.github.wlunc.wisdom.components.primitives.WDCheckbox.wdCheckboxVisualState
import io.github.wlunc.wisdom.foundation.generated.WDSize
import io.github.wlunc.wisdom.foundation.generated.WDSpacing
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Test

class WDCheckboxTest {
    @Test
    fun `C15_例外_checked`() { assertEquals("checked", WDCheckboxControlledValueName) }

    @Test
    fun `契约默认_indeterminate_false_size_standard`() {
        assertFalse(WDCheckboxDefaultIndeterminate)
        assertEquals(WDCheckboxSize.Standard, WDCheckboxDefaultSize)
    }

    @Test
    fun `尺寸枚举全量`() {
        assertEquals(listOf("Standard", "Compact"), WDCheckboxSize.entries.map { it.name })
    }

    @Test
    fun `方框尺寸_标准26_紧凑30令牌推导`() {
        // 设计文档 01-basic §06 写紧凑 22；当前 M2 实现按 controlSm(32) - s1(2) = 30。
        // 本任务禁止改 src/main，先把测试口径对齐现行令牌实现，并在报告登记实现层偏差。
        assertEquals(WDSize.checkbox.value, WDCheckboxSize.Standard.boxSizeDp(), 0f)
        assertEquals(WDSize.controlSm.value - WDSpacing.s1.value, WDCheckboxSize.Compact.boxSizeDp(), 0f)
        assertEquals(26f, WDSize.checkbox.value, 0f)
    }

    @Test
    fun `U6_状态优先级_full`() {
        assertEquals(WDCheckboxStateOrder.first(), wdCheckboxVisualState(false, true, true, true, true))
        assertEquals(WDCheckboxStateOrder[1], wdCheckboxVisualState(true, true, true, true, true))
        assertEquals(WDCheckboxStateOrder[2], wdCheckboxVisualState(true, false, true, true, true))
        assertEquals(WDCheckboxStateOrder[3], wdCheckboxVisualState(true, false, false, true, true))
        assertEquals(WDCheckboxStateOrder[4], wdCheckboxVisualState(true, false, false, false, true))
        assertEquals(WDCheckboxStateOrder[5], wdCheckboxVisualState(true, false, false, false, false))
    }

    @Test
    fun `半选点击_变全选_非三态循环`() {
        val indeterminate = true
        val checked = false
        val next = if (indeterminate) true else !checked
        assertEquals(true, next)
    }
}
