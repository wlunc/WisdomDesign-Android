package io.github.wlunc.wisdom.golden

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.PathBuilder
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.unit.dp
import io.github.wlunc.wisdom.components.composites.WDNavigationBar.WDNavigationBar
import io.github.wlunc.wisdom.components.composites.WDNavigationBar.WDNavigationBarAction
import io.github.wlunc.wisdom.components.composites.WDNavigationBar.WDNavigationBarMode
import io.github.wlunc.wisdom.components.composites.WDNavigationBar.WDNavigationBarStyle
import io.github.wlunc.wisdom.components.composites.WDFormRow.WDFormRow
import io.github.wlunc.wisdom.components.composites.WDTabBar.WDTabBar
import io.github.wlunc.wisdom.components.composites.WDTabBar.WDTabBarItem
import io.github.wlunc.wisdom.components.primitives.WDCard.WDCard
import io.github.wlunc.wisdom.components.primitives.WDCard.WDCardStyle
import io.github.wlunc.wisdom.components.primitives.WDEmptyState.WDEmptyState
import io.github.wlunc.wisdom.components.primitives.WDIcon
import io.github.wlunc.wisdom.components.primitives.WDListRow.WDListRow
import io.github.wlunc.wisdom.components.primitives.WDListSection.WDListSection
import io.github.wlunc.wisdom.components.primitives.WDListSection.WDListSectionItemID
import io.github.wlunc.wisdom.foundation.generated.WDContentMaxWidth
import io.github.wlunc.wisdom.foundation.generated.WDIconName
import io.github.wlunc.wisdom.foundation.generated.WDSize
import io.github.wlunc.wisdom.foundation.generated.WDSpacing
import io.github.wlunc.wisdom.foundation.generated.WDType
import io.github.wlunc.wisdom.foundation.icons.WDIconSet
import io.github.wlunc.wisdom.foundation.layout.WDListDetailContainer
import io.github.wlunc.wisdom.foundation.layout.WDProvideLayoutMetrics
import io.github.wlunc.wisdom.foundation.theme.WDTheme
import io.github.wlunc.wisdom.foundation.typography.toTextStyle

/**
 * Android golden page 测试侧组合（**test-only（debug 变体），不进发布面**；截图与交互测试共用）。
 *
 * 口径 = design「横屏一级页 / iPad 分栏」（OpenSpec 3.3 Android 半）：
 * - 横屏一级页：手机横屏单列（边距 20、内容最大宽由 metrics 限宽、导航内联 44、Tab 栏底部等宽）；
 * - iPad 分栏：1024 宽 list（pane 320）+ detail / 空详情，选中与返回清空归宿主。
 *
 * 图标由测试侧注入（库内零图标资源，宿主注入 WDIconSet）；不引 material-icons。
 */
internal data class WDTaskItem(
    val id: String,
    val title: String,
    val subtitle: String,
    val icon: WDIconName,
)

internal object WDGoldenContent {
    internal val tasks: List<WDTaskItem> = listOf(
        WDTaskItem("task-1", "整理储物间", "今天 18:00 前", WDIconName.Task),
        WDTaskItem("task-2", "擦窗", "已完成", WDIconName.Chore),
        WDTaskItem("task-3", "更换床单", "明天", WDIconName.Chore),
        WDTaskItem("task-4", "采购清洁剂", "本周", WDIconName.Shopping),
    )

    internal val tabItems: List<WDTabBarItem> = listOf(
        WDTabBarItem("today", WDIconName.Home, "今天"),
        WDTabBarItem("tasks", WDIconName.Todo, "任务"),
        WDTabBarItem("family", WDIconName.Members, "家庭"),
        WDTabBarItem("me", WDIconName.Profile, "我的"),
    )
}

/**
 * 横屏一级页（844x390）：单列 + 内联导航 + 底部等宽 Tab；左右边距 20（09-layout §5.1）。
 */
@Composable
internal fun WDLandscapePrimaryPage(modifier: Modifier = Modifier) {
    WDTheme(icons = WDGoldenIcons.iconSet) {
        Box(modifier = modifier.fillMaxSize().background(WDTheme.colors.bgGrouped)) {
            WDProvideLayoutMetrics {
                Column(modifier = Modifier.fillMaxSize()) {
                    WDNavigationBar(
                        title = "今天",
                        modifier = Modifier.testTag("golden-nav"),
                        mode = WDNavigationBarMode.LargeTitle,
                        style = WDNavigationBarStyle.Glass,
                        actions = listOf(
                            WDNavigationBarAction("add", WDIconName.Add, "新建任务") {},
                        ),
                    )
                    // 手机横屏一级页：Page Spec 声明 maxContentWidth = content.maxWidth.compact(640)，
                    // 页面在 640 内居中；组件自身的 metrics 限宽（expanded=720）在此不生效。
                    Box(
                        modifier = Modifier.weight(1f).fillMaxWidth(),
                        contentAlignment = Alignment.Center,
                    ) {
                        Column(
                            modifier = Modifier
                                .widthIn(max = WDContentMaxWidth.compact)
                                .fillMaxWidth()
                                .verticalScroll(rememberScrollState())
                                .padding(horizontal = WDSpacing.s6, vertical = WDSpacing.s4),
                        ) {
                            WDListSection(
                                items = WDGoldenContent.tasks.take(2),
                                selection = emptySet(),
                                onSelectionChange = {},
                                header = "今天",
                                modifier = Modifier.testTag("golden-list"),
                                row = { task, context ->
                                    TaskRow(
                                        task = task,
                                        selected = context.isSelected,
                                        isLast = context.isLast,
                                        onClick = null,
                                    )
                                },
                            )
                        }
                    }
                    WDTabBar(
                        items = WDGoldenContent.tabItems,
                        selection = "today",
                        onSelectionChange = {},
                        modifier = Modifier.testTag("golden-tabbar"),
                    )
                }
            }
        }
    }
}

/**
 * iPad 分栏页（1024x768）：list（pane 320）+ detail / 空详情；选中受控、返回清空由宿主 [onBack]。
 */
@Composable
internal fun WDSplitPage(
    selection: String?,
    onSelectionChange: (String?) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val selectedTask = WDGoldenContent.tasks.firstOrNull { it.id == selection }
    WDTheme(icons = WDGoldenIcons.iconSet) {
        Box(modifier = modifier.fillMaxSize().background(WDTheme.colors.bgCanvas)) {
            WDProvideLayoutMetrics {
                Column(modifier = Modifier.fillMaxSize()) {
                    WDNavigationBar(
                        title = "家庭",
                        modifier = Modifier.testTag("golden-nav"),
                        mode = WDNavigationBarMode.LargeTitle,
                        style = WDNavigationBarStyle.Glass,
                        backAccessibilityLabel = if (selection != null) "返回列表" else null,
                        onBack = onBack,
                        actions = listOf(
                            WDNavigationBarAction("edit", WDIconName.Edit, "编辑") {},
                        ),
                    )
                    WDListDetailContainer(
                        selection = selection,
                        onSelectionChange = onSelectionChange,
                        modifier = Modifier.weight(1f),
                        list = { _, select ->
                            Column(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .verticalScroll(rememberScrollState())
                                    .padding(horizontal = WDSpacing.s4, vertical = WDSpacing.s4),
                            ) {
                                WDListSection(
                                    items = WDGoldenContent.tasks,
                                    selection = selectedTask
                                        ?.let { setOf(WDListSectionItemID(it)) }
                                        ?: emptySet(),
                                    onSelectionChange = {},
                                    header = "今天",
                                    modifier = Modifier.testTag("golden-list"),
                                    row = { task, context ->
                                        TaskRow(
                                            task = task,
                                            selected = context.isSelected,
                                            isLast = context.isLast,
                                            onClick = { select(task.id) },
                                        )
                                    },
                                )
                            }
                        },
                        detail = { id -> TaskDetailPane(WDGoldenContent.tasks.first { it.id == id }) },
                        emptyDetail = { TaskEmptyDetailPane() },
                    )
                }
            }
        }
    }
}

@Composable
private fun TaskRow(
    task: WDTaskItem,
    selected: Boolean,
    isLast: Boolean,
    onClick: (() -> Unit)?,
) {
    WDListRow(
        title = task.title,
        subtitle = task.subtitle,
        selected = selected,
        onClick = onClick,
        showsSeparator = !isLast,
        leading = { WDIcon(icon = task.icon) },
        trailing = { WDIcon(icon = WDIconName.Disclose) },
    )
}

@Composable
private fun TaskDetailPane(task: WDTaskItem) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(WDSpacing.s5)
            .testTag("golden-detail"),
    ) {
        BasicText(
            text = "详情：" + task.title,
            style = WDType.title2.toTextStyle().copy(color = WDTheme.colors.textPrimary),
        )
        Spacer(modifier = Modifier.height(WDSpacing.s4))
        WDFormRow(label = "状态") {
            BasicText(text = "进行中", style = WDType.body.toTextStyle().copy(color = WDTheme.colors.textPrimary))
        }
        WDFormRow(label = "负责人", helper = "可随时改派") {
            BasicText(text = "妈妈", style = WDType.body.toTextStyle().copy(color = WDTheme.colors.textPrimary))
        }
        Spacer(modifier = Modifier.height(WDSpacing.s4))
        WDCard(style = WDCardStyle.Sunken) {
            Column {
                BasicText(
                    text = "备注",
                    style = WDType.headline.toTextStyle().copy(color = WDTheme.colors.textPrimary),
                )
                Spacer(modifier = Modifier.height(WDSpacing.s2))
                BasicText(
                    text = "阳台的窗户也一起擦一下。",
                    style = WDType.footnote.toTextStyle().copy(color = WDTheme.colors.textSecondary),
                )
            }
        }
    }
}

@Composable
private fun TaskEmptyDetailPane() {
    Box(
        modifier = Modifier.fillMaxSize().testTag("golden-empty"),
        contentAlignment = Alignment.Center,
    ) {
        WDEmptyState(
            title = "选择左侧的任务",
            icon = WDIconName.Task,
            message = "这里会显示任务详情。",
        )
    }
}

/** golden page 样例图标（test-only）：与 demo 同款的少量自绘 Material 风格图标。 */
internal object WDGoldenIcons {
    private const val STROKE_WIDTH: Float = 1.8f
    private val INK: Color = Color.Black

    internal val iconSet: WDIconSet = WDIconSet.of(
        WDIconName.Home to home(),
        WDIconName.Todo to todo(),
        WDIconName.Members to members(),
        WDIconName.Profile to profile(),
        WDIconName.Back to back(),
        WDIconName.Add to add(),
        WDIconName.Edit to edit(),
        WDIconName.Task to task(),
        WDIconName.Chore to chore(),
        WDIconName.Shopping to shopping(),
        WDIconName.Disclose to disclose(),
    )

    private fun vector(
        name: String,
        autoMirror: Boolean = false,
        draw: ImageVector.Builder.() -> Unit,
    ): ImageVector = ImageVector.Builder(
        name = name,
        defaultWidth = WDSize.iconLg,
        defaultHeight = WDSize.iconLg,
        viewportWidth = 24f,
        viewportHeight = 24f,
        autoMirror = autoMirror,
    ).apply(draw).build()

    private fun ImageVector.Builder.stroke(draw: PathBuilder.() -> Unit) {
        path(
            stroke = SolidColor(INK),
            strokeLineWidth = STROKE_WIDTH,
            strokeLineCap = StrokeCap.Round,
            strokeLineJoin = StrokeJoin.Round,
            pathBuilder = draw,
        )
    }

    private fun PathBuilder.circle(cx: Float, cy: Float, radius: Float) {
        val k = radius * 0.5523f
        moveTo(cx + radius, cy)
        curveTo(cx + radius, cy + k, cx + k, cy + radius, cx, cy + radius)
        curveTo(cx - k, cy + radius, cx - radius, cy + k, cx - radius, cy)
        curveTo(cx - radius, cy - k, cx - k, cy - radius, cx, cy - radius)
        curveTo(cx + k, cy - radius, cx + radius, cy - k, cx + radius, cy)
        close()
    }

    private fun home(): ImageVector = vector("wd.home") {
        stroke {
            moveTo(3f, 11f); lineTo(12f, 4f); lineTo(21f, 11f)
            moveTo(5.5f, 9.5f); lineTo(5.5f, 20f); lineTo(18.5f, 20f); lineTo(18.5f, 9.5f)
            moveTo(10f, 20f); lineTo(10f, 14f); lineTo(14f, 14f); lineTo(14f, 20f)
        }
    }

    private fun todo(): ImageVector = vector("wd.todo") {
        stroke { circle(12f, 12f, 7f) }
    }

    private fun members(): ImageVector = vector("wd.members") {
        stroke {
            circle(8f, 8f, 2.5f)
            moveTo(3f, 19f); lineTo(3f, 17.5f); lineTo(5f, 15.5f); lineTo(11f, 15.5f)
            lineTo(13f, 17.5f); lineTo(13f, 19f)
            circle(16.5f, 9f, 2f)
            moveTo(15f, 19f); lineTo(15f, 18f); lineTo(16.5f, 16.5f); lineTo(20f, 16.5f)
            lineTo(21.5f, 18f); lineTo(21.5f, 19f)
        }
    }

    private fun profile(): ImageVector = vector("wd.profile") {
        stroke {
            circle(12f, 8f, 3.5f)
            moveTo(5f, 20f); lineTo(5f, 18f); curveTo(5f, 16.5f, 6.5f, 15.5f, 8f, 15.5f)
            lineTo(16f, 15.5f); curveTo(17.5f, 15.5f, 19f, 16.5f, 19f, 18f); lineTo(19f, 20f)
        }
    }

    private fun back(): ImageVector = vector("wd.back", autoMirror = true) {
        stroke {
            moveTo(20f, 12f); lineTo(4f, 12f)
            moveTo(11f, 5f); lineTo(4f, 12f); lineTo(11f, 19f)
        }
    }

    private fun add(): ImageVector = vector("wd.add") {
        stroke {
            moveTo(12f, 5f); lineTo(12f, 19f)
            moveTo(5f, 12f); lineTo(19f, 12f)
        }
    }

    private fun edit(): ImageVector = vector("wd.edit") {
        stroke {
            moveTo(4f, 20f); lineTo(8f, 19f); lineTo(19f, 8f); lineTo(16f, 5f); lineTo(5f, 16f); close()
            moveTo(14f, 7f); lineTo(17f, 10f)
        }
    }

    private fun task(): ImageVector = vector("wd.task") {
        stroke {
            moveTo(7f, 5f); lineTo(19f, 5f); lineTo(19f, 19f); lineTo(7f, 19f); close()
            moveTo(4f, 8f); lineTo(6f, 10f); lineTo(9f, 7f)
            moveTo(11f, 10f); lineTo(16f, 10f)
            moveTo(11f, 14f); lineTo(16f, 14f)
        }
    }

    private fun chore(): ImageVector = vector("wd.chore") {
        stroke {
            moveTo(12f, 4f); lineTo(13.5f, 9.5f); lineTo(19f, 11f); lineTo(13.5f, 12.5f)
            lineTo(12f, 18f); lineTo(10.5f, 12.5f); lineTo(5f, 11f); lineTo(10.5f, 9.5f); close()
            moveTo(18.5f, 16f); lineTo(19.2f, 17.8f); lineTo(21f, 18.5f); lineTo(19.2f, 19.2f)
            lineTo(18.5f, 21f); lineTo(17.8f, 19.2f); lineTo(16f, 18.5f); lineTo(17.8f, 17.8f); close()
        }
    }

    private fun shopping(): ImageVector = vector("wd.shopping") {
        stroke {
            moveTo(4f, 9f); lineTo(20f, 9f)
            moveTo(4f, 9f); lineTo(5.5f, 19f); lineTo(18.5f, 19f); lineTo(20f, 9f)
            moveTo(9f, 9f); curveTo(9f, 5.5f, 10f, 4f, 12f, 4f); curveTo(14f, 4f, 15f, 5.5f, 15f, 9f)
        }
    }

    private fun disclose(): ImageVector = vector("wd.disclose", autoMirror = true) {
        stroke {
            moveTo(9f, 5f); lineTo(16f, 12f); lineTo(9f, 19f)
        }
    }
}
