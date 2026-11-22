package io.github.wlunc.wisdom.components.WDToolbar

import io.github.wlunc.wisdom.components.composites.WDToolbar.WDToolbarContract
import io.github.wlunc.wisdom.components.composites.WDToolbar.WDToolbarGeometry
import io.github.wlunc.wisdom.components.composites.WDToolbar.WDToolbarItem
import io.github.wlunc.wisdom.foundation.generated.WDIconName
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class WDToolbarTest {
    @Test fun `frozen contract with A14 showsTooltips`() {
        assertEquals(listOf("items", "accessibilityLabel", "overflowAccessibilityLabel", "showsTooltips"), WDToolbarContract.params)
        assertEquals("false", WDToolbarContract.defaults["showsTooltips"])
        assertEquals("null", WDToolbarContract.defaults["overflowAccessibilityLabel"])
        assertTrue(WDToolbarContract.enums.isEmpty())
    }
    @Test fun `overflow requires label above seven items`() {
        val items = (1..8).map { WDToolbarItem("item$it", WDIconName.More, "项目$it") {} }
        assertTrue(WDToolbarGeometry.needsOverflow(items))
        assertFalse(WDToolbarGeometry.needsOverflow(items.take(7)))
        assertTrue(WDToolbarGeometry.uniqueIds(items))
        assertFalse(WDToolbarGeometry.uniqueIds(items + items.first()))
    }
}

