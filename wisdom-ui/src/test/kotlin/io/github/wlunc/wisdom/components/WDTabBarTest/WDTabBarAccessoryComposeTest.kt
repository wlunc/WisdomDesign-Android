package io.github.wlunc.wisdom.components.WDTabBar

import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.SemanticsNode
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertHasClickAction
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.click
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.LayoutDirection
import io.github.wlunc.wisdom.components.composites.WDTabBar.WDTabBar
import io.github.wlunc.wisdom.components.composites.WDTabBar.WDTabBarAccessory
import io.github.wlunc.wisdom.components.composites.WDTabBar.WDTabBarItem
import io.github.wlunc.wisdom.foundation.accessibility.LocalWDHaptics
import io.github.wlunc.wisdom.foundation.accessibility.WDHaptics
import io.github.wlunc.wisdom.foundation.generated.WDIconName
import io.github.wlunc.wisdom.foundation.generated.WDSize
import io.github.wlunc.wisdom.foundation.generated.WDSpacing
import io.github.wlunc.wisdom.foundation.theme.WDTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * N1 附属动作位的 Compose 语义 / 点击 / 几何测试（JVM + Robolectric，无仪器测试）。
 *
 * 覆盖：Role.Button + contentDescription、不挂 selected、不参与 Tab 计数、点击不改 selection、
 * 禁用保留在树里不可激活且不触觉、热区 48 列 x 栏高、Tab 在剩余宽度等分、320/360、AX3、RTL。
 *
 * 视觉/截图校验边界（不得写成已通过）：Robolectric 下 captureToImage() 抛 ComposeTimeoutException
 * (2026-11-29 实测 :wisdom-ui:testDebugUnitTest --tests '*WDTabBarAccessoryPixelTest*')；仓内没有
 * screenshot 测试任务、adb 不可用 ⇒ 像素级与真机 UI 矩阵未验证；44 视觉圆只由几何常量 + 令牌断言覆盖。
 */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w411dp-h891dp")
class WDTabBarAccessoryComposeTest {
    @get:Rule
    val rule = createComposeRule()

    private val fourItems = listOf(
        WDTabBarItem("home", WDIconName.Home, "首页"),
        WDTabBarItem("stock", WDIconName.Search, "库存"),
        WDTabBarItem("plan", WDIconName.Todo, "方案"),
        WDTabBarItem("buy", WDIconName.Members, "采购"),
    )
    private val fiveItems = fourItems + WDTabBarItem("photo", WDIconName.Photo, "照片")
    private val accessoryLabel = "记一下"

    private class RecordingHaptics : WDHaptics {
        var presses = 0
        override fun press() { presses++ }
        override fun toggle() { presses++ }
    }

    private fun pxToDp(px: Float): Float = px / rule.density.density

    private fun tabBounds() =
        rule.onAllNodes(SemanticsMatcher.expectValue(SemanticsProperties.Role, Role.Tab))
            .fetchSemanticsNodes()
            .map { it.boundsInRoot }

    private fun accessoryBounds() =
        rule.onNodeWithContentDescription(accessoryLabel).fetchSemanticsNode().boundsInRoot

    private fun barWidthDp(): Float = pxToDp(rule.onRoot().fetchSemanticsNode().boundsInRoot.width)

    @Test
    fun accessoryIsAButtonSiblingWithoutTabRoleOrSelection() {
        rule.setContent {
            WDTheme {
                WDTabBar(
                    items = fourItems,
                    selection = "home",
                    onSelectionChange = {},
                    accessory = WDTabBarAccessory(WDIconName.Add, accessoryLabel) {},
                )
            }
        }
        assertEquals("Tab 只有 4 个，动作位不计入 Tab 计数", 4, tabBounds().size)
        rule.onNodeWithContentDescription(accessoryLabel)
            .assert(SemanticsMatcher.expectValue(SemanticsProperties.Role, Role.Button))
            .assert(SemanticsMatcher.keyNotDefined(SemanticsProperties.Selected))
            .assert(SemanticsMatcher.keyNotDefined(SemanticsProperties.CollectionItemInfo))
            .assertHasClickAction()
            .assertIsEnabled()
    }

    @Test
    fun tabCountEqualsItemCountAndExcludesAccessory() {
        rule.setContent {
            WDTheme {
                WDTabBar(
                    items = fiveItems,
                    selection = "home",
                    onSelectionChange = {},
                    accessory = WDTabBarAccessory(WDIconName.Add, accessoryLabel) {},
                )
            }
        }
        assertEquals("5 个 Tab 就报 5 个，动作位不计入", 5, tabBounds().size)
        rule.onNodeWithContentDescription(accessoryLabel)
            .assert(SemanticsMatcher.expectValue(SemanticsProperties.Role, Role.Button))
            .assert(SemanticsMatcher.keyNotDefined(SemanticsProperties.Selected))
    }

    @Test
    fun accessoryIsLastInTreeOrderAfterAllTabs() {
        rule.setContent {
            WDTheme {
                WDTabBar(
                    items = fourItems,
                    selection = "home",
                    onSelectionChange = {},
                    accessory = WDTabBarAccessory(WDIconName.Add, accessoryLabel) {},
                )
            }
        }
        val labels = mutableListOf<String>()
        fun walk(node: SemanticsNode) {
            if (node.config.contains(SemanticsProperties.ContentDescription)) {
                labels += node.config[SemanticsProperties.ContentDescription].first()
            }
            node.children.forEach { walk(it) }
        }
        walk(rule.onRoot(useUnmergedTree = true).fetchSemanticsNode())
        // 树序 = Tab 各项 -> 动作位：读屏顺序据此，不按视觉中间位置。
        assertEquals(listOf("首页", "库存", "方案", "采购", accessoryLabel), labels)
    }

    @Test
    fun accessoryTouchRunsOnlyTheCallerActionWithoutSelectionCallback() {
        val selection = mutableStateOf("home")
        var selectionChanges = 0
        var actions = 0
        rule.setContent {
            WDTheme {
                WDTabBar(
                    items = fourItems,
                    selection = selection.value,
                    onSelectionChange = { selectionChanges++; selection.value = it },
                    accessory = WDTabBarAccessory(WDIconName.Add, accessoryLabel) { actions++ },
                )
            }
        }
        rule.onNodeWithContentDescription(accessoryLabel).performTouchInput { click() }
        rule.waitForIdle()
        assertEquals(1, actions)
        assertEquals("动作位不得回调 onSelectionChange", 0, selectionChanges)
        assertEquals("动作位不得改变 selection", "home", selection.value)
    }

    @Test
    fun tabClickChangesSelectionWithoutRunningTheAccessory() {
        val selection = mutableStateOf("home")
        var actions = 0
        rule.setContent {
            WDTheme {
                WDTabBar(
                    items = fourItems,
                    selection = selection.value,
                    onSelectionChange = { selection.value = it },
                    accessory = WDTabBarAccessory(WDIconName.Add, accessoryLabel) { actions++ },
                )
            }
        }
        rule.onNodeWithContentDescription("库存").performClick()
        rule.waitForIdle()
        assertEquals("stock", selection.value)
        assertEquals(0, actions)
    }

    @Test
    fun disabledAccessoryStaysInTreeButNeverActivates() {
        var actions = 0
        rule.setContent {
            WDTheme {
                WDTabBar(
                    items = fourItems,
                    selection = "home",
                    onSelectionChange = {},
                    accessory = WDTabBarAccessory(WDIconName.Add, accessoryLabel, isEnabled = false) { actions++ },
                )
            }
        }
        rule.onNodeWithContentDescription(accessoryLabel)
            .assert(SemanticsMatcher.expectValue(SemanticsProperties.Role, Role.Button))
            .assertIsNotEnabled()
        // 两条路径都不可激活：语义 click（Compose 保留 OnClick action 但内部按 enabled 拦截）与真实触摸命中。
        rule.onNodeWithContentDescription(accessoryLabel).performClick()
        rule.onNodeWithContentDescription(accessoryLabel).performTouchInput { click() }
        rule.waitForIdle()
        assertEquals("禁用动作位不得执行 action", 0, actions)
        assertEquals("禁用不隐藏：4 个 Tab 仍在", 4, tabBounds().size)
    }

    @Test
    fun pressHapticsFireOnce() {
        val haptics = RecordingHaptics()
        rule.setContent {
            CompositionLocalProvider(LocalWDHaptics provides haptics) {
                WDTheme {
                    WDTabBar(
                        items = fourItems,
                        selection = "home",
                        onSelectionChange = {},
                        accessory = WDTabBarAccessory(WDIconName.Add, accessoryLabel) {},
                    )
                }
            }
        }
        rule.onNodeWithContentDescription(accessoryLabel).performClick()
        rule.waitForIdle()
        assertEquals("一次操作一次触觉", 1, haptics.presses)
    }

    @Test
    fun disabledAccessoryEmitsNoHaptics() {
        val haptics = RecordingHaptics()
        rule.setContent {
            CompositionLocalProvider(LocalWDHaptics provides haptics) {
                WDTheme {
                    WDTabBar(
                        items = fourItems,
                        selection = "home",
                        onSelectionChange = {},
                        accessory = WDTabBarAccessory(WDIconName.Add, accessoryLabel, isEnabled = false) {},
                    )
                }
            }
        }
        rule.onNodeWithContentDescription(accessoryLabel).performTouchInput { click() }
        rule.waitForIdle()
        assertEquals(0, haptics.presses)
    }

    @Test
    fun defaultSlotUsesFixedColumnAtContentCenter() {
        rule.setContent {
            WDTheme {
                WDTabBar(
                    items = fourItems,
                    selection = "home",
                    onSelectionChange = {},
                    accessory = WDTabBarAccessory(WDIconName.Add, accessoryLabel) {},
                )
            }
        }
        val tabs = tabBounds()
        val accessory = accessoryBounds()
        assertEquals("动作位列宽 = 48（热区）", 48f, pxToDp(accessory.width), 1f)
        assertEquals("动作位热区高 = 栏高 56", 56f, pxToDp(accessory.height), 1f)
        assertTrue(
            "热区必须 >= 48 x 48",
            pxToDp(accessory.width) >= 48f - 1f && pxToDp(accessory.height) >= 48f - 1f,
        )
        val tabWidth = (barWidthDp() - 2 * WDSpacing.s2.value - WDSize.touchTargetMin.value) / 4f
        tabs.forEach { assertEquals("Tab 在剩余宽度等分", tabWidth, pxToDp(it.width), 1.5f) }
        assertEquals("动作位左边界 = 左 2 个 Tab 之后", tabs[1].right, accessory.left, 1f)
        assertEquals("动作位右边界 = 下一个 Tab 起点", tabs[2].left, accessory.right, 1f)
        val contentCenter = (tabs.first().left + tabs.last().right) / 2f
        assertEquals("4 Tab 时动作位中心 = 内容区中心", contentCenter, (accessory.left + accessory.right) / 2f, 1f)
        assertEquals("动作位栏内垂直居中", pxToDp(accessory.height) / 2f, pxToDp(accessory.top + accessory.height / 2f), 1f)
    }

    @Test
    @Config(qualifiers = "w320dp-h640dp")
    fun fiveTabsAt320KeepMinimumTabWidthAndFixedAccessoryColumn() {
        rule.setContent {
            WDTheme {
                WDTabBar(
                    items = fiveItems,
                    selection = "home",
                    onSelectionChange = {},
                    accessory = WDTabBarAccessory(WDIconName.Add, accessoryLabel) {},
                )
            }
        }
        val tabs = tabBounds()
        val accessory = accessoryBounds()
        assertEquals(5, tabs.size)
        val expectedTab = (barWidthDp() - 2 * WDSpacing.s2.value - WDSize.touchTargetMin.value) / 5f
        assertEquals(52.8f, expectedTab, 1f)
        tabs.forEach { tab ->
            assertTrue("320 下每 Tab 宽必须 >= 48，实测 ${pxToDp(tab.width)}", pxToDp(tab.width) >= 48f - 1f)
            assertEquals(expectedTab, pxToDp(tab.width), 1.5f)
        }
        // 动作位不放大：320 下仍是 48 列 x 56 高。
        assertEquals(48f, pxToDp(accessory.width), 1f)
        assertEquals(56f, pxToDp(accessory.height), 1f)
        tabs.forEachIndexed { index, rect ->
            if (index > 0) {
                assertTrue("Tab 不得重叠", tabs[index - 1].right <= rect.left + 1f)
            }
        }
        val slotLeft = tabs[1].right
        assertEquals("动作位落在第 2 个 Tab 之后（缺省 floor(n/2)）", slotLeft, accessory.left, 1f)
    }

    @Test
    @Config(qualifiers = "w360dp-h640dp")
    fun fiveTabsAt360KeepMinimumTabWidth() {
        rule.setContent {
            WDTheme {
                WDTabBar(
                    items = fiveItems,
                    selection = "home",
                    onSelectionChange = {},
                    accessory = WDTabBarAccessory(WDIconName.Add, accessoryLabel) {},
                )
            }
        }
        val tabs = tabBounds()
        val expectedTab = (barWidthDp() - 2 * WDSpacing.s2.value - WDSize.touchTargetMin.value) / 5f
        assertEquals(60.8f, expectedTab, 1f)
        tabs.forEach { tab ->
            assertTrue("360 下每 Tab 宽必须 >= 48，实测 ${pxToDp(tab.width)}", pxToDp(tab.width) >= 48f - 1f)
            assertEquals(expectedTab, pxToDp(tab.width), 1.5f)
        }
        assertEquals("动作位仍固定 48 列", 48f, pxToDp(accessoryBounds().width), 1f)
    }

    @Test
    @Config(qualifiers = "w320dp-h640dp")
    fun fourTabsAt320KeepMinimumTabWidthAndCenteredAccessory() {
        rule.setContent {
            WDTheme {
                WDTabBar(
                    items = fourItems,
                    selection = "home",
                    onSelectionChange = {},
                    accessory = WDTabBarAccessory(WDIconName.Add, accessoryLabel) {},
                )
            }
        }
        val tabs = tabBounds()
        val expectedTab = (barWidthDp() - 2 * WDSpacing.s2.value - WDSize.touchTargetMin.value) / 4f
        assertEquals(66.0f, expectedTab, 1f)
        tabs.forEach { tab ->
            assertTrue("320 下每 Tab 宽必须 >= 48，实测 ${pxToDp(tab.width)}", pxToDp(tab.width) >= 48f - 1f)
            assertEquals(expectedTab, pxToDp(tab.width), 1.5f)
        }
        val accessory = accessoryBounds()
        val contentCenter = (tabs.first().left + tabs.last().right) / 2f
        assertEquals("320 下 4 Tab 动作位仍在内容中心", contentCenter, (accessory.left + accessory.right) / 2f, 1f)
    }

    @Test
    fun largeFontScaleDoesNotGrowTheAccessoryOrReflowTabs() {
        val base = rule.density
        rule.setContent {
            CompositionLocalProvider(LocalDensity provides Density(base.density, 1.3f)) {
                WDTheme {
                    WDTabBar(
                        items = fourItems,
                        selection = "home",
                        onSelectionChange = {},
                        accessory = WDTabBarAccessory(WDIconName.Add, accessoryLabel) {},
                    )
                }
            }
        }
        val tabs = tabBounds()
        val accessory = accessoryBounds()
        assertEquals("AX3 下动作位不放大（宽）", 48f, pxToDp(accessory.width), 1f)
        assertEquals("AX3 下动作位不放大（高/不换行）", 56f, pxToDp(accessory.height), 1f)
        val tabWidth = (barWidthDp() - 2 * WDSpacing.s2.value - WDSize.touchTargetMin.value) / 4f
        tabs.forEach { assertEquals("AX3 下 Tab 不横向 reflow", tabWidth, pxToDp(it.width), 1.5f) }
        assertEquals("动作位仍在栏内单行居中", 28f, pxToDp(accessory.top + accessory.height / 2f), 1f)
    }

    @Test
    fun rtlMirrorsTheWholeBarAndKeepsLogicalSlot() {
        rule.setContent {
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                WDTheme {
                    WDTabBar(
                        items = fourItems,
                        selection = "home",
                        onSelectionChange = {},
                        accessory = WDTabBarAccessory(WDIconName.Add, accessoryLabel) {},
                    )
                }
            }
        }
        val tabs = tabBounds()
        assertTrue("RTL 下第 1 个 Tab 在最右", tabs[0].left > tabs[1].left)
        assertTrue("RTL 下最后一个 Tab 在最左", tabs[3].left < tabs[2].left)
        val accessory = accessoryBounds()
        assertEquals("RTL 下动作位仍是 48 列", 48f, pxToDp(accessory.width), 1f)
        val contentCenter = (tabs.first().left + tabs.last().right) / 2f
        assertEquals("4 Tab 时 RTL 动作位仍在正中", contentCenter, (accessory.left + accessory.right) / 2f, 1f)
    }

    @Test
    fun slotIndexEndsAreClampedAndPlaced() {
        rule.setContent {
            WDTheme {
                WDTabBar(
                    items = fourItems,
                    selection = "home",
                    onSelectionChange = {},
                    accessory = WDTabBarAccessory(WDIconName.Add, accessoryLabel, slotIndex = 99) {},
                )
            }
        }
        val tabs = tabBounds()
        val accessory = accessoryBounds()
        assertEquals("越界 slotIndex 夹到 n：动作位在最右", tabs.last().right, accessory.left, 1f)
        assertEquals(48f, pxToDp(accessory.width), 1f)
    }

    @Test
    fun negativeSlotIndexClampsToStart() {
        rule.setContent {
            WDTheme {
                WDTabBar(
                    items = fourItems,
                    selection = "home",
                    onSelectionChange = {},
                    accessory = WDTabBarAccessory(WDIconName.Add, accessoryLabel, slotIndex = -5) {},
                )
            }
        }
        val tabs = tabBounds()
        val accessory = accessoryBounds()
        assertEquals("越界 slotIndex 夹到 0：动作位右侧紧接第 1 个 Tab", tabs.first().left, accessory.right, 1f)
        assertEquals(
            "动作位左边界 = 内容区左边界（前移一个动作位列宽）",
            tabs.first().left - 48f * rule.density.density,
            accessory.left,
            1f,
        )
    }

    @Test
    fun legacyOverloadWithoutAccessoryKeepsEqualTabsAndNoButton() {
        rule.setContent {
            WDTheme {
                WDTabBar(items = fourItems, selection = "home", onSelectionChange = {})
            }
        }
        assertEquals(4, tabBounds().size)
        assertEquals(
            "旧重载不出现按钮节点",
            0,
            rule.onAllNodes(SemanticsMatcher.expectValue(SemanticsProperties.Role, Role.Button))
                .fetchSemanticsNodes().size,
        )
        val tabWidth = (barWidthDp() - 2 * WDSpacing.s2.value) / 4f
        tabBounds().forEach { assertEquals("旧重载 Tab 等分内容宽", tabWidth, pxToDp(it.width), 1.5f) }
    }
}
