package io.github.wlunc.wisdom.components.WDPicker

import io.github.wlunc.wisdom.components.composites.WDPicker.WDPickerContract
import io.github.wlunc.wisdom.components.composites.WDPicker.WDPickerGeometry
import io.github.wlunc.wisdom.components.composites.WDPicker.WDPickerOption
import io.github.wlunc.wisdom.components.composites.WDPicker.WDPickerStyle
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class WDPickerTest {
    @Test fun `frozen contract and three style cases`() {
        assertEquals(listOf("selection", "label", "options", "placeholder", "style"), WDPickerContract.params)
        assertEquals("Menu", WDPickerContract.defaults["style"])
        assertEquals(listOf("menu", "wheel", "inline"), WDPickerContract.enums["WDPickerStyle"])
        assertEquals(listOf("menu", "wheel", "inline"), WDPickerStyle.entries.map { it.name.lowercase() })
    }
    @Test fun `selection display placeholder and callback guard`() {
        val options = listOf(WDPickerOption("a", "A"), WDPickerOption("b", "B", "组"))
        assertEquals("A", WDPickerGeometry.displayLabel("a", options, "请选择"))
        assertEquals("请选择", WDPickerGeometry.displayLabel(null, options, "请选择"))
        assertTrue(WDPickerGeometry.uniqueIds(options))
        assertFalse(WDPickerGeometry.uniqueIds(options + WDPickerOption("a", "重复")))
        assertFalse(WDPickerGeometry.shouldCallback(null, null))
        assertTrue(WDPickerGeometry.shouldCallback("a", null))
    }
}

