package io.github.wlunc.wisdom.foundation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import io.github.wlunc.wisdom.foundation.generated.WDBreakpoint
import io.github.wlunc.wisdom.foundation.generated.WDContentMaxWidth
import io.github.wlunc.wisdom.foundation.generated.WDSize
import io.github.wlunc.wisdom.foundation.generated.WDPaneListWidth
import io.github.wlunc.wisdom.foundation.layout.LocalLayoutMetrics
import io.github.wlunc.wisdom.foundation.layout.WDContentMaxWidth as WDContentMaxWidthBox
import io.github.wlunc.wisdom.foundation.layout.WDLandscapeTokens
import io.github.wlunc.wisdom.foundation.layout.WDLayoutMetrics
import io.github.wlunc.wisdom.foundation.layout.WDNavigationTitleMode
import io.github.wlunc.wisdom.foundation.layout.WDOrientation
import io.github.wlunc.wisdom.foundation.layout.WDTabBarLayout
import io.github.wlunc.wisdom.foundation.layout.WDWidthClass
import io.github.wlunc.wisdom.foundation.theme.WDTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * [WDContentMaxWidthBox]（P3 组件共用的内容限宽包装）单测：
 * 实测注入时限宽并居中、未注入保持全宽、窄容器不收缩、Row 权重列宽不被破坏。
 */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w1200dp-h800dp")
class WDContentMaxWidthTest {
    @get:Rule
    val rule = createComposeRule()

    private fun measured(width: Float): WDLayoutMetrics {
        val widthClass = when {
            width < WDBreakpoint.regularMin.value -> WDWidthClass.Compact
            width < WDBreakpoint.expandedMin.value -> WDWidthClass.Regular
            else -> WDWidthClass.Expanded
        }
        return WDLayoutMetrics(
            widthClass = widthClass,
            orientation = WDOrientation.Landscape,
            containerWidth = Dp(width),
            contentMaxWidth = if (widthClass == WDWidthClass.Expanded) {
                WDContentMaxWidth.expanded
            } else {
                WDContentMaxWidth.compact
            },
            paneWidth = WDPaneListWidth.defaultWidth,
            navTitleMode = WDNavigationTitleMode.Inline,
            tabBarLayout = WDTabBarLayout.BottomEqualWidth,
            sheetMaxWidth = WDSize.sheetMaxWidth,
            alertMaxWidth = WDLandscapeTokens.ALERT_MAX_WIDTH.dp,
            safeAreaHorizontal = Dp(0f),
            safeAreaBottom = Dp(0f),
        )
    }

    private fun widthDp(tag: String): Float =
        rule.onNodeWithTag(tag).fetchSemanticsNode().size.width / rule.density.density

    private fun leftDp(tag: String): Float =
        rule.onNodeWithTag(tag).fetchSemanticsNode().positionInRoot.x / rule.density.density

    @Test
    fun `实测注入_限宽 720 并居中`() {
        val metrics = measured(1024f)
        rule.setContent {
            WDTheme {
                CompositionLocalProvider(LocalLayoutMetrics provides metrics) {
                    Box(Modifier.size(Dp(1024f), Dp(200f))) {
                        WDContentMaxWidthBox(metrics = metrics) {
                            Box(Modifier.fillMaxWidth().testTag("inner"))
                        }
                    }
                }
            }
        }
        rule.waitForIdle()
        assertEquals(WDContentMaxWidth.expanded.value, widthDp("inner"), 1f)
        assertEquals((1024f - WDContentMaxWidth.expanded.value) / 2f, leftDp("inner"), 1f)
    }

    @Test
    fun `未注入_保持全宽旧路径`() {
        rule.setContent {
            WDTheme {
                Box(Modifier.size(Dp(1024f), Dp(200f))) {
                    WDContentMaxWidthBox(metrics = WDLayoutMetrics.Default) {
                        Box(Modifier.fillMaxWidth().testTag("inner"))
                    }
                }
            }
        }
        rule.waitForIdle()
        assertEquals(1024f, widthDp("inner"), 1f)
        assertEquals(0f, leftDp("inner"), 1f)
    }

    @Test
    fun `窄容器_不收缩`() {
        val metrics = measured(390f)
        rule.setContent {
            WDTheme {
                CompositionLocalProvider(LocalLayoutMetrics provides metrics) {
                    Box(Modifier.size(Dp(390f), Dp(200f))) {
                        WDContentMaxWidthBox(metrics = metrics) {
                            Box(Modifier.fillMaxWidth().testTag("inner"))
                        }
                    }
                }
            }
        }
        rule.waitForIdle()
        assertEquals(390f, widthDp("inner"), 1f)
        assertEquals(0f, leftDp("inner"), 1f)
    }

    @Test
    fun `Row 权重_列宽不被限宽包装破坏`() {
        val metrics = measured(1024f)
        rule.setContent {
            WDTheme {
                CompositionLocalProvider(LocalLayoutMetrics provides metrics) {
                    Box(Modifier.size(Dp(1024f), Dp(200f))) {
                        Row(Modifier.fillMaxWidth()) {
                            repeat(2) { index ->
                                WDContentMaxWidthBox(
                                    metrics = metrics,
                                    modifier = Modifier.weight(1f),
                                ) {
                                    Box(Modifier.fillMaxWidth().testTag("col-$index"))
                                }
                            }
                        }
                    }
                }
            }
        }
        rule.waitForIdle()
        assertEquals(512f, widthDp("col-0"), 1f)
        assertEquals(512f, widthDp("col-1"), 1f)
        assertEquals(512f, leftDp("col-1"), 1f)
    }
}
