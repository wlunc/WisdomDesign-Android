package io.github.wlunc.wisdom.foundation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import io.github.wlunc.wisdom.components.composites.WDFormRow.WDFormRow
import io.github.wlunc.wisdom.components.composites.WDNavigationBar.WDNavigationBar
import io.github.wlunc.wisdom.components.composites.WDNavigationBar.WDNavigationBarGeometry
import io.github.wlunc.wisdom.components.composites.WDNavigationBar.WDNavigationBarMode
import io.github.wlunc.wisdom.components.composites.WDTabBar.WDTabBar
import io.github.wlunc.wisdom.components.composites.WDTabBar.WDTabBarItem
import io.github.wlunc.wisdom.components.primitives.WDAlert.WDAlert
import io.github.wlunc.wisdom.components.primitives.WDBottomSheet.WDBottomSheet
import io.github.wlunc.wisdom.components.primitives.WDCard.WDCard
import io.github.wlunc.wisdom.components.primitives.WDCard.WDCardColumns
import io.github.wlunc.wisdom.components.primitives.WDEmptyState.WDEmptyState
import io.github.wlunc.wisdom.components.primitives.WDListRow.WDListRow
import io.github.wlunc.wisdom.components.primitives.WDListSection.WDListSection
import io.github.wlunc.wisdom.foundation.generated.WDBreakpoint
import io.github.wlunc.wisdom.foundation.generated.WDContentMaxWidth
import io.github.wlunc.wisdom.foundation.generated.WDIconName
import io.github.wlunc.wisdom.foundation.generated.WDPaneListWidth
import io.github.wlunc.wisdom.foundation.generated.WDSize
import io.github.wlunc.wisdom.foundation.generated.WDSpacing
import io.github.wlunc.wisdom.foundation.generated.WDType
import io.github.wlunc.wisdom.foundation.layout.LocalLayoutMetrics
import io.github.wlunc.wisdom.foundation.layout.WDLandscapeTokens
import io.github.wlunc.wisdom.foundation.layout.WDLayoutMetrics
import io.github.wlunc.wisdom.foundation.layout.WDNavigationTitleMode
import io.github.wlunc.wisdom.foundation.layout.WDOrientation
import io.github.wlunc.wisdom.foundation.layout.WDTabBarLayout
import io.github.wlunc.wisdom.foundation.layout.WDWidthClass
import io.github.wlunc.wisdom.foundation.theme.WDTheme
import io.github.wlunc.wisdom.foundation.typography.toTextStyle
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * P3 横版 8 组件 UI 断言（openspec add-landscape-layout-support / tasks 3.2 的 Android 半）。
 *
 * 每个组件至少一条与 metrics 相关的断言；全部只读 [LocalLayoutMetrics]（见
 * WDLandscapeComponentSourceTest 的源码扫描）。分栏 list pane 的几何由 t4 容器测试覆盖，
 * 这里补「限宽 640/720、内联 44、定宽 270、居中卡片 480、底部等宽、空状态不拉满」。
 */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w1200dp-h800dp")
class WDLandscapeComponentTest {
    @get:Rule
    val rule = createComposeRule()

    private fun metrics(
        width: Float,
        orientation: WDOrientation = WDOrientation.Portrait,
    ): WDLayoutMetrics {
        val widthClass = when {
            width < WDBreakpoint.regularMin.value -> WDWidthClass.Compact
            width < WDBreakpoint.expandedMin.value -> WDWidthClass.Regular
            else -> WDWidthClass.Expanded
        }
        return WDLayoutMetrics(
            widthClass = widthClass,
            orientation = orientation,
            containerWidth = Dp(width),
            contentMaxWidth = if (widthClass == WDWidthClass.Expanded) {
                WDContentMaxWidth.expanded
            } else {
                WDContentMaxWidth.compact
            },
            paneWidth = WDPaneListWidth.defaultWidth,
            navTitleMode = if (orientation == WDOrientation.Landscape || widthClass != WDWidthClass.Compact) {
                WDNavigationTitleMode.Inline
            } else {
                WDNavigationTitleMode.CallerDefault
            },
            tabBarLayout = WDTabBarLayout.BottomEqualWidth,
            sheetMaxWidth = WDSize.sheetMaxWidth,
            alertMaxWidth = WDLandscapeTokens.ALERT_MAX_WIDTH.dp,
            safeAreaHorizontal = Dp(0f),
            safeAreaBottom = Dp(0f),
        )
    }

    private fun setContent(
        width: Dp,
        height: Dp,
        metrics: WDLayoutMetrics? = null,
        content: @Composable () -> Unit,
    ) {
        rule.setContent {
            val themed = @Composable {
                WDTheme {
                    Box(modifier = Modifier.size(width, height)) { content() }
                }
            }
            if (metrics == null) themed() else {
                CompositionLocalProvider(LocalLayoutMetrics provides metrics) { themed() }
            }
        }
        rule.waitForIdle()
    }

    private fun sizeDp(tag: String, unmerged: Boolean = false): Dp {
        val node = rule.onNodeWithTag(tag, useUnmergedTree = unmerged).fetchSemanticsNode()
        return Dp(node.size.width / rule.density.density)
    }

    private fun leftDp(tag: String, unmerged: Boolean = false): Float =
        rule.onNodeWithTag(tag, useUnmergedTree = unmerged).fetchSemanticsNode().positionInRoot.x /
            rule.density.density

    private fun heightDp(tag: String, unmerged: Boolean = false): Dp {
        val node = rule.onNodeWithTag(tag, useUnmergedTree = unmerged).fetchSemanticsNode()
        return Dp(node.size.height / rule.density.density)
    }

    // ---------------------------------------------------------------- WDNavigationBar

    @Test
    fun `导航_横屏大标题降级内联 44`() {
        setContent(Dp(844f), Dp(120f), metrics(844f, WDOrientation.Landscape)) {
            WDNavigationBar(
                title = "今天",
                modifier = Modifier.testTag("nav"),
                mode = WDNavigationBarMode.LargeTitle,
            )
        }
        assertEquals(WDSize.navbarCompact.value, heightDp("nav").value, 0.5f)
    }

    @Test
    fun `导航_未注入保持大标题 112（旧版像素不变）`() {
        setContent(Dp(844f), Dp(160f), metrics = null) {
            WDNavigationBar(
                title = "今天",
                modifier = Modifier.testTag("nav"),
                mode = WDNavigationBarMode.LargeTitle,
            )
        }
        assertEquals(WDSize.navbarStandard.value * 2f, heightDp("nav").value, 0.5f)
    }

    @Test
    fun `导航_effectiveMode 纯函数`() {
        assertEquals(
            WDNavigationBarMode.Inline,
            WDNavigationBarGeometry.effectiveMode(
                WDNavigationBarMode.LargeTitle,
                WDNavigationTitleMode.Inline,
            ),
        )
        assertEquals(
            WDNavigationBarMode.LargeTitle,
            WDNavigationBarGeometry.effectiveMode(
                WDNavigationBarMode.LargeTitle,
                WDNavigationTitleMode.CallerDefault,
            ),
        )
    }

    // ---------------------------------------------------------------- WDTabBar

    @Test
    fun `Tab 栏_底部等宽且不高出栏高（不转侧轨）`() {
        val selection = mutableStateOf("today")
        setContent(Dp(844f), Dp(120f), metrics(844f, WDOrientation.Landscape)) {
            WDTabBar(
                items = tabItems,
                selection = selection.value,
                onSelectionChange = { selection.value = it },
                modifier = Modifier.testTag("tabbar"),
            )
        }
        assertEquals(WDSize.tabbarHeight.value, heightDp("tabbar").value, 0.5f)
        val widths = tabItems.map { item ->
            rule.onNodeWithContentDescription(item.label).fetchSemanticsNode().size.width
        }
        widths.forEach { assertEquals(widths.first(), it) }
    }

    @Test
    fun `Tab 栏_点击命中与选中态`() {
        val selection = mutableStateOf("today")
        setContent(Dp(844f), Dp(120f), metrics(844f, WDOrientation.Landscape)) {
            WDTabBar(
                items = tabItems,
                selection = selection.value,
                onSelectionChange = { selection.value = it },
            )
        }
        rule.onNodeWithContentDescription("任务").performClick()
        rule.waitForIdle()
        assertEquals("tasks", selection.value)
        rule.onNodeWithContentDescription("任务").assertIsSelected()
    }

    // ---------------------------------------------------------------- WDBottomSheet

    @Test
    fun `Sheet_Expanded 居中卡片上限 480`() {
        setContent(Dp(1024f), Dp(700f), metrics(1024f, WDOrientation.Landscape)) {
            WDBottomSheet(
                presented = true,
                onDismissRequest = {},
                closeButtonAccessibilityLabel = "关闭",
                title = "筛选任务",
                content = { Box(Modifier.fillMaxWidth().testTag("sheet-content")) },
            )
        }
        val expected = WDSize.sheetMaxWidth.value - WDSpacing.s5.value * 2f
        assertEquals(expected, sizeDp("sheet-content", unmerged = true).value, 1f)
    }

    @Test
    fun `Sheet_Compact 贴底全宽`() {
        setContent(Dp(390f), Dp(700f), metrics(390f)) {
            WDBottomSheet(
                presented = true,
                onDismissRequest = {},
                closeButtonAccessibilityLabel = "关闭",
                content = { Box(Modifier.fillMaxWidth().testTag("sheet-content")) },
            )
        }
        assertEquals(390f - WDSpacing.s5.value * 2f, sizeDp("sheet-content", unmerged = true).value, 1f)
    }

    // ---------------------------------------------------------------- WDAlert

    @Test
    fun `Alert_两档宽均定宽 270`() {
        val width = mutableStateOf(Dp(390f))
        val measured = mutableStateOf(metrics(390f))
        rule.setContent {
            CompositionLocalProvider(LocalLayoutMetrics provides measured.value) {
                WDTheme {
                    Box(Modifier.size(width.value, Dp(520f))) {
                        WDAlert(
                            presented = true,
                            onDismissRequest = {},
                            title = "删除这条任务？",
                            content = { Box(Modifier.fillMaxWidth().testTag("alert-content")) },
                        )
                    }
                }
            }
        }
        rule.waitForIdle()
        val expected = WDLandscapeTokens.ALERT_MAX_WIDTH - WDSpacing.s6.value * 2f
        assertEquals(expected, sizeDp("alert-content", unmerged = true).value, 1f)
        width.value = Dp(1024f)
        measured.value = metrics(1024f, WDOrientation.Landscape)
        rule.waitForIdle()
        assertEquals(expected, sizeDp("alert-content", unmerged = true).value, 1f)
    }

    // ---------------------------------------------------------------- WDListSection / WDListRow

    @Test
    fun `列表_分栏 pane 320 时几何不变`() {
        setContent(Dp(320f), Dp(420f), metrics(320f)) {
            listSection()
        }
        assertEquals(320f, sizeDp("section").value, 1f)
        val rowLabel = rule.onNodeWithText("行 0", useUnmergedTree = true).fetchSemanticsNode()
        assertEquals(WDSize.cardPaddingComfortable.value, rowLabel.positionInRoot.x / rule.density.density, 1f)
    }

    @Test
    fun `列表_单列 1024 限宽 720 居中`() {
        setContent(Dp(1024f), Dp(420f), metrics(1024f, WDOrientation.Landscape)) {
            listSection()
        }
        val expectedLeft = (1024f - WDContentMaxWidth.expanded.value) / 2f +
            WDSize.cardPaddingComfortable.value
        val rowLabel = rule.onNodeWithText("行 0", useUnmergedTree = true).fetchSemanticsNode()
        assertEquals(expectedLeft, rowLabel.positionInRoot.x / rule.density.density, 1f)
    }

    @Test
    fun `列表_选中与未选中同宽`() {
        setContent(Dp(700f), Dp(420f), metrics(700f)) {
            Column(Modifier.fillMaxWidth()) {
                WDListRow(title = "未选中", modifier = Modifier.testTag("row-a"))
                WDListRow(
                    title = "已选中",
                    selected = true,
                    modifier = Modifier.testTag("row-b"),
                )
            }
        }
        assertEquals(sizeDp("row-a").value, sizeDp("row-b").value, 0.5f)
    }

    // ---------------------------------------------------------------- WDFormRow

    @Test
    fun `表单_1024 限宽 720 居中且标签控件同行`() {
        setContent(Dp(1024f), Dp(400f), metrics(1024f, WDOrientation.Landscape)) {
            Column(Modifier.fillMaxWidth()) {
                WDFormRow(
                    label = "任务名称",
                    modifier = Modifier.testTag("form"),
                ) {
                    BasicText("整理储物间", Modifier.testTag("form-control"))
                }
            }
        }
        val label = rule.onNodeWithText("任务名称", useUnmergedTree = true).fetchSemanticsNode()
        assertEquals(
            (1024f - WDContentMaxWidth.expanded.value) / 2f,
            label.positionInRoot.x / rule.density.density,
            1f,
        )
        val control = rule.onNodeWithTag("form-control", useUnmergedTree = true).fetchSemanticsNode()
        val labelRight = label.positionInRoot.x + label.size.width
        assertTrue("控件应在标签右侧同一行", control.positionInRoot.x >= labelRight)
        val labelCenterY = label.positionInRoot.y + label.size.height / 2f
        val controlCenterY = control.positionInRoot.y + control.size.height / 2f
        assertTrue(
            "标签与控件垂直中心应基本对齐",
            kotlin.math.abs(labelCenterY - controlCenterY) <= rule.density.density * 2f,
        )
    }

    @Test
    fun `表单_字号 200pct 仍限宽不裁剪`() {
        rule.setContent {
            CompositionLocalProvider(
                LocalLayoutMetrics provides metrics(1024f, WDOrientation.Landscape),
                LocalDensity provides Density(density = rule.density.density, fontScale = 2f),
            ) {
                WDTheme {
                    Box(Modifier.size(Dp(1024f), Dp(500f))) {
                        WDFormRow(
                            label = "任务名称",
                            helper = "给任务起一个名字",
                            modifier = Modifier.testTag("form"),
                        ) {
                            BasicText("整理储物间")
                        }
                    }
                }
            }
        }
        rule.waitForIdle()
        val label = rule.onNodeWithText("任务名称", useUnmergedTree = true).fetchSemanticsNode()
        assertEquals(
            (1024f - WDContentMaxWidth.expanded.value) / 2f,
            label.positionInRoot.x / rule.density.density,
            1f,
        )
        assertTrue(heightDp("form").value > 0f)
    }

    // ---------------------------------------------------------------- WDCard

    @Test
    fun `卡片_三档宽限宽 390_640_720`() {
        val width = mutableStateOf(Dp(390f))
        val measured = mutableStateOf(metrics(390f))
        rule.setContent {
            CompositionLocalProvider(LocalLayoutMetrics provides measured.value) {
                WDTheme {
                    Box(Modifier.size(width.value, Dp(300f))) {
                        WDCard(modifier = Modifier.testTag("card")) {
                            Box(Modifier.fillMaxWidth().testTag("card-content"))
                        }
                    }
                }
            }
        }
        val padding = WDSize.cardPaddingComfortable.value * 2f
        rule.waitForIdle()
        assertEquals(390f - padding, sizeDp("card-content", unmerged = true).value, 1f)
        width.value = Dp(700f)
        measured.value = metrics(700f)
        rule.waitForIdle()
        assertEquals(WDContentMaxWidth.compact.value - padding, sizeDp("card-content", unmerged = true).value, 1f)
        width.value = Dp(1024f)
        measured.value = metrics(1024f, WDOrientation.Landscape)
        rule.waitForIdle()
        assertEquals(WDContentMaxWidth.expanded.value - padding, sizeDp("card-content", unmerged = true).value, 1f)
    }

    @Test
    fun `卡片_列数按容器宽计算`() {
        assertEquals(1, WDCardColumns.count(metrics(320f)))
        assertEquals(1, WDCardColumns.count(metrics(390f)))
        assertEquals(2, WDCardColumns.count(metrics(700f)))
        assertEquals(2, WDCardColumns.count(metrics(1024f, WDOrientation.Landscape)))
    }

    // ---------------------------------------------------------------- WDEmptyState

    @Test
    fun `空状态_1024 限宽 720 且文本不超 240`() {
        setContent(Dp(1024f), Dp(320f), metrics(1024f, WDOrientation.Landscape)) {
            WDEmptyState(
                title = longTitle,
                message = "新建第一个任务，把要做的事记下来。",
                modifier = Modifier.testTag("empty"),
            )
        }
        val title = rule.onNodeWithText(longTitle, useUnmergedTree = true).fetchSemanticsNode()
        assertTrue(title.size.width / rule.density.density <= 240f)
        assertTrue(
            "空状态应居中限宽",
            kotlin.math.abs(title.boundsInRoot.center.x / rule.density.density - 512f) <= 1f,
        )
    }

    @Test
    fun `空状态_390 不拉伸`() {
        setContent(Dp(390f), Dp(320f), metrics(390f)) {
            WDEmptyState(title = "还没有任务", modifier = Modifier.testTag("empty"))
        }
        val title = rule.onNodeWithText("还没有任务", useUnmergedTree = true).fetchSemanticsNode()
        assertTrue(
            kotlin.math.abs(title.boundsInRoot.center.x / rule.density.density - 195f) <= 1f,
        )
    }

    private val tabItems: List<WDTabBarItem> = listOf(
        WDTabBarItem("today", WDIconName.Home, "今天"),
        WDTabBarItem("tasks", WDIconName.Todo, "任务"),
        WDTabBarItem("family", WDIconName.Members, "家庭"),
        WDTabBarItem("me", WDIconName.Profile, "我的"),
    )

    private val longTitle: String = "还没有任务，先新建第一个任务把要做的事记下来"

    @Composable
    private fun listSection() {
        WDListSection(
            items = listOf("0", "1", "2"),
            selection = emptySet(),
            onSelectionChange = {},
            header = "今天",
            modifier = Modifier.testTag("section"),
            row = { item, _ ->
                WDListRow(title = "行 $item", modifier = Modifier.testTag("row-$item"))
            },
        )
    }
}
