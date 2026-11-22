package io.github.wlunc.wisdom.components.WDChip

import io.github.wlunc.wisdom.components.primitives.WDChip.WDChipControlledValueName
import io.github.wlunc.wisdom.components.primitives.WDChip.WDChipDefaultSize
import io.github.wlunc.wisdom.components.primitives.WDChip.WDChipGeometry
import io.github.wlunc.wisdom.components.primitives.WDChip.WDChipSize
import io.github.wlunc.wisdom.components.primitives.WDChip.WDChipStateOrder
import io.github.wlunc.wisdom.components.primitives.WDChip.WDChipVisualState
import io.github.wlunc.wisdom.components.primitives.WDChip.wdChipVisualState
import io.github.wlunc.wisdom.foundation.generated.WDIconName
import io.github.wlunc.wisdom.foundation.generated.WDSize
import io.github.wlunc.wisdom.foundation.generated.WDSpacing
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/** WDChip JVM 断言：C-15 / 枚举与默认 / 展示可选可删三型 / 几何 / 图标名 / U6。 */
class WDChipTest {
    @Test
    fun `C15_受控值名_selected`() {
        assertEquals("selected", WDChipControlledValueName)
    }

    @Test
    fun `枚举与默认档`() {
        assertEquals(listOf("standard", "compact"), WDChipSize.entries.map { it.name.lowercase() })
        assertEquals(WDChipSize.Standard, WDChipDefaultSize)
    }

    @Test
    fun `三型显隐：展示可选可删`() {
        assertFalse(WDChipGeometry.isSelectable(null))
        assertTrue(WDChipGeometry.isSelectable(false))
        assertTrue(WDChipGeometry.isSelectable(true))
        assertFalse(WDChipGeometry.isDeletable(null, null))
        assertFalse(WDChipGeometry.isDeletable("移除", null))
        assertTrue(WDChipGeometry.isDeletable("移除", {}))
        assertNull(WDChipGeometry.toggled(null))
        assertEquals(true, WDChipGeometry.toggled(false))
        assertEquals(false, WDChipGeometry.toggled(true))
    }

    @Test
    fun `高度几何走令牌`() {
        assertEquals(WDSize.controlSm.value, WDChipGeometry.height(WDChipSize.Standard).value, 0f)
        assertEquals(WDSize.avatarSm.value - WDSpacing.s1.value, WDChipGeometry.height(WDChipSize.Compact).value, 0f)
    }

    @Test
    fun `leadingIcon语义名取自全局图标表`() {
        assertEquals("search", WDIconName.Search.id)
        assertEquals("close", WDIconName.Close.id)
    }

    @Test
    fun `U6_状态优先级_full`() {
        assertEquals(
            listOf("Disabled", "Loading", "Pressed", "Focused", "Hover", "Default"),
            WDChipVisualState.entries.map { it.name },
        )
        assertEquals(WDChipStateOrder[0], wdChipVisualState(disabled = true, loading = true, pressed = true, focused = true, hovered = true))
        assertEquals(WDChipStateOrder[1], wdChipVisualState(loading = true, pressed = true, focused = true, hovered = true))
        assertEquals(WDChipStateOrder[2], wdChipVisualState(pressed = true, focused = true, hovered = true))
        assertEquals(WDChipStateOrder[3], wdChipVisualState(focused = true, hovered = true))
        assertEquals(WDChipStateOrder[4], wdChipVisualState(hovered = true))
        assertEquals(WDChipStateOrder[5], wdChipVisualState())
    }
}
