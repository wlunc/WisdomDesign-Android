package io.github.wlunc.wisdom.foundation

import android.content.res.Configuration
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.window.layout.WindowLayoutInfo
import io.github.wlunc.wisdom.foundation.layout.LocalLayoutMetrics
import io.github.wlunc.wisdom.foundation.layout.WDLandscapeTokens
import io.github.wlunc.wisdom.foundation.layout.WDLayoutMetrics
import io.github.wlunc.wisdom.foundation.layout.WDOrientation
import io.github.wlunc.wisdom.foundation.layout.WDProvideLayoutMetrics
import io.github.wlunc.wisdom.foundation.layout.WDWidthClass
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.emptyFlow
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * 「metrics 不陈旧」三类配置变更测试（openspec add-landscape-layout-support / tasks 2.4）：
 * 旋转（LocalConfiguration 方向）、分屏（容器宽变化）、折叠/展开（宽度跨档），
 * 外加 WindowInfoTracker 订阅驱动刷新、未注入默认值、公开适配层可渲染。
 *
 * JVM + Robolectric；不宣称真机折叠铰链 / 多窗口矩阵已验证（【未验证】）。
 */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w1200dp-h800dp")
class WDLayoutMetricsProviderTest {
    @get:Rule
    val rule = createComposeRule()

    private class Probe {
        var metrics: WDLayoutMetrics? = null
        var recompositions: Int = 0
    }

    private fun mutableConfiguration(orientation: Int): Configuration =
        Configuration().apply { this.orientation = orientation }

    @Test
    fun `旋转_配置方向变化后 metrics 不陈旧`() {
        val config = mutableStateOf(mutableConfiguration(Configuration.ORIENTATION_PORTRAIT))
        val probe = Probe()
        rule.setContent {
            CompositionLocalProvider(LocalConfiguration provides config.value) {
                WDProvideLayoutMetrics(windowLayoutInfo = emptyFlow()) {
                    val metrics = LocalLayoutMetrics.current
                    SideEffect {
                        probe.metrics = metrics
                        probe.recompositions += 1
                    }
                }
            }
        }
        rule.waitForIdle()
        assertEquals(WDOrientation.Portrait, probe.metrics?.orientation)
        config.value = mutableConfiguration(Configuration.ORIENTATION_LANDSCAPE)
        rule.waitForIdle()
        assertEquals(WDOrientation.Landscape, probe.metrics?.orientation)
        assertTrue(probe.recompositions >= 2)
    }

    @Test
    fun `分屏_容器宽变化后 metrics 不陈旧`() {
        val width = mutableStateOf(Dp(900f))
        val probe = Probe()
        rule.setContent {
            Box(Modifier.size(width.value, Dp(600f))) {
                WDProvideLayoutMetrics(windowLayoutInfo = emptyFlow()) {
                    val metrics = LocalLayoutMetrics.current
                    SideEffect { probe.metrics = metrics }
                }
            }
        }
        rule.waitForIdle()
        assertEquals(WDWidthClass.Expanded, probe.metrics?.widthClass)
        assertEquals(900f, probe.metrics?.containerWidth?.value)
        assertEquals(WDLandscapeTokens.CONTENT_MAX_WIDTH_EXPANDED.dp, probe.metrics?.contentMaxWidth)

        width.value = Dp(600f)
        rule.waitForIdle()
        assertEquals(WDWidthClass.Regular, probe.metrics?.widthClass)
        assertEquals(600f, probe.metrics?.containerWidth?.value)
        assertEquals(WDLandscapeTokens.CONTENT_MAX_WIDTH_COMPACT.dp, probe.metrics?.contentMaxWidth)

        width.value = Dp(390f)
        rule.waitForIdle()
        assertEquals(WDWidthClass.Compact, probe.metrics?.widthClass)
        assertEquals(390f, probe.metrics?.containerWidth?.value)
    }

    @Test
    fun `折叠展开_宽度跨档后 metrics 不陈旧`() {
        val width = mutableStateOf(Dp(380f))
        val probe = Probe()
        rule.setContent {
            Box(Modifier.size(width.value, Dp(720f))) {
                WDProvideLayoutMetrics(windowLayoutInfo = emptyFlow()) {
                    val metrics = LocalLayoutMetrics.current
                    SideEffect { probe.metrics = metrics }
                }
            }
        }
        rule.waitForIdle()
        assertEquals(WDWidthClass.Compact, probe.metrics?.widthClass)

        width.value = Dp(760f)
        rule.waitForIdle()
        assertEquals(WDWidthClass.Expanded, probe.metrics?.widthClass)

        width.value = Dp(380f)
        rule.waitForIdle()
        assertEquals(WDWidthClass.Compact, probe.metrics?.widthClass)
    }

    @Test
    fun `窗口布局订阅驱动 metrics 刷新`() {
        // replay = 1：即使收集协程尚未启动，首次发射也会在订阅时补发，避免测试竞态。
        val windowLayoutInfo = MutableSharedFlow<WindowLayoutInfo>(replay = 1)
        var observed = 0
        var metrics: WDLayoutMetrics? = null
        rule.setContent {
            WDProvideLayoutMetrics(
                windowLayoutInfo = windowLayoutInfo,
                onWindowLayoutInfo = { observed += 1 },
            ) {
                val current = LocalLayoutMetrics.current
                SideEffect { metrics = current }
            }
        }
        rule.waitForIdle()
        assertEquals(0, observed)
        assertTrue(windowLayoutInfo.tryEmit(WindowLayoutInfo(emptyList())))
        rule.waitForIdle()
        assertEquals("窗口布局订阅应收发 WindowLayoutInfo", 1, observed)
        assertNotNull(metrics)
    }

    @Test
    fun `未注入适配层时默认竖屏 Compact`() {
        var metrics: WDLayoutMetrics? = null
        rule.setContent {
            val current = LocalLayoutMetrics.current
            SideEffect { metrics = current }
        }
        rule.waitForIdle()
        assertEquals(WDLayoutMetrics.Default, metrics)
        assertEquals(WDWidthClass.Compact, metrics?.widthClass)
        assertEquals(WDOrientation.Portrait, metrics?.orientation)
    }

    @Test
    fun `公开适配层在测试宿主可渲染不崩溃`() {
        var metrics: WDLayoutMetrics? = null
        rule.setContent {
            WDProvideLayoutMetrics {
                val current = LocalLayoutMetrics.current
                SideEffect { metrics = current }
            }
        }
        rule.waitForIdle()
        assertNotNull(metrics)
        assertEquals(WDWidthClass.Expanded, metrics?.widthClass)
    }
}
