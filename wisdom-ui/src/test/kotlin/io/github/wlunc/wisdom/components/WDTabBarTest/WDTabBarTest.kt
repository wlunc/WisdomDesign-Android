package io.github.wlunc.wisdom.components.WDTabBar

import io.github.wlunc.wisdom.components.composites.WDTabBar.WDTabBarContract
import io.github.wlunc.wisdom.components.composites.WDTabBar.WDTabBarGeometry
import io.github.wlunc.wisdom.components.composites.WDTabBar.WDTabBarItem
import io.github.wlunc.wisdom.foundation.generated.WDIconName
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class WDTabBarTest {
    @Test fun `frozen contract with string selection`() {
        assertEquals(listOf("items", "selection"), WDTabBarContract.params)
        assertTrue(WDTabBarContract.defaults.isEmpty())
        assertTrue(WDTabBarContract.enums.isEmpty())
    }
    @Test fun `item ids unique and duplicate selection not emitted`() {
        val items = listOf(
            WDTabBarItem("home", WDIconName.Home, "首页"),
            WDTabBarItem("profile", WDIconName.Profile, "我的"),
        )
        assertTrue(WDTabBarGeometry.uniqueIds(items))
        assertFalse(WDTabBarGeometry.uniqueIds(items + WDTabBarItem("home", WDIconName.Home, "重复")))
        assertFalse(WDTabBarGeometry.shouldCallback("home", "home"))
        assertTrue(WDTabBarGeometry.shouldCallback("profile", "home"))
    }
}

