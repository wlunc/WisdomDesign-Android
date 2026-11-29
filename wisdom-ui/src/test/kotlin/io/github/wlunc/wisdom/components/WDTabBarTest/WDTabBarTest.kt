package io.github.wlunc.wisdom.components.WDTabBar

import io.github.wlunc.wisdom.components.composites.WDTabBar.WDTabBarAccessory
import io.github.wlunc.wisdom.components.composites.WDTabBar.WDTabBarAccessoryTone
import io.github.wlunc.wisdom.components.composites.WDTabBar.WDTabBarContract
import io.github.wlunc.wisdom.components.composites.WDTabBar.WDTabBarGeometry
import io.github.wlunc.wisdom.components.composites.WDTabBar.WDTabBarItem
import io.github.wlunc.wisdom.foundation.generated.WDIconName
import io.github.wlunc.wisdom.foundation.generated.WDSize
import io.github.wlunc.wisdom.foundation.generated.wdDarkColors
import io.github.wlunc.wisdom.foundation.generated.wdLightColors
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class WDTabBarTest {
    @Test fun `frozen contract with string selection and accessory slot`() {
        assertEquals(listOf("items", "selection", "accessory"), WDTabBarContract.params)
        assertTrue(WDTabBarContract.defaults.isEmpty())
        assertTrue(WDTabBarContract.enums.isEmpty())
        assertEquals(listOf("items", "accessory"), WDTabBarContract.slots)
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

    @Test fun `accessory defaults to middle slot per item count`() {
        // 文档 15 6.2：缺省 slotIndex = floor(n/2)。
        assertEquals(1, WDTabBarGeometry.defaultAccessorySlot(2))
        assertEquals(1, WDTabBarGeometry.defaultAccessorySlot(3))
        assertEquals(2, WDTabBarGeometry.defaultAccessorySlot(4))
        assertEquals(2, WDTabBarGeometry.defaultAccessorySlot(5))
        listOf(2, 3, 4, 5).forEach { n ->
            assertEquals(WDTabBarGeometry.defaultAccessorySlot(n), WDTabBarGeometry.accessorySlot(null, n))
        }
    }

    @Test fun `accessory slot index clamps into zero to item count`() {
        // 有效域 0..n；越界夹取，不崩溃、不产生第二个动作位（文档 15 6.1）。
        assertEquals(0, WDTabBarGeometry.accessorySlot(-3, 4))
        assertEquals(0, WDTabBarGeometry.accessorySlot(0, 4))
        assertEquals(4, WDTabBarGeometry.accessorySlot(4, 4))
        assertEquals(4, WDTabBarGeometry.accessorySlot(9, 4))
        assertEquals(2, WDTabBarGeometry.accessorySlot(2, 4))
    }

    @Test fun `tab width equals remaining width divided by n`() {
        // 文档 15 7.2 与 7.3：内容宽 = W - 2 x space.2 = W - 8；动作位列宽 48。
        val accessoryWidth = WDSize.touchTargetMin.value
        val expected = mapOf(
            320f to (66.0f to 52.8f),
            360f to (76.0f to 60.8f),
            375f to (79.75f to 63.8f),
            390f to (83.5f to 66.8f),
            414f to (89.5f to 71.6f),
        )
        expected.forEach { (screen, values) ->
            val content = screen - 8f
            assertEquals("4 Tab at $screen", values.first, WDTabBarGeometry.tabWidth(content, accessoryWidth, 4), 0.001f)
            assertEquals("5 Tab at $screen", values.second, WDTabBarGeometry.tabWidth(content, accessoryWidth, 5), 0.001f)
        }
    }

    @Test fun `tab width without accessory is content width over n`() {
        // 旧重载不传 accessory 时退化为内容宽 / n，几何与改动前一致。
        assertEquals(100.75f, WDTabBarGeometry.tabWidth(403f, 0f, 4), 0.001f)
        assertEquals(80.6f, WDTabBarGeometry.tabWidth(403f, 0f, 5), 0.001f)
    }

    @Test fun `four tabs keep accessory center on content center`() {
        // 4 Tab + 动作位：内容宽 403、Tab 88.75、动作位中心 = 4 + 2 x 88.75 + 24 = 205.5 = 411 / 2。
        val content = 403f
        val tabWidth = WDTabBarGeometry.tabWidth(content, WDSize.touchTargetMin.value, 4)
        val offset = WDTabBarGeometry.accessoryOffset(2, tabWidth)
        assertEquals(177.5f, offset, 0.001f)
        assertEquals(201.5f, offset + WDSize.touchTargetMin.value / 2f, 0.001f)
        assertEquals(411f / 2f, 4f + offset + WDSize.touchTargetMin.value / 2f, 0.001f)
    }

    @Test fun `accessory value type carries disabled channel and slot override`() {
        val accessory = WDTabBarAccessory(WDIconName.Add, "记一下") {}
        assertNull(accessory.slotIndex)
        assertTrue(accessory.isEnabled)
        assertEquals(WDIconName.Add, accessory.icon)
        assertEquals("记一下", accessory.label)
        val disabled = accessory.copy(slotIndex = 0, isEnabled = false)
        assertEquals(0, disabled.slotIndex)
        assertFalse(disabled.isEnabled)
    }

    @Test fun `icon on brand picks the higher contrast token per scheme`() {
        // 浅色端 text.brand 深 -> text.on-dark（白）；深色端 text.brand 浅 -> text.on-light-primary。
        assertEquals(wdLightColors.textOnDark, WDTabBarAccessoryTone.iconOnBrand(wdLightColors))
        assertEquals(wdDarkColors.textOnLightPrimary, WDTabBarAccessoryTone.iconOnBrand(wdDarkColors))
        val light = WDTabBarAccessoryTone.contrastRatio(wdLightColors.textBrand, wdLightColors.textOnDark)
        val dark = WDTabBarAccessoryTone.contrastRatio(wdDarkColors.textBrand, wdDarkColors.textOnLightPrimary)
        assertEquals(4.86f, light, 0.1f)
        assertEquals(8.94f, dark, 0.01f)
        assertTrue("动作位图标对圆底必须过文字 4.5:1", light >= 4.5f && dark >= 4.5f)
    }

    @Test fun `accessory geometry freezes 44 circle in a 48 column`() {
        // 布局断言可机器化的一半：44 视觉圆与 48 列宽来自组件几何常量（另一半是真机/截图，见 UI 矩阵边界）。
        assertEquals(44f, WDTabBarGeometry.accessoryVisualSize().value, 0.001f)
        assertEquals(48f, WDTabBarGeometry.accessoryColumnWidth().value, 0.001f)
        assertEquals(24f, WDSize.iconLg.value, 0.001f)
    }

    @Test fun `accessory visual identity comes from frozen tokens`() {
        // 文档 15 7.1：视觉圆 44 / 图标 24（两端钉死）/ 热区列宽 48。
        assertEquals(44f, WDSize.controlMd.value, 0.001f)
        assertEquals(24f, WDSize.iconLg.value, 0.001f)
        assertEquals(48f, WDSize.touchTargetMin.value, 0.001f)
    }
}
