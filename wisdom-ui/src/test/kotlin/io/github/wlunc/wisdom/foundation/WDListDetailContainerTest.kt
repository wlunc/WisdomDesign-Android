package io.github.wlunc.wisdom.foundation

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import io.github.wlunc.wisdom.foundation.generated.WDContentMaxWidth
import io.github.wlunc.wisdom.foundation.generated.WDPaneListWidth
import io.github.wlunc.wisdom.foundation.generated.WDSize
import io.github.wlunc.wisdom.foundation.layout.LocalLayoutMetrics
import io.github.wlunc.wisdom.foundation.layout.WDListDetailContainer
import io.github.wlunc.wisdom.foundation.layout.WDListDetailVariant
import io.github.wlunc.wisdom.foundation.layout.WDLandscapeTokens
import io.github.wlunc.wisdom.foundation.layout.WDLayoutMetrics
import io.github.wlunc.wisdom.foundation.layout.WDNavigationTitleMode
import io.github.wlunc.wisdom.foundation.layout.WDOrientation
import io.github.wlunc.wisdom.foundation.layout.WDProvideLayoutMetrics
import io.github.wlunc.wisdom.foundation.layout.WDTabBarLayout
import io.github.wlunc.wisdom.foundation.layout.WDWidthClass
import kotlinx.coroutines.flow.emptyFlow
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * 分栏容器三档宽行为测试（openspec add-landscape-layout-support / tasks 2.6）：
 * 390 / 700 / 1024 三档宽 + 840 临界、受控选中回调、空详情插槽、显式 variant=single、
 * list pane 320–360、detail ≥ 480。
 *
 * 视觉截图边界（不得写成已验证）：仓库没有 screenshot 插件/任务与真机，Robolectric
 * captureToImage() 不可用 ⇒ 像素级截图标【未验证】；本测试以 Compose 语义树尺寸断言代替。
 */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w1200dp-h800dp")
class WDListDetailContainerTest {
    @get:Rule
    val rule = createComposeRule()

    @Composable
    private fun Harness(
        width: Dp,
        selection: String?,
        onSelectionChange: (String?) -> Unit,
        variant: WDListDetailVariant = WDListDetailVariant.ListDetail,
    ) {
        Box(Modifier.size(width, Dp(600f))) {
            WDProvideLayoutMetrics(windowLayoutInfo = emptyFlow()) {
                WDListDetailContainer(
                    selection = selection,
                    onSelectionChange = onSelectionChange,
                    list = { _, select ->
                        Box(Modifier.fillMaxSize().testTag("list")) {
                            BasicText("row-b", Modifier.testTag("row-b").clickable { select("b") })
                        }
                    },
                    detail = { id ->
                        Box(Modifier.fillMaxSize().testTag("detail")) {
                            BasicText(id)
                        }
                    },
                    emptyDetail = { Box(Modifier.fillMaxSize().testTag("empty")) },
                    variant = variant,
                )
            }
        }
    }

    private fun nodeWidthDp(tag: String): Dp {
        val node = rule.onNodeWithTag(tag).fetchSemanticsNode()
        return Dp(node.size.width / rule.density.density)
    }

    private fun paneWidthDp(): Dp = nodeWidthDp("list")

    @Test
    fun `compact 390 单列只显示列表`() {
        rule.setContent { Harness(Dp(390f), null, {}) }
        rule.waitForIdle()
        rule.onNodeWithTag("list").assertExists()
        rule.onNodeWithTag("detail").assertDoesNotExist()
        rule.onNodeWithTag("empty").assertDoesNotExist()
        assertEquals(390f, paneWidthDp().value, 1f)
    }

    @Test
    fun `regular 700 仍单列`() {
        rule.setContent { Harness(Dp(700f), null, {}) }
        rule.waitForIdle()
        rule.onNodeWithTag("list").assertExists()
        rule.onNodeWithTag("detail").assertDoesNotExist()
        rule.onNodeWithTag("empty").assertDoesNotExist()
        assertEquals(700f, paneWidthDp().value, 1f)
    }

    @Test
    fun `expanded 1024 两栏_list 320_detail 至少 480`() {
        rule.setContent { Harness(Dp(1024f), null, {}) }
        rule.waitForIdle()
        rule.onNodeWithTag("list").assertExists()
        rule.onNodeWithTag("empty").assertExists()
        assertEquals(WDPaneListWidth.defaultWidth.value, paneWidthDp().value, 1f)
        assertTrue(
            "detail pane 应 ≥ ${WDLandscapeTokens.DETAIL_PANE_MIN_WIDTH}dp，实际 ${nodeWidthDp("empty").value}",
            nodeWidthDp("empty").value >= WDLandscapeTokens.DETAIL_PANE_MIN_WIDTH,
        )
    }

    @Test
    fun `840 临界两栏且 detail 不小于 480`() {
        rule.setContent { Harness(WDLandscapeTokens.LIST_DETAIL_MIN_TOTAL_WIDTH.dp, null, {}) }
        rule.waitForIdle()
        rule.onNodeWithTag("empty").assertExists()
        assertEquals(WDPaneListWidth.defaultWidth.value, paneWidthDp().value, 1f)
        assertEquals(
            WDLandscapeTokens.DETAIL_PANE_MIN_WIDTH + 40f,
            nodeWidthDp("empty").value,
            1f,
        )
    }

    @Test
    fun `839 不触发两栏`() {
        rule.setContent { Harness(Dp(839f), null, {}) }
        rule.waitForIdle()
        rule.onNodeWithTag("list").assertExists()
        rule.onNodeWithTag("empty").assertDoesNotExist()
    }

    @Test
    fun `有选中时两栏显示详情而非空详情`() {
        rule.setContent { Harness(Dp(1024f), "a", {}) }
        rule.waitForIdle()
        rule.onNodeWithTag("detail").assertExists()
        rule.onNodeWithTag("empty").assertDoesNotExist()
        rule.onNodeWithText("a").assertExists()
    }

    @Test
    fun `variant single 宽容器仍单列`() {
        rule.setContent {
            Harness(Dp(1024f), "a", {}, variant = WDListDetailVariant.Single)
        }
        rule.waitForIdle()
        rule.onNodeWithTag("list").assertExists()
        rule.onNodeWithTag("detail").assertDoesNotExist()
        rule.onNodeWithTag("empty").assertDoesNotExist()
    }

    @Test
    fun `受控选中回调驱动宿主状态`() {
        val selection = mutableStateOf<String?>(null)
        rule.setContent {
            val current = selection.value
            Harness(Dp(1024f), current, { selection.value = it })
        }
        rule.waitForIdle()
        rule.onNodeWithTag("empty").assertExists()
        rule.onNodeWithTag("row-b").performClick()
        rule.waitForIdle()
        assertEquals("b", selection.value)
        rule.onNodeWithTag("detail").assertExists()
        rule.onNodeWithText("b").assertExists()
    }

    @Test
    fun `单列选中不隐式跳详情_导航归宿主`() {
        val selection = mutableStateOf<String?>(null)
        rule.setContent {
            val current = selection.value
            Harness(Dp(390f), current, { selection.value = it })
        }
        rule.waitForIdle()
        rule.onNodeWithTag("row-b").performClick()
        rule.waitForIdle()
        assertEquals("b", selection.value)
        rule.onNodeWithTag("list").assertExists()
        rule.onNodeWithTag("detail").assertDoesNotExist()
    }

    @Test
    fun `pane 宽夹在 320 到 360 且保住 detail 480`() {
        val preferred = mutableStateOf(Dp(360f))
        rule.setContent {
            val metrics = WDLayoutMetrics(
                widthClass = WDWidthClass.Expanded,
                orientation = WDOrientation.Landscape,
                containerWidth = WDLandscapeTokens.LIST_DETAIL_MIN_TOTAL_WIDTH.dp,
                contentMaxWidth = WDContentMaxWidth.expanded,
                paneWidth = preferred.value,
                navTitleMode = WDNavigationTitleMode.Inline,
                tabBarLayout = WDTabBarLayout.BottomEqualWidth,
                sheetMaxWidth = WDSize.sheetMaxWidth,
                alertMaxWidth = WDLandscapeTokens.ALERT_MAX_WIDTH.dp,
                safeAreaHorizontal = Dp(0f),
                safeAreaBottom = Dp(0f),
            )
            CompositionLocalProvider(LocalLayoutMetrics provides metrics) {
                Box(Modifier.size(WDLandscapeTokens.LIST_DETAIL_MIN_TOTAL_WIDTH.dp, Dp(600f))) {
                    WDListDetailContainer(
                        selection = null,
                        onSelectionChange = {},
                        list = { _, _ -> Box(Modifier.fillMaxSize().testTag("list")) },
                        detail = { Box(Modifier.fillMaxSize().testTag("detail")) },
                        emptyDetail = { Box(Modifier.fillMaxSize().testTag("empty")) },
                    )
                }
            }
        }
        rule.waitForIdle()
        assertEquals(WDPaneListWidth.max.value, paneWidthDp().value, 1f)
        assertTrue(nodeWidthDp("empty").value >= WDLandscapeTokens.DETAIL_PANE_MIN_WIDTH)

        preferred.value = Dp(500f)
        rule.waitForIdle()
        assertEquals(WDPaneListWidth.max.value, paneWidthDp().value, 1f)
        assertTrue(nodeWidthDp("empty").value >= WDLandscapeTokens.DETAIL_PANE_MIN_WIDTH)

        preferred.value = Dp(200f)
        rule.waitForIdle()
        assertEquals(WDPaneListWidth.min.value, paneWidthDp().value, 1f)
        assertTrue(nodeWidthDp("empty").value >= WDLandscapeTokens.DETAIL_PANE_MIN_WIDTH)
    }
}
