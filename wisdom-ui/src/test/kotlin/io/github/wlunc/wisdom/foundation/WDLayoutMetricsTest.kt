package io.github.wlunc.wisdom.foundation

import android.content.res.Configuration
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import io.github.wlunc.wisdom.foundation.generated.WDSize
import io.github.wlunc.wisdom.foundation.layout.WDLandscapeTokens
import io.github.wlunc.wisdom.foundation.layout.WDLayoutMetrics
import io.github.wlunc.wisdom.foundation.layout.WDNavigationTitleMode
import io.github.wlunc.wisdom.foundation.layout.WDOrientation
import io.github.wlunc.wisdom.foundation.layout.WDTabBarLayout
import io.github.wlunc.wisdom.foundation.layout.WDWidthClass
import io.github.wlunc.wisdom.foundation.layout.wdComputeLayoutMetrics
import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Assume.assumeTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import java.io.File

/**
 * 横版 metrics 契约单测（openspec add-landscape-layout-support / tasks 2.4）。
 *
 * 覆盖：三档容器宽断点、内容最大宽、pane 宽、方向、导航标题形态、默认值、
 * 无界容器宽降级、以及「U 令牌镜像常量 ↔ 设计仓令牌源」漂移断言（TODO(t8) 后切回生成物）。
 */
@RunWith(RobolectricTestRunner::class)
class WDLayoutMetricsTest {
    private fun configuration(orientation: Int): Configuration =
        Configuration().apply { this.orientation = orientation }

    private fun metrics(
        width: Float,
        height: Float = 800f,
        orientation: Int = Configuration.ORIENTATION_PORTRAIT,
    ): WDLayoutMetrics = wdComputeLayoutMetrics(configuration(orientation), width.dp, height.dp)

    @Test
    fun `宽度档位按容器实测宽计算`() {
        assertEquals(WDWidthClass.Compact, metrics(0f).widthClass)
        assertEquals(WDWidthClass.Compact, metrics(427f).widthClass)
        assertEquals(WDWidthClass.Regular, metrics(428f).widthClass)
        assertEquals(WDWidthClass.Regular, metrics(743f).widthClass)
        assertEquals(WDWidthClass.Expanded, metrics(744f).widthClass)
        assertEquals(WDWidthClass.Expanded, metrics(1024f).widthClass)
    }

    @Test
    fun `内容最大宽按档位取 U 令牌`() {
        assertEquals(WDLandscapeTokens.CONTENT_MAX_WIDTH_COMPACT.dp, metrics(390f).contentMaxWidth)
        assertEquals(WDLandscapeTokens.CONTENT_MAX_WIDTH_COMPACT.dp, metrics(600f).contentMaxWidth)
        assertEquals(WDLandscapeTokens.CONTENT_MAX_WIDTH_EXPANDED.dp, metrics(900f).contentMaxWidth)
    }

    @Test
    fun `list pane 宽取 default 且夹在 320 到 360`() {
        assertEquals(WDLandscapeTokens.PANE_LIST_WIDTH_DEFAULT.dp, metrics(390f).paneWidth)
        assertEquals(WDLandscapeTokens.PANE_LIST_WIDTH_DEFAULT.dp, metrics(1024f).paneWidth)
        assertTrue(metrics(390f).paneWidth.value in 320f..360f)
    }

    @Test
    fun `方向跟随窗口配置_未定义时退回容器宽高比`() {
        assertEquals(
            WDOrientation.Portrait,
            metrics(390f, orientation = Configuration.ORIENTATION_PORTRAIT).orientation,
        )
        assertEquals(
            WDOrientation.Landscape,
            metrics(390f, orientation = Configuration.ORIENTATION_LANDSCAPE).orientation,
        )
        val undefined = Configuration.ORIENTATION_UNDEFINED
        assertEquals(WDOrientation.Landscape, metrics(900f, 400f, undefined).orientation)
        assertEquals(WDOrientation.Portrait, metrics(400f, 900f, undefined).orientation)
    }

    @Test
    fun `导航标题形态_横屏或 regular 以上强制 inline`() {
        assertEquals(
            WDNavigationTitleMode.CallerDefault,
            metrics(390f, orientation = Configuration.ORIENTATION_PORTRAIT).navTitleMode,
        )
        assertEquals(
            WDNavigationTitleMode.Inline,
            metrics(390f, orientation = Configuration.ORIENTATION_LANDSCAPE).navTitleMode,
        )
        assertEquals(
            WDNavigationTitleMode.Inline,
            metrics(600f, orientation = Configuration.ORIENTATION_PORTRAIT).navTitleMode,
        )
        assertEquals(
            WDNavigationTitleMode.Inline,
            metrics(900f, orientation = Configuration.ORIENTATION_PORTRAIT).navTitleMode,
        )
    }

    @Test
    fun `弹层与栏形态取令牌与 F 键`() {
        val metrics = metrics(390f)
        assertEquals(WDSize.sheetMaxWidth, metrics.sheetMaxWidth)
        assertEquals(WDLandscapeTokens.ALERT_MAX_WIDTH.dp, metrics.alertMaxWidth)
        assertEquals(WDTabBarLayout.BottomEqualWidth, metrics.tabBarLayout)
    }

    @Test
    fun `未注入适配层默认值等于竖屏 Compact`() {
        val default = WDLayoutMetrics.Default
        assertEquals(WDWidthClass.Compact, default.widthClass)
        assertEquals(WDOrientation.Portrait, default.orientation)
        assertEquals(Dp.Unspecified, default.containerWidth)
        assertEquals(WDLandscapeTokens.CONTENT_MAX_WIDTH_COMPACT.dp, default.contentMaxWidth)
        assertEquals(WDLandscapeTokens.PANE_LIST_WIDTH_DEFAULT.dp, default.paneWidth)
        assertEquals(WDNavigationTitleMode.CallerDefault, default.navTitleMode)
        assertEquals(WDTabBarLayout.BottomEqualWidth, default.tabBarLayout)
        assertEquals(WDSize.sheetMaxWidth, default.sheetMaxWidth)
        assertEquals(WDLandscapeTokens.ALERT_MAX_WIDTH.dp, default.alertMaxWidth)
    }

    @Test
    fun `无界容器宽按 Compact 处理_不误触两栏`() {
        listOf(Dp.Unspecified, Dp.Infinity).forEach { width ->
            val metrics = wdComputeLayoutMetrics(
                configuration(Configuration.ORIENTATION_PORTRAIT),
                width,
                Dp.Infinity,
            )
            assertEquals(WDWidthClass.Compact, metrics.widthClass)
            assertEquals(Dp.Unspecified, metrics.containerWidth)
        }
    }

    @Test
    fun `安全区在 P2 恒为零并标未验证`() {
        // WindowInsets 订阅受 G10（只有 6 个栏/弹层组件可碰 WindowInsets）约束；
        // 安全区登记在 OpenSpec 2.7/3.2，当前不算已验证。
        val metrics = metrics(1024f)
        assertEquals(0f, metrics.safeAreaHorizontal.value)
        assertEquals(0f, metrics.safeAreaBottom.value)
    }

    @Test
    fun `U 令牌镜像常量与设计仓令牌源一致`() {
        val tokenFile = File("../../wisdomdesign/tokens/wisdom.tokens.json")
        assumeTrue("设计仓不在同一工作区，跳过跨仓令牌源断言：${tokenFile.absolutePath}", tokenFile.exists())
        val root = JSONObject(tokenFile.readText())
        fun value(vararg path: String): Float {
            var node = root
            path.dropLast(1).forEach { node = node.getJSONObject(it) }
            return node.getJSONObject(path.last()).getString("\$value").toFloat()
        }
        assertEquals(WDLandscapeTokens.BREAKPOINT_COMPACT_MAX, value("breakpoint", "compact", "max"))
        assertEquals(WDLandscapeTokens.BREAKPOINT_REGULAR_MIN, value("breakpoint", "regular", "min"))
        assertEquals(WDLandscapeTokens.BREAKPOINT_EXPANDED_MIN, value("breakpoint", "expanded", "min"))
        assertEquals(WDLandscapeTokens.CONTENT_MAX_WIDTH_COMPACT, value("content", "maxWidth", "compact"))
        assertEquals(WDLandscapeTokens.CONTENT_MAX_WIDTH_EXPANDED, value("content", "maxWidth", "expanded"))
        assertEquals(WDLandscapeTokens.PANE_LIST_WIDTH_MIN, value("pane", "listWidth", "min"))
        assertEquals(WDLandscapeTokens.PANE_LIST_WIDTH_DEFAULT, value("pane", "listWidth", "default"))
        assertEquals(WDLandscapeTokens.PANE_LIST_WIDTH_MAX, value("pane", "listWidth", "max"))
    }
}
