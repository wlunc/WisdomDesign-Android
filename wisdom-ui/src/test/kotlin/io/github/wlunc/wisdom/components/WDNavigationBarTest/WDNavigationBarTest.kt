package io.github.wlunc.wisdom.components.WDNavigationBar

import io.github.wlunc.wisdom.components.composites.WDNavigationBar.WDNavigationBarContract
import io.github.wlunc.wisdom.components.composites.WDNavigationBar.WDNavigationBarGeometry
import io.github.wlunc.wisdom.components.composites.WDNavigationBar.WDNavigationBarMode
import io.github.wlunc.wisdom.components.composites.WDNavigationBar.WDNavigationBarStyle
import io.github.wlunc.wisdom.foundation.generated.WDIconName
import io.github.wlunc.wisdom.components.composites.WDNavigationBar.WDNavigationBarAction
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class WDNavigationBarTest {
    @Test fun `frozen contract and enum cases`() {
        assertEquals(listOf("title", "mode", "style", "backAccessibilityLabel", "onBack", "actions"), WDNavigationBarContract.params)
        assertEquals("Standard", WDNavigationBarContract.defaults["mode"])
        assertEquals("Transparent", WDNavigationBarContract.defaults["style"])
        assertEquals(listOf("inline", "standard", "largeTitle"), WDNavigationBarContract.enums["WDNavigationBarMode"])
        assertEquals(listOf("transparent", "glass"), WDNavigationBarContract.enums["WDNavigationBarStyle"])
        assertEquals(listOf("inline", "standard", "largetitle"), WDNavigationBarMode.entries.map { it.name.lowercase() })
        assertEquals(listOf("transparent", "glass"), WDNavigationBarStyle.entries.map { it.name.lowercase() })
    }
    @Test fun `action limit two and mode heights`() {
        val actions = listOf(
            WDNavigationBarAction("a", WDIconName.Home, "A") {},
            WDNavigationBarAction("b", WDIconName.Back, "B") {},
        )
        assertTrue(WDNavigationBarGeometry.maxActions(actions))
        assertFalse(WDNavigationBarGeometry.maxActions(actions + WDNavigationBarAction("c", WDIconName.More, "C") {}))
        assertEquals(44f, WDNavigationBarGeometry.height(WDNavigationBarMode.Inline))
        assertEquals(56f, WDNavigationBarGeometry.height(WDNavigationBarMode.Standard))
        assertEquals(112f, WDNavigationBarGeometry.height(WDNavigationBarMode.LargeTitle))
    }
}
