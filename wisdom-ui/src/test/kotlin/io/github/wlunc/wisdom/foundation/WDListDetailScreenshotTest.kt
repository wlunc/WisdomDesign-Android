package io.github.wlunc.wisdom.foundation

import android.graphics.Bitmap
import android.graphics.Canvas
import androidx.activity.ComponentActivity
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import io.github.wlunc.wisdom.foundation.generated.WDSize
import io.github.wlunc.wisdom.foundation.generated.WDSpacing
import io.github.wlunc.wisdom.foundation.generated.WDType
import io.github.wlunc.wisdom.foundation.layout.WDListDetailContainer
import io.github.wlunc.wisdom.foundation.layout.WDLandscapeTokens
import io.github.wlunc.wisdom.foundation.layout.WDProvideLayoutMetrics
import io.github.wlunc.wisdom.foundation.typography.toTextStyle
import io.github.wlunc.wisdom.foundation.theme.WDTheme
import kotlinx.coroutines.flow.emptyFlow
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.io.File

/**
 * 横版分栏容器 3 档宽截图证据（openspec add-landscape-layout-support / tasks 2.6）。
 *
 * 用 Robolectric NATIVE 图形把真实 Compose 渲染 draw 进 Bitmap（仓库没有 screenshot 插件/
 * 真机，captureToImage() 在 Robolectric 下不可用）：390 / 700 / 1024 三档宽 + 1024 空详情，
 * 产物写到 `build/screenshots/landscape/`，并断言两栏/单列的像素边界。
 *
 * 复现：`./gradlew :wisdom-ui:testDebugUnitTest --tests '*WDListDetailScreenshotTest*'`
 * 入库基线：`docs/evidence/landscape/` 下的 PNG（由本测试产物拷入；像素比对不做门禁，
 * 真机/多窗口/AX 矩阵仍标【未验证】）。
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w1200dp-h800dp")
class WDListDetailScreenshotTest {
    @get:Rule
    val rule = createAndroidComposeRule<ComponentActivity>()

    private val contentHeight: Dp = Dp(700f)
    private val width = mutableStateOf(Dp(390f))
    private val selection = mutableStateOf<String?>(null)

    @Test
    fun `三档宽截图并断言单列与两栏边界`() {
        rule.setContent {
            WDTheme {
                Box(Modifier.size(width.value, contentHeight)) {
                    WDProvideLayoutMetrics(windowLayoutInfo = emptyFlow()) {
                        WDListDetailContainer(
                            selection = selection.value,
                            onSelectionChange = { selection.value = it },
                            list = { _, _ -> ListPane() },
                            detail = { id -> DetailPane(id) },
                            emptyDetail = { EmptyDetailPane() },
                        )
                    }
                }
            }
        }
        rule.waitForIdle()

        capture("container-390-compact-single")
        assertSinglePane("390 应单列")

        width.value = Dp(700f)
        rule.waitForIdle()
        capture("container-700-regular-single")
        assertSinglePane("700 应单列（< 840）")

        width.value = Dp(1024f)
        selection.value = null
        rule.waitForIdle()
        capture("container-1024-expanded-split-empty")

        val density = rule.density.density
        val listPanePx = (WDLandscapeTokens.PANE_LIST_WIDTH_DEFAULT * density).toInt()
        val decor = rule.activity.window.decorView
        val frame = renderDecor(decor.width, decor.height)
        val listPixel = frame.getPixel(listPanePx / 2, frame.height / 2)
        val detailPixel = frame.getPixel(listPanePx + listPanePx / 2, frame.height / 2)
        assertNotEquals("两栏的 list/detail 背景应可区分", listPixel, detailPixel)

        selection.value = "notice-2"
        rule.waitForIdle()
        capture("container-1024-expanded-split-selected")

        assertTrue("没写出截图产物", File("build/screenshots/landscape/container-1024-expanded-split-selected.png").exists())
    }

    @Composable
    private fun ListPane() {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(WDTheme.colors.surfaceCard)
                .padding(WDSpacing.s5),
        ) {
            BasicText("通知", style = WDType.title3.toTextStyle())
            repeat(6) { index ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(WDSize.rowHeightCompact),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    BasicText("列表项 ${index + 1}", style = WDType.body.toTextStyle())
                }
            }
        }
    }

    @Composable
    private fun DetailPane(id: String) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(WDTheme.colors.bgCanvas)
                .padding(WDSpacing.s5),
        ) {
            BasicText("详情 $id", style = WDType.title2.toTextStyle())
            BasicText(
                "横版两栏的 detail pane 占剩余宽度且不小于 480dp。",
                style = WDType.body.toTextStyle(),
            )
        }
    }

    @Composable
    private fun EmptyDetailPane() {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(WDTheme.colors.bgCanvas),
            contentAlignment = Alignment.Center,
        ) {
            BasicText("未选择任何项目", style = WDType.body.toTextStyle())
        }
    }

    private fun renderDecor(widthPx: Int, heightPx: Int): Bitmap {
        val bitmap = Bitmap.createBitmap(widthPx, heightPx, Bitmap.Config.ARGB_8888)
        rule.activity.window.decorView.draw(Canvas(bitmap))
        return bitmap
    }

    private fun capture(name: String) {
        val density = rule.density.density
        val widthPx = (width.value.value * density).toInt()
        val heightPx = (contentHeight.value * density).toInt()
        val frame = renderDecor(
            rule.activity.window.decorView.width,
            rule.activity.window.decorView.height,
        )
        val shot = Bitmap.createBitmap(frame, 0, 0, widthPx, heightPx)
        val target = File("build/screenshots/landscape/$name.png")
        target.parentFile?.mkdirs()
        target.outputStream().use { shot.compress(Bitmap.CompressFormat.PNG, 100, it) }
        println("[landscape-screenshot] ${target.absolutePath} ${shot.width}x${shot.height}")
    }

    private fun assertSinglePane(message: String) {
        val density = rule.density.density
        val widthPx = (width.value.value * density).toInt()
        val frame = renderDecor(
            rule.activity.window.decorView.width,
            rule.activity.window.decorView.height,
        )
        val left = frame.getPixel(widthPx / 8, frame.height / 2)
        val right = frame.getPixel(widthPx - widthPx / 8, frame.height / 2)
        assertEquals(message, left, right)
    }
}
