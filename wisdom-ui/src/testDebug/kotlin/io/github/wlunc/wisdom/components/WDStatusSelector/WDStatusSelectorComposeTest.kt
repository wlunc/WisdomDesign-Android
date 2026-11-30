package io.github.wlunc.wisdom.components.WDStatusSelector

import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assertHeightIsAtLeast
import androidx.compose.ui.test.assertIsNotSelected
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import io.github.wlunc.wisdom.components.composites.WDStatusSelector.WDStatusOption
import io.github.wlunc.wisdom.components.composites.WDStatusSelector.WDStatusSelector
import io.github.wlunc.wisdom.components.composites.WDStatusSelector.WDStatusTone
import io.github.wlunc.wisdom.foundation.generated.WDIconName
import io.github.wlunc.wisdom.foundation.generated.WDSize
import io.github.wlunc.wisdom.foundation.theme.WDTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * t2 · 38 状态选择器的 Compose 语义/点击测试（JVM + Robolectric）。
 *
 * 覆盖：
 * 1) 三段各自是独立 RadioButton 语义元素（两焦点/多焦点不是整组一个节点）；
 * 2) 选中态由 selectable 的 selected 表达；组标签与 48dp 热区可见；
 * 3) 点未选项写一次选择；点已选项不重复回调（“选中即写、点已选不重复”）；
 * 4) positionText 走调用方分隔符拼接（库内零文案）。
 */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w411dp-h891dp")
class WDStatusSelectorComposeTest {
    @get:Rule
    val rule = createComposeRule()

    private val radioMatcher = SemanticsMatcher.expectValue(SemanticsProperties.Role, Role.RadioButton)

    private fun options(): List<WDStatusOption> = listOf(
        WDStatusOption("full", "充足", WDIconName.StatusAvailable, WDStatusTone.Success),
        WDStatusOption("low", "少量", WDIconName.StatusLimited, WDStatusTone.Warning),
        WDStatusOption("none", "没了", WDIconName.StatusUnavailable, WDStatusTone.Danger),
    )

    @Test
    fun everyOptionIsAnIndependentRadioElement() {
        rule.setContent {
            WDTheme {
                WDStatusSelector(
                    options = options(),
                    selection = "low",
                    onSelectionChange = {},
                    label = "库存状态",
                )
            }
        }
        assertEquals(
            "2..4 段每段都应是独立 RadioButton 语义节点",
            3,
            rule.onAllNodes(radioMatcher).fetchSemanticsNodes().size,
        )
        rule.onAllNodes(radioMatcher)[1].assertIsSelected()
        rule.onAllNodes(radioMatcher)[0].assertIsNotSelected()
        rule.onAllNodes(radioMatcher)[2].assertIsNotSelected()
    }

    @Test
    fun groupLabelAndTouchTargetAreExposed() {
        rule.setContent {
            WDTheme {
                WDStatusSelector(
                    options = options(),
                    selection = "full",
                    onSelectionChange = {},
                    label = "库存状态",
                )
            }
        }
        rule.onNodeWithContentDescription("库存状态").assertExists()
        rule.onNodeWithContentDescription("库存状态").assertHeightIsAtLeast(WDSize.touchTargetMin)
        rule.onNode(SemanticsMatcher.keyIsDefined(SemanticsProperties.SelectableGroup)).assertExists()
    }

    @Test
    fun clickingUnselectedOptionWritesSelectionOnce() {
        var calls = 0
        var lastSelection = ""
        rule.setContent {
            WDTheme {
                WDStatusSelector(
                    options = options(),
                    selection = "full",
                    onSelectionChange = {
                        calls++
                        lastSelection = it
                    },
                    label = "库存状态",
                )
            }
        }
        rule.onAllNodes(radioMatcher)[1].performClick()
        rule.waitForIdle()
        assertEquals(1, calls)
        assertEquals("low", lastSelection)
    }

    @Test
    fun clickingSelectedOptionDoesNotRepeatSelection() {
        var calls = 0
        rule.setContent {
            WDTheme {
                WDStatusSelector(
                    options = options(),
                    selection = "full",
                    onSelectionChange = { calls++ },
                    label = "库存状态",
                )
            }
        }
        rule.onAllNodes(radioMatcher)[0].performClick()
        rule.waitForIdle()
        assertEquals("点已选项不得重复回调", 0, calls)
    }

    @Test
    fun positionTextIsJoinedWithCallerSeparator() {
        rule.setContent {
            WDTheme {
                WDStatusSelector(
                    options = options(),
                    selection = "low",
                    onSelectionChange = {},
                    label = "库存状态",
                    positionText = { index, count -> "$index/$count" },
                    positionSeparator = " · ",
                )
            }
        }
        rule.onNodeWithText("少量 · 2/3").assertExists()
        rule.onNodeWithText("充足 · 1/3").assertExists()
    }
}