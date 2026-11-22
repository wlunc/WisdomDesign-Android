package io.github.wlunc.wisdom.components.WDSearchField

import io.github.wlunc.wisdom.components.primitives.WDSearchField.WDSearchFieldControlledValueName
import io.github.wlunc.wisdom.components.primitives.WDSearchField.WDSearchFieldGeometry
import io.github.wlunc.wisdom.components.primitives.WDSearchField.WDSearchFieldHeight
import io.github.wlunc.wisdom.components.primitives.WDSearchField.WDSearchFieldIconGap
import io.github.wlunc.wisdom.components.primitives.WDSearchField.WDSearchFieldStateOrder
import io.github.wlunc.wisdom.components.primitives.WDSearchField.WDSearchFieldVisualState
import io.github.wlunc.wisdom.components.primitives.WDSearchField.wdSearchFieldCancelVisible
import io.github.wlunc.wisdom.components.primitives.WDSearchField.wdSearchFieldClearVisible
import io.github.wlunc.wisdom.components.primitives.WDSearchField.wdSearchFieldVisualState
import io.github.wlunc.wisdom.foundation.generated.WDIconName
import io.github.wlunc.wisdom.foundation.generated.WDSize
import io.github.wlunc.wisdom.foundation.generated.WDSpacing
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/** WDSearchField JVM 断言：C-15 / 几何 / 取消变体 / 清除 / U6 / 令牌。 */
class WDSearchFieldTest {
    @Test
    fun `C15_受控值名_text`() {
        assertEquals("text", WDSearchFieldControlledValueName)
        // 契约 leadingIcon 默认 .search；WDIconName 为全局语义名，不是本组件枚举。
        assertEquals("search", WDIconName.Search.id)
    }

    @Test
    fun `状态枚举与优先级全量`() {
        assertEquals(
            listOf("Disabled", "Loading", "Pressed", "Focused", "Hover", "Default"),
            WDSearchFieldVisualState.entries.map { it.name },
        )
        assertEquals(6, WDSearchFieldStateOrder.size)
    }

    @Test
    fun `字段几何恒定46dp且图标间距走令牌`() {
        assertEquals(WDSize.fieldHeight.value, WDSearchFieldHeight.value, 0f)
        assertEquals(WDSpacing.s3.value, WDSearchFieldIconGap.value, 0f)
    }

    @Test
    fun `几何可用宽度钳制且取消显隐一致`() {
        val g = WDSearchFieldGeometry.resolve(200f, 20f, 8f, 12f, true)
        assertEquals(200f - (20f + 8f * 2 + 12f * 2), g.availableTextWidth, 0.01f)
        assertTrue(g.visibleCancel)
        assertEquals(0f, WDSearchFieldGeometry.resolve(10f, 20f, 8f, 12f, false).availableTextWidth, 0.01f)
    }

    @Test
    fun `取消变体需标签与回调同时存在`() {
        assertFalse(wdSearchFieldCancelVisible(null, null))
        assertFalse(wdSearchFieldCancelVisible("取消", null))
        assertFalse(wdSearchFieldCancelVisible(null, {}))
        assertTrue(wdSearchFieldCancelVisible("取消", {}))
    }

    @Test
    fun `清除按钮仅文本非空时可见`() {
        assertFalse(wdSearchFieldClearVisible(""))
        assertTrue(wdSearchFieldClearVisible("x"))
    }

    @Test
    fun `U6_状态优先级_full`() {
        assertEquals(WDSearchFieldStateOrder[0], wdSearchFieldVisualState(disabled = true, loading = true, pressed = true, focused = true, hovered = true))
        assertEquals(WDSearchFieldStateOrder[1], wdSearchFieldVisualState(loading = true, pressed = true, focused = true, hovered = true))
        assertEquals(WDSearchFieldStateOrder[2], wdSearchFieldVisualState(pressed = true, focused = true, hovered = true))
        assertEquals(WDSearchFieldStateOrder[3], wdSearchFieldVisualState(focused = true, hovered = true))
        assertEquals(WDSearchFieldStateOrder[4], wdSearchFieldVisualState(hovered = true))
        assertEquals(WDSearchFieldStateOrder[5], wdSearchFieldVisualState())
    }
}
