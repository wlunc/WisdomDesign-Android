package io.github.wlunc.wisdom.components.WDListRow

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assertHasClickAction
import androidx.compose.ui.test.click
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTouchInput
import io.github.wlunc.wisdom.components.composites.WDStatusSelector.WDStatusOption
import io.github.wlunc.wisdom.components.composites.WDStatusSelector.WDStatusSelector
import io.github.wlunc.wisdom.components.composites.WDStatusSelector.WDStatusTone
import io.github.wlunc.wisdom.components.primitives.WDListRow.WDListRowWithAccessory
import io.github.wlunc.wisdom.foundation.generated.WDIconName
import io.github.wlunc.wisdom.foundation.generated.WDSize
import io.github.wlunc.wisdom.foundation.generated.WDSpacing
import io.github.wlunc.wisdom.foundation.theme.WDTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * t2 · 18-A 行变体的 Compose 语义/点击分流测试（JVM + Robolectric，无仪器测试）。
 *
 * 覆盖：
 * 1) 两焦点：文字区与 accessory 是两个独立可点击语义节点（外层不 mergeDescendants）；
 * 2) 点 accessory（语义点击 + 真实触摸命中）只触发 accessory，不触发行 onClick；
 * 3) accessory 槽位空白区（未命中任何控件）不触发行 onClick；
 * 4) 点文字区只触发行 onClick，不触发 accessory；
 * 5) 窄屏纵排分支（stacked）下仍是两个独立节点且分流不变；
 * 6) 行无 onClick 时文字区不可点击、accessory 仍独立可点；
 * 7) 38 选择器放进 accessory 时只改选择、不触发行 action（accessory 三段各自独立）。
 */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w411dp-h891dp")
class WDListRowWithAccessoryComposeTest {
    @get:Rule
    val rule = createComposeRule()

    private val rowLabel = "菠菜 冰箱 500 g"

    private val radioMatcher =
        SemanticsMatcher.expectValue(SemanticsProperties.Role, Role.RadioButton)
    private val buttonMatcher =
        SemanticsMatcher.expectValue(SemanticsProperties.Role, Role.Button)

    @Composable
    private fun RowUnderTest(
        onRowClick: () -> Unit,
        onAccessoryClick: () -> Unit,
        rowActionEnabled: Boolean = true,
    ) {
        WDListRowWithAccessory(
            title = "菠菜",
            subtitle = "冰箱 · 500 g",
            accessibilityLabel = rowLabel,
            onClick = if (rowActionEnabled) onRowClick else null,
            accessory = {
                BasicText(
                    text = "编辑",
                    modifier = Modifier.clickable(onClick = onAccessoryClick),
                )
            },
        )
    }

    @Test
    fun rowAndAccessoryAreTwoIndependentClickTargets() {
        rule.setContent {
            WDTheme { RowUnderTest(onRowClick = {}, onAccessoryClick = {}) }
        }
        rule.onNodeWithContentDescription(rowLabel).assertHasClickAction()
        rule.onNodeWithText("编辑").assertHasClickAction()
        assertEquals(
            "文字区与 accessory 应为两个独立可点击节点",
            2,
            rule.onAllNodes(hasClickAction()).fetchSemanticsNodes().size,
        )
        val textNode = rule.onNodeWithContentDescription(rowLabel).fetchSemanticsNode()
        val accessoryNode = rule.onNodeWithText("编辑").fetchSemanticsNode()
        assertTrue(
            "横排时 accessory 应在文字区右侧，而不是并入同一个节点",
            accessoryNode.boundsInRoot.left >= textNode.boundsInRoot.right,
        )
        assertNotEquals(textNode.id, accessoryNode.id)
    }

    @Test
    fun accessorySemanticClickDoesNotTriggerRowAction() {
        var rowClicks = 0
        var accessoryClicks = 0
        rule.setContent {
            WDTheme {
                RowUnderTest(
                    onRowClick = { rowClicks++ },
                    onAccessoryClick = { accessoryClicks++ },
                )
            }
        }
        rule.onNodeWithText("编辑").performClick()
        rule.waitForIdle()
        assertEquals(1, accessoryClicks)
        assertEquals(0, rowClicks)
    }

    @Test
    fun accessoryTouchAtCenterDoesNotTriggerRowAction() {
        var rowClicks = 0
        var accessoryClicks = 0
        rule.setContent {
            WDTheme {
                RowUnderTest(
                    onRowClick = { rowClicks++ },
                    onAccessoryClick = { accessoryClicks++ },
                )
            }
        }
        // 真实触摸按坐标命中，验证分流不是只靠语义 action。
        rule.onNodeWithText("编辑").performTouchInput { click() }
        rule.waitForIdle()
        assertEquals(1, accessoryClicks)
        assertEquals(0, rowClicks)
    }

    @Test
    fun accessorySlotBlankAreaDoesNotTriggerRowAction() {
        var rowClicks = 0
        var accessoryClicks = 0
        rule.setContent {
            WDTheme {
                WDListRowWithAccessory(
                    title = "菠菜",
                    accessibilityLabel = rowLabel,
                    onClick = { rowClicks++ },
                    accessory = {
                        Box(
                            modifier = Modifier
                                .width(WDSize.tooltipMaxWidth)
                                .height(WDSize.touchTargetMin)
                                .testTag("accessory-slot"),
                            contentAlignment = Alignment.CenterEnd,
                        ) {
                            BasicText(
                                text = "编辑",
                                modifier = Modifier
                                    .width(WDSpacing.s9 * 2f)
                                    .clickable(onClick = { accessoryClicks++ }),
                            )
                        }
                    },
                )
            }
        }
        // 槽位左侧 8px 是空白（控件只有右侧 80dp），点击不得冒泡成行点击。
        rule.onNodeWithTag("accessory-slot").performTouchInput {
            click(Offset(8f, center.y))
        }
        rule.waitForIdle()
        assertEquals("accessory 槽位空白区不得触发行 action", 0, rowClicks)
        assertEquals(0, accessoryClicks)
    }

    @Test
    fun textAreaTouchAtCenterTriggersRowActionOnly() {
        var rowClicks = 0
        var accessoryClicks = 0
        rule.setContent {
            WDTheme {
                RowUnderTest(
                    onRowClick = { rowClicks++ },
                    onAccessoryClick = { accessoryClicks++ },
                )
            }
        }
        rule.onNodeWithContentDescription(rowLabel).performTouchInput { click() }
        rule.waitForIdle()
        assertEquals(1, rowClicks)
        assertEquals(0, accessoryClicks)
    }

    @Test
    @Config(qualifiers = "w320dp-h640dp")
    fun stackedLayoutKeepsAccessoryIndependent() {
        var rowClicks = 0
        var accessoryClicks = 0
        rule.setContent {
            WDTheme {
                // 320dp 屏宽 < 360dp 断点 ⇒ 纵排（title 在上、accessory 第二行）。
                RowUnderTest(
                    onRowClick = { rowClicks++ },
                    onAccessoryClick = { accessoryClicks++ },
                )
            }
        }
        assertEquals(
            "纵排时仍应是两个独立可点击节点",
            2,
            rule.onAllNodes(hasClickAction()).fetchSemanticsNodes().size,
        )
        val textNode = rule.onNodeWithContentDescription(rowLabel).fetchSemanticsNode()
        val accessoryNode = rule.onNodeWithText("编辑").fetchSemanticsNode()
        assertTrue(
            "纵排时 accessory 应在文字区下方（证明走了 stacked 分支）",
            accessoryNode.boundsInRoot.top >= textNode.boundsInRoot.bottom,
        )
        rule.onNodeWithText("编辑").performTouchInput { click() }
        rule.waitForIdle()
        assertEquals(1, accessoryClicks)
        assertEquals(0, rowClicks)
    }

    @Test
    fun withoutRowActionTextAreaStaysNonClickableButAccessoryRemainsClickable() {
        rule.setContent {
            WDTheme {
                RowUnderTest(
                    onRowClick = {},
                    onAccessoryClick = {},
                    rowActionEnabled = false,
                )
            }
        }
        rule.onNodeWithContentDescription(rowLabel).assertExists()
        assertEquals(
            "行无 action 时只应剩 accessory 一个可点击节点",
            1,
            rule.onAllNodes(hasClickAction()).fetchSemanticsNodes().size,
        )
    }

    @Test
    fun statusSelectorAccessoryUpdatesSelectionWithoutRowAction() {
        var rowClicks = 0
        val selection = mutableStateOf("full")
        val options = listOf(
            WDStatusOption("full", "充足", WDIconName.StatusAvailable, WDStatusTone.Success),
            WDStatusOption("low", "少量", WDIconName.StatusLimited, WDStatusTone.Warning),
            WDStatusOption("none", "没了", WDIconName.StatusUnavailable, WDStatusTone.Danger),
        )
        rule.setContent {
            WDTheme {
                WDListRowWithAccessory(
                    title = "菠菜",
                    subtitle = "冰箱 · 500 g",
                    accessibilityLabel = rowLabel,
                    onClick = { rowClicks++ },
                    accessory = {
                        Box(modifier = Modifier.width(WDSize.fieldMinWidth)) {
                            WDStatusSelector(
                                options = options,
                                selection = selection.value,
                                onSelectionChange = { selection.value = it },
                                label = "库存状态",
                            )
                        }
                    },
                )
            }
        }
        // 两焦点结构：行文字区唯一 Button + accessory 三段各自 RadioButton，且标签不合并。
        assertEquals(1, rule.onAllNodes(buttonMatcher).fetchSemanticsNodes().size)
        assertEquals(3, rule.onAllNodes(radioMatcher).fetchSemanticsNodes().size)
        val rowNode = rule.onNodeWithContentDescription(rowLabel).fetchSemanticsNode()
        val groupNode = rule.onNodeWithContentDescription("库存状态").fetchSemanticsNode()
        assertEquals(listOf(rowLabel), rowNode.config[SemanticsProperties.ContentDescription])
        assertEquals(listOf("库存状态"), groupNode.config[SemanticsProperties.ContentDescription])
        assertNotEquals(rowNode.id, groupNode.id)

        // 注意：不能用 isSelectable() 定位选项——行文字区也暴露 Selected 语义（整行选中态），
        // 会排在 selector 选项之前。这里按选项文本定位 RadioButton 合并节点。
        rule.onNodeWithText("少量").performClick()
        rule.waitForIdle()
        assertEquals("low", selection.value)
        assertEquals("点 accessory 内的选择器不得触发行 action", 0, rowClicks)

        rule.onNodeWithContentDescription(rowLabel).performClick()
        rule.waitForIdle()
        assertEquals(1, rowClicks)
        assertEquals("low", selection.value)
    }
}
