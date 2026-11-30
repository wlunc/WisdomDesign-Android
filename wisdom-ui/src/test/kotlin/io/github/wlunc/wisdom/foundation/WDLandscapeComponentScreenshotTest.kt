package io.github.wlunc.wisdom.foundation

import android.graphics.Bitmap
import android.graphics.Canvas
import androidx.activity.ComponentActivity
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import io.github.wlunc.wisdom.components.composites.WDFormRow.WDFormRow
import io.github.wlunc.wisdom.components.composites.WDNavigationBar.WDNavigationBar
import io.github.wlunc.wisdom.components.composites.WDNavigationBar.WDNavigationBarAction
import io.github.wlunc.wisdom.components.composites.WDNavigationBar.WDNavigationBarMode
import io.github.wlunc.wisdom.components.composites.WDNavigationBar.WDNavigationBarStyle
import io.github.wlunc.wisdom.components.composites.WDTabBar.WDTabBar
import io.github.wlunc.wisdom.components.primitives.WDAlert.WDAlert
import io.github.wlunc.wisdom.components.primitives.WDAlert.WDAlertAction
import io.github.wlunc.wisdom.components.primitives.WDAlert.WDAlertActionRole
import io.github.wlunc.wisdom.components.primitives.WDBottomSheet.WDBottomSheet
import io.github.wlunc.wisdom.components.primitives.WDCard.WDCard
import io.github.wlunc.wisdom.components.primitives.WDCard.WDCardColumns
import io.github.wlunc.wisdom.components.primitives.WDEmptyState.WDEmptyState
import io.github.wlunc.wisdom.components.primitives.WDIcon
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
import io.github.wlunc.wisdom.golden.WDGoldenContent
import io.github.wlunc.wisdom.golden.WDGoldenIcons
import io.github.wlunc.wisdom.golden.WDTaskItem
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
 * P3 横版 8 组件截图（openspec add-landscape-layout-support / tasks 3.2 的 Android 半）。
 *
 * 与 iOS `WDLandscapeComponentsSnapshotTests` 同名基线（语义对应，不承诺像素一致）：
 * Robolectric NATIVE 图形真实渲染 Compose 到 Bitmap，产物写到
 * `build/screenshots/landscape/components/`，再由提交者拷入 `docs/evidence/landscape/components/`。
 *
 * 复现：`./gradlew :wisdom-ui:testDebugUnitTest --tests '*WDLandscapeComponentScreenshotTest*'`
 * 真机 / 深浅色 / RTL 组合矩阵未执行，标【未验证】。
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w1200dp-h800dp")
class WDLandscapeComponentScreenshotTest {
    @get:Rule
    val rule = createAndroidComposeRule<ComponentActivity>()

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

    private fun shoot(
        name: String,
        width: Dp,
        height: Dp,
        metrics: WDLayoutMetrics,
        fontScale: Float = 1f,
        content: @Composable () -> Unit,
    ) {
        rule.setContent {
            CompositionLocalProvider(
                LocalLayoutMetrics provides metrics,
                LocalDensity provides Density(rule.density.density, fontScale),
            ) {
                WDTheme(icons = WDGoldenIcons.iconSet) {
                    Box(modifier = Modifier.size(width, height)) { content() }
                }
            }
        }
        rule.waitForIdle()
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
        val target = File("build/screenshots/landscape/components/$name.png")
        target.parentFile?.mkdirs()
        target.outputStream().use { shot.compress(Bitmap.CompressFormat.PNG, 100, it) }
        assertTrue("截图未写入：${target.absolutePath}", target.length() > 0L)
        println("[landscape-component-shot] ${target.absolutePath} ${shot.width}x${shot.height}")
    }

    @Test
    fun `WDNavigationBar 横屏内联 44`() {
        shoot("landscape-navbar-inline", Dp(844f), Dp(120f), metrics(844f, WDOrientation.Landscape)) {
            WDNavigationBar(
                title = "今天",
                mode = WDNavigationBarMode.LargeTitle,
                style = WDNavigationBarStyle.Glass,
                actions = listOf(WDNavigationBarAction("add", WDIconName.Add, "新建任务") {}),
            )
        }
    }

    @Test
    fun `WDTabBar 横屏底部等宽`() {
        shoot("landscape-tabbar-bottom", Dp(844f), Dp(180f), metrics(844f, WDOrientation.Landscape)) {
            Column(Modifier.fillMaxSize().background(WDTheme.colors.bgGrouped)) {
                WDTabBar(
                    items = WDGoldenContent.tabItems,
                    selection = "today",
                    onSelectionChange = {},
                )
            }
        }
    }

    @Test
    fun `WDBottomSheet iPad 居中卡片`() {
        shoot("landscape-sheet-ipad-centered", Dp(1024f), Dp(520f), metrics(1024f, WDOrientation.Landscape)) {
            WDBottomSheet(
                presented = true,
                onDismissRequest = {},
                closeButtonAccessibilityLabel = "关闭",
                title = "筛选任务",
                content = {
                    Column(Modifier.fillMaxWidth()) {
                        listOf("全部任务", "只看未完成").forEach { label ->
                            BasicText(
                                text = label,
                                style = WDType.body.toTextStyle().copy(color = WDTheme.colors.textSecondary),
                                modifier = Modifier.padding(vertical = WDSpacing.s2),
                            )
                        }
                    }
                },
            )
        }
    }

    @Test
    fun `WDAlert iPad 定宽 270`() {
        shoot("landscape-alert-ipad-270", Dp(1024f), Dp(520f), metrics(1024f, WDOrientation.Landscape)) {
            WDAlert(
                presented = true,
                onDismissRequest = {},
                title = "删除这条任务？",
                message = "删除后无法恢复。",
                actions = listOf(
                    WDAlertAction("取消", WDAlertActionRole.Cancel) {},
                    WDAlertAction("删除", WDAlertActionRole.Destructive) {},
                ),
            )
        }
    }

    @Test
    fun `WDListSection list pane 320`() {
        shoot("landscape-list-pane-320", Dp(320f), Dp(420f), metrics(320f)) {
            Column(Modifier.fillMaxSize().padding(WDSpacing.s4)) {
                WDListSection(
                    items = WDGoldenContent.tasks,
                    selection = emptySet(),
                    onSelectionChange = {},
                    header = "今天",
                    row = { task, context -> GoldenTaskRow(task, context.isSelected, context.isLast) },
                )
            }
        }
    }

    @Test
    fun `WDFormRow iPad 720 字体 100`() {
        shoot(
            "landscape-form-ipad-720-base100",
            Dp(1024f),
            Dp(360f),
            metrics(1024f, WDOrientation.Landscape),
        ) {
            FormSample()
        }
    }

    @Test
    fun `WDFormRow iPad 720 字体 130`() {
        shoot(
            "landscape-form-ipad-720-ax3",
            Dp(1024f),
            Dp(420f),
            metrics(1024f, WDOrientation.Landscape),
            fontScale = 1.3f,
        ) {
            FormSample()
        }
    }

    @Test
    fun `WDCard iPad 两列`() {
        val measured = metrics(1024f, WDOrientation.Landscape)
        shoot("landscape-card-grid-ipad-2col", Dp(1024f), Dp(560f), measured) {
            val columns = WDCardColumns.count(measured)
            Column(Modifier.fillMaxSize().padding(WDSpacing.s5)) {
                repeat(2) { rowIndex ->
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(bottom = WDSpacing.s4),
                        horizontalArrangement = Arrangement.spacedBy(WDSpacing.s4),
                    ) {
                        repeat(columns) { columnIndex ->
                            WDCard(modifier = Modifier.weight(1f)) {
                                Column {
                                    BasicText(
                                        text = "家务清单 ${rowIndex * columns + columnIndex + 1}",
                                        style = WDType.headline.toTextStyle().copy(color = WDTheme.colors.textPrimary),
                                    )
                                    BasicText(
                                        text = "本周完成 2 项",
                                        style = WDType.footnote.toTextStyle().copy(color = WDTheme.colors.textSecondary),
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    @Test
    fun `WDEmptyState iPad 限宽`() {
        shoot("landscape-empty-ipad", Dp(1024f), Dp(320f), metrics(1024f, WDOrientation.Landscape)) {
            WDEmptyState(
                title = "还没有任务",
                icon = WDIconName.Task,
                message = "新建第一个任务，把要做的事记下来。",
            )
        }
    }

    @Composable
    private fun FormSample() {
        Column(Modifier.fillMaxSize().padding(horizontal = WDSpacing.s5, vertical = WDSpacing.s4)) {
            WDFormRow(label = "任务名称", helper = "给任务起一个名字") {
                BasicText(text = "整理储物间", style = WDType.body.toTextStyle().copy(color = WDTheme.colors.textPrimary))
            }
            WDFormRow(label = "负责人") {
                BasicText(text = "妈妈", style = WDType.body.toTextStyle().copy(color = WDTheme.colors.textPrimary))
            }
            WDFormRow(label = "截止时间", helper = "今天 18:00 前") {
                BasicText(text = "今天 18:00", style = WDType.body.toTextStyle().copy(color = WDTheme.colors.textPrimary))
            }
        }
    }

    @Composable
    private fun GoldenTaskRow(task: WDTaskItem, selected: Boolean, isLast: Boolean) {
        WDListRow(
            title = task.title,
            subtitle = task.subtitle,
            selected = selected,
            showsSeparator = !isLast,
            leading = { WDIcon(icon = task.icon) },
            trailing = { WDIcon(icon = WDIconName.Disclose) },
        )
    }
}
