package io.github.wlunc.wisdom.components.WDSegmentedControl

import io.github.wlunc.wisdom.components.composites.WDSegmentedControl.WDSegmentedControlContract
import io.github.wlunc.wisdom.components.composites.WDSegmentedControl.WDSegmentedControlGeometry
import io.github.wlunc.wisdom.components.composites.WDSegmentedControl.WDSegmentedControlItem
import io.github.wlunc.wisdom.components.composites.WDSegmentedControl.WDSegmentedControlStyle
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class WDSegmentedControlTest {
    @Test fun `frozen contract params defaults slots and enums`() {
        assertEquals(listOf("items", "selection", "style"), WDSegmentedControlContract.params)
        assertEquals(mapOf("style" to "Solid"), WDSegmentedControlContract.defaults)
        assertEquals(listOf("items"), WDSegmentedControlContract.slots)
        assertEquals(listOf("glass", "solid"), WDSegmentedControlContract.enums["WDSegmentedControlStyle"])
    }
    @Test fun `enum all cases frozen`() {
        assertEquals(listOf("glass", "solid"), WDSegmentedControlStyle.entries.map { it.name.lowercase() })
    }
    @Test fun `selection geometry and duplicate callback guard`() {
        val items = listOf(WDSegmentedControlItem("a", "A"), WDSegmentedControlItem("b", "B"))
        assertTrue(WDSegmentedControlGeometry.isValidCount(items.size))
        assertFalse(WDSegmentedControlGeometry.isValidCount(1))
        assertFalse(WDSegmentedControlGeometry.isValidCount(6))
        assertEquals(1, WDSegmentedControlGeometry.selectedIndex("b", items))
        assertEquals(null, WDSegmentedControlGeometry.selectedIndex("z", items))
        assertFalse(WDSegmentedControlGeometry.shouldCallback("a", "a"))
        assertTrue(WDSegmentedControlGeometry.shouldCallback("b", "a"))
    }
}

