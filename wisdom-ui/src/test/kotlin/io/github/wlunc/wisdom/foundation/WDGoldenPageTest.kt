package io.github.wlunc.wisdom.foundation

import android.graphics.Bitmap
import android.graphics.Canvas
import androidx.activity.ComponentActivity
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import io.github.wlunc.wisdom.components.composites.WDTabBar.WDTabBar
import io.github.wlunc.wisdom.foundation.generated.WDContentMaxWidth
import io.github.wlunc.wisdom.foundation.generated.WDSize
import io.github.wlunc.wisdom.golden.WDLandscapePrimaryPage
import io.github.wlunc.wisdom.golden.WDSplitPage
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.io.File
import kotlin.math.roundToInt

/**
 * Android golden page（openspec 3.3 Android 半）：横屏一级页 + iPad 分栏。
 *
 * 证据：
 * - 截图 `golden-landscape-primary.png`（844x390）、`golden-split-empty.png` /
 *   `golden-split-selected.png`（1024x768），写到 `build/screenshots/landscape/`，
 *   由提交者拷入 `docs/evidence/landscape/`；
 * - UI 交互：未选中 = 空详情；点列表行 = 详情；点返回（宿主清空选中）= 回到空详情
 *   （容器不接管导航，返回清空由宿主负责，design D7）。
 *
 * 真机 / 深浅色 / RTL / AX 矩阵未执行，标【未验证】。
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w1200dp-h800dp")
class WDGoldenPageTest {
    @get:Rule
    val rule = createAndroidComposeRule<ComponentActivity>()

    private fun capture(name: String, width: Dp, height: Dp) {
        val density = rule.density.density
        val widthPx = (width.value * density).roundToInt()
        val heightPx = (height.value * density).roundToInt()
        val decor = rule.activity.window.decorView
        val frame = Bitmap.createBitmap(
            maxOf(decor.width, widthPx),
            maxOf(decor.height, heightPx),
            Bitmap.Config.ARGB_8888,
        )
        decor.draw(Canvas(frame))
        val shot = Bitmap.createBitmap(frame, 0, 0, widthPx, heightPx)
        val target = File("build/screenshots/landscape/$name.png")
        target.parentFile?.mkdirs()
        target.outputStream().use { shot.compress(Bitmap.CompressFormat.PNG, 100, it) }
        assertTrue("截图未写入：${target.absolutePath}", target.length() > 0L)
        println("[landscape-golden-shot] ${target.absolutePath} ${shot.width}x${shot.height}")
    }

    private fun heightDp(tag: String): Float =
        rule.onNodeWithTag(tag).fetchSemanticsNode().size.height / rule.density.density

    private fun widthDp(tag: String): Float =
        rule.onNodeWithTag(tag).fetchSemanticsNode().size.width / rule.density.density

    @Test
    fun `横屏一级页_单列_内联导航_底部等宽 Tab`() {
        rule.setContent {
            Box(Modifier.size(Dp(844f), Dp(390f))) { WDLandscapePrimaryPage() }
        }
        rule.waitForIdle()
        assertEquals(WDSize.navbarCompact.value, heightDp("golden-nav"), 0.5f)
        assertEquals(WDSize.tabbarHeight.value, heightDp("golden-tabbar"), 0.5f)
        // 手机横屏一级页用 Page Spec 的 maxContentWidth=640 居中，组件 metrics 限宽不越权。
        assertTrue(widthDp("golden-list") <= WDContentMaxWidth.compact.value + 1f)
        rule.onNodeWithContentDescription("任务").assertExists()
        capture("golden-landscape-primary", Dp(844f), Dp(390f))
    }

    @Test
    fun `iPad 分栏_空详情与选中详情截图`() {
        val selection = mutableStateOf<String?>(null)
        rule.setContent {
            Box(Modifier.size(Dp(1024f), Dp(768f))) {
                WDSplitPage(
                    selection = selection.value,
                    onSelectionChange = { selection.value = it },
                    onBack = { selection.value = null },
                )
            }
        }
        rule.waitForIdle()
        rule.onNodeWithTag("golden-empty").assertExists()
        rule.onNodeWithTag("golden-detail").assertDoesNotExist()
        rule.onNodeWithContentDescription("返回列表").assertDoesNotExist()
        capture("golden-split-empty", Dp(1024f), Dp(768f))

        selection.value = "task-2"
        rule.waitForIdle()
        rule.onNodeWithTag("golden-detail").assertExists()
        rule.onNodeWithTag("golden-empty").assertDoesNotExist()
        rule.onNodeWithText("详情：擦窗").assertExists()
        rule.onNodeWithContentDescription("返回列表").assertExists()
        capture("golden-split-selected", Dp(1024f), Dp(768f))
    }

    @Test
    fun `iPad 分栏_选中_返回清空选中回到空详情`() {
        val selection = mutableStateOf<String?>(null)
        rule.setContent {
            Box(Modifier.size(Dp(1024f), Dp(768f))) {
                WDSplitPage(
                    selection = selection.value,
                    onSelectionChange = { selection.value = it },
                    onBack = { selection.value = null },
                )
            }
        }
        rule.waitForIdle()
        rule.onNodeWithTag("golden-empty").assertExists()

        // 点列表行 = 选中（容器只回调，不自行 push）。
        rule.onNodeWithText("擦窗", useUnmergedTree = true).performClick()
        rule.waitForIdle()
        assertEquals("task-2", selection.value)
        rule.onNodeWithTag("golden-detail").assertExists()
        rule.onNodeWithText("详情：擦窗").assertExists()
        rule.onNodeWithTag("golden-empty").assertDoesNotExist()

        // 返回 = 宿主清空选中 → 容器回到空详情（design D7：容器不接管导航）。
        rule.onNodeWithContentDescription("返回列表").performClick()
        rule.waitForIdle()
        assertNull(selection.value)
        rule.onNodeWithTag("golden-empty").assertExists()
        rule.onNodeWithTag("golden-detail").assertDoesNotExist()
    }

    @Test
    fun `分栏页列表在 320 pane 内且详情占剩余`() {
        val selection = mutableStateOf<String?>("task-2")
        rule.setContent {
            Box(Modifier.size(Dp(1024f), Dp(768f))) {
                WDSplitPage(
                    selection = selection.value,
                    onSelectionChange = { selection.value = it },
                    onBack = { selection.value = null },
                )
            }
        }
        rule.waitForIdle()
        assertTrue(widthDp("golden-list") <= 320f + 1f)
        assertTrue(widthDp("golden-detail") >= 480f)
    }
}
