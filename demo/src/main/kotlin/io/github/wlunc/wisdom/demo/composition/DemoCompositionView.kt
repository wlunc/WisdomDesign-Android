package io.github.wlunc.wisdom.demo.composition

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import io.github.wlunc.wisdom.components.composites.WDFAB.WDFAB
import io.github.wlunc.wisdom.components.composites.WDFAB.WDFABAction
import io.github.wlunc.wisdom.components.composites.WDNavigationBar.WDNavigationBar
import io.github.wlunc.wisdom.components.composites.WDPicker.WDPicker
import io.github.wlunc.wisdom.components.composites.WDPicker.WDPickerOption
import io.github.wlunc.wisdom.components.composites.WDSegmentedControl.WDSegmentedControl
import io.github.wlunc.wisdom.components.composites.WDSegmentedControl.WDSegmentedControlItem
import io.github.wlunc.wisdom.components.composites.WDTabBar.WDTabBar
import io.github.wlunc.wisdom.components.composites.WDTabBar.WDTabBarItem
import io.github.wlunc.wisdom.components.primitives.WDBadge.WDBadge
import io.github.wlunc.wisdom.components.primitives.WDBottomSheet.WDBottomSheet
import io.github.wlunc.wisdom.components.primitives.WDButton
import io.github.wlunc.wisdom.components.primitives.WDButtonVariant
import io.github.wlunc.wisdom.components.primitives.WDCard.WDCard
import io.github.wlunc.wisdom.components.primitives.WDCard.WDCardStyle
import io.github.wlunc.wisdom.components.primitives.WDCheckbox.WDCheckbox
import io.github.wlunc.wisdom.components.primitives.WDIcon
import io.github.wlunc.wisdom.components.primitives.WDListRow.WDListRow
import io.github.wlunc.wisdom.components.primitives.WDListSection.WDListSection
import io.github.wlunc.wisdom.components.primitives.WDListSection.WDListSectionItemID
import io.github.wlunc.wisdom.components.primitives.WDProgressBar.WDProgressBar
import io.github.wlunc.wisdom.components.primitives.WDSlider.WDSlider
import io.github.wlunc.wisdom.components.primitives.WDSwitch.WDSwitch
import io.github.wlunc.wisdom.components.primitives.WDTextField.WDTextField
import io.github.wlunc.wisdom.components.composites.WDNavigationBar.WDNavigationBarMode
import io.github.wlunc.wisdom.components.primitives.WDBottomSheet.WDBottomSheet
import io.github.wlunc.wisdom.foundation.generated.WDIconName
import io.github.wlunc.wisdom.foundation.generated.WDSize
import io.github.wlunc.wisdom.foundation.generated.WDRadius
import io.github.wlunc.wisdom.foundation.generated.WDSpacing
import io.github.wlunc.wisdom.foundation.generated.WDType
import io.github.wlunc.wisdom.foundation.theme.WDTheme
import io.github.wlunc.wisdom.foundation.typography.toTextStyle

/**
 * 5 个冻结组合场景（顺序 = DEMO-SPEC §4.4 = iOS demo 顺序）。
 * scrollLink 因库不支持滚动联动 API 降级为静态展示（规格允许，标【未验证】）；
 * rangeSlider 因库仅单值 WDSlider，用两个独立 Slider 展示并说明差异。
 */
private data class DemoCompositionScenario(
    val id: String,
    val title: String,
    val subtitle: String,
)

private val SCENARIOS: List<DemoCompositionScenario> = listOf(
    DemoCompositionScenario("card", "卡片容器", "WDCard 里组合头像、徽章、进度、开关、列表与按钮"),
    DemoCompositionScenario("bottomSheet", "底部面板容器", "面板里组合输入框、卡片、开关、进度与固定页脚"),
    DemoCompositionScenario("scrollLink", "滚动联动", "大标题折叠、Tab 栏收起、FAB 缩小（本轮静态展示）"),
    DemoCompositionScenario("rangeSlider", "范围滑杆", "两个手柄的区间取值"),
    DemoCompositionScenario("expiredDate", "日期过期提示", "过期日期 danger 色 + 读屏提示"),
)

/** 组合场景页：scenarioId 由 DemoRoot 的列表页传入（对应 DemoScenarioCatalog.id）。 */
@Composable
public fun DemoCompositionView(
    scenarioId: String,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val scenario = SCENARIOS.firstOrNull { it.id == scenarioId } ?: SCENARIOS.first()
    Column(modifier = modifier.fillMaxSize().background(WDTheme.colors.bgCanvas)) {
        WDNavigationBar(
            title = scenario.title,
            mode = WDNavigationBarMode.Inline,
            backAccessibilityLabel = "返回目录",
            onBack = onBack,
        )
        when (scenario.id) {
            "card" -> DemoCardComposition()
            "bottomSheet" -> DemoBottomSheetComposition()
            "scrollLink" -> DemoScrollLinkComposition()
            "rangeSlider" -> DemoRangeSliderComposition()
            "expiredDate" -> DemoExpiredDateComposition()
        }
    }
}

@Composable
private fun DemoCardComposition() {
    val colors = WDTheme.colors
    var reminder by remember { mutableStateOf(true) }
    var autoArchive by remember { mutableStateOf(false) }
    var inFamily by remember { mutableStateOf(true) }
    var segment by remember { mutableStateOf("elevated") }

    LazyColumn(
        modifier = Modifier.fillMaxSize().testTag("composition-card"),
        contentPadding = PaddingValues(WDSpacing.s5),
        verticalArrangement = Arrangement.spacedBy(WDSpacing.s5),
    ) {
        item {
            Text(
                "WDCard 是容器：同一张卡里可以组合头像、徽章、进度、开关、列表行和按钮。",
                style = WDType.body.toTextStyle(),
                color = colors.textSecondary,
            )
        }
        item {
            DemoSectionCard(title = "卡片样式") {
                WDSegmentedControl(
                    items = listOf(
                        WDSegmentedControlItem("elevated", "阴影"),
                        WDSegmentedControlItem("outlined", "描边"),
                        WDSegmentedControlItem("glass", "玻璃"),
                    ),
                    selection = segment,
                    onSelectionChange = { segment = it },
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        }
        item {
            DemoSectionCard(title = "任务摘要卡", subtitle = "WDCard + 头像 / 徽章 / 进度 / 按钮") {
                Column(verticalArrangement = Arrangement.spacedBy(WDSpacing.s4)) {
                    Row(horizontalArrangement = Arrangement.spacedBy(WDSpacing.s3), verticalAlignment = Alignment.CenterVertically) {
                        WDIcon(WDIconName.Chore, contentDescription = "家务任务")
                        Column(verticalArrangement = Arrangement.spacedBy(WDSpacing.s1)) {
                            Text("本周家务", style = WDType.headline.toTextStyle(), color = colors.textPrimary)
                            Text("已完成 3 项，共 5 项", style = WDType.footnote.toTextStyle(), color = colors.textSecondary)
                        }
                    }
                    WDBadge("进行中")
                    WDProgressBar(
                        value = 0.6f,
                        label = "完成度",
                        valueText = "3/5",
                        modifier = Modifier.fillMaxWidth(),
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(WDSpacing.s3)) {
                        WDButton("添加任务", {}, variant = WDButtonVariant.Tonal)
                        WDButton("查看全部", {}, variant = WDButtonVariant.Plain)
                    }
                }
            }
        }
        item {
            DemoSectionCard(title = "设置卡片", subtitle = "WDCard + 开关 / 勾选 / 徽章") {
                Column(verticalArrangement = Arrangement.spacedBy(WDSpacing.s3)) {
                    WDSwitch(on = reminder, onCheckedChange = { reminder = it }, label = "每日提醒")
                    WDSwitch(on = autoArchive, onCheckedChange = { autoArchive = it }, label = "完成后自动归档")
                    WDCheckbox(checked = inFamily, onCheckedChange = { inFamily = it }, label = "加入家庭空间")
                    Row(horizontalArrangement = Arrangement.spacedBy(WDSpacing.s3), verticalAlignment = Alignment.CenterVertically) {
                        WDIcon(WDIconName.Synced, contentDescription = null, size = WDSize.iconSm)
                        Text("离线也可编辑，联网后自动同步", style = WDType.caption1.toTextStyle(), color = colors.textSecondary)
                    }
                }
            }
        }
        item {
            DemoSectionCard(title = "嵌套列表卡", subtitle = "WDCard + WDListSection / WDListRow") {
                val tasks = listOf("整理储物间" to "今天 18:00 前", "擦窗" to "已完成", "更换床单" to "明天")
                val selection = remember { mutableStateOf(setOf<WDListSectionItemID<String>>()) }
                WDListSection(
                    items = tasks.map { it.first },
                    selection = selection.value,
                    onSelectionChange = { selection.value = it },
                    header = "今天的任务",
                    modifier = Modifier.fillMaxWidth(),
                    row = { item, context ->
                        val meta = tasks.firstOrNull { it.first == item }
                        WDListRow(
                            title = item,
                            subtitle = meta?.second,
                            onClick = {},
                            showsSeparator = !context.isLast,
                        )
                    },
                )
            }
        }
    }
}

@Composable
private fun DemoBottomSheetComposition() {
    val colors = WDTheme.colors
    var shown by remember { mutableStateOf(false) }
    var taskTitle by remember { mutableStateOf("整理储物间") }
    var reminder by remember { mutableStateOf(true) }
    var inFamily by remember { mutableStateOf(true) }

    LazyColumn(
        modifier = Modifier.fillMaxSize().testTag("composition-bottomSheet"),
        contentPadding = PaddingValues(WDSpacing.s5),
        verticalArrangement = Arrangement.spacedBy(WDSpacing.s5),
    ) {
        item {
            Text(
                "WDBottomSheet 是容器：面板里可以继续放 Card、TextField、Switch、进度和固定页脚。",
                style = WDType.body.toTextStyle(),
                color = colors.textSecondary,
            )
        }
        item {
            DemoSectionCard(title = "组合面板", subtitle = "点按钮打开：输入框 + 卡片 + 开关 + 进度 + 页脚") {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(WDSpacing.s4),
                ) {
                    WDButton("打开组合面板", { shown = true }, modifier = Modifier.testTag("composition-sheet-open"))
                    Text(
                        "面板打开后，可以试试输入框：键盘会把面板整体上移。",
                        style = WDType.footnote.toTextStyle(),
                        color = colors.textSecondary,
                    )
                }
            }
        }
        item {
            DemoSectionCard(title = "面板里的层级", subtitle = "面板容器 → 内容 → 卡片容器 → 行/开关") {
                Column(verticalArrangement = Arrangement.spacedBy(WDSpacing.s2)) {
                    listOf(
                        "WDBottomSheet：标题、滚动内容、固定页脚",
                        "WDCard：任务信息与提醒开关的二级分组",
                        "WDTextField / WDSwitch / WDCheckbox：表单输入",
                        "WDProgressBar：面板内的状态反馈",
                        "WDButton：页脚主次操作，右对齐",
                    ).forEach { note -> DemoBullet(note) }
                }
            }
        }
    }

    if (shown) {
        WDBottomSheet(
            presented = true,
            onDismissRequest = { shown = false },
            content = {
                CompositionSheetContent(
                    taskTitle = taskTitle,
                    onTaskTitleChange = { taskTitle = it },
                    reminder = reminder,
                    onReminderChange = { reminder = it },
                    inFamily = inFamily,
                    onInFamilyChange = { inFamily = it },
                )
            },
            title = "新建任务",
            closeButtonAccessibilityLabel = "关闭新建任务",
            onCloseButtonTap = { shown = false },
            modifier = Modifier.testTag("composition-sheet"),
            footer = {
                Row(horizontalArrangement = Arrangement.spacedBy(WDSpacing.s3)) {
                    WDButton("取消", { shown = false }, variant = WDButtonVariant.Outline)
                    WDButton("创建", { shown = false })
                }
            },
        )
    }
}

@Composable
private fun CompositionSheetContent(
    taskTitle: String,
    onTaskTitleChange: (String) -> Unit,
    reminder: Boolean,
    onReminderChange: (Boolean) -> Unit,
    inFamily: Boolean,
    onInFamilyChange: (Boolean) -> Unit,
) {
    val colors = WDTheme.colors
    Column(
        modifier = Modifier.fillMaxWidth().padding(WDSpacing.s5),
        verticalArrangement = Arrangement.spacedBy(WDSpacing.s4),
    ) {
        WDTextField(
            text = taskTitle,
            onValueChange = onTaskTitleChange,
            label = "任务名称",
            modifier = Modifier.fillMaxWidth(),
        )
        WDCard(style = WDCardStyle.Outlined) {
            Column(verticalArrangement = Arrangement.spacedBy(WDSpacing.s3)) {
                Row(horizontalArrangement = Arrangement.spacedBy(WDSpacing.s3), verticalAlignment = Alignment.CenterVertically) {
                    WDIcon(WDIconName.Calendar, contentDescription = null, size = WDSize.iconSm)
                    Text("今天 18:00 前", style = WDType.subheadline.toTextStyle(), color = colors.textSecondary)
                }
                WDSwitch(on = reminder, onCheckedChange = onReminderChange, label = "到时提醒")
                WDCheckbox(checked = inFamily, onCheckedChange = onInFamilyChange, label = "加入家庭空间")
            }
        }
        WDProgressBar(
            value = 0.6f,
            label = "本周完成度",
            valueText = "3/5",
            modifier = Modifier.fillMaxWidth(),
        )
    }
}

/** 滚动联动：库无 wdScrollOffsetY 等价 API，降级为静态布局展示（DEMO-SPEC §4.4 允许并标【未验证】）。 */
@Composable
private fun DemoScrollLinkComposition() {
    val colors = WDTheme.colors
    var tabSelection by remember { mutableStateOf("today") }

    Box(modifier = Modifier.fillMaxSize().testTag("composition-scrollLink")) {
        Column {
            WDNavigationBar(
                title = "家庭",
                mode = WDNavigationBarMode.LargeTitle,
                backAccessibilityLabel = "返回目录",
            )
            LazyColumn(
                modifier = Modifier.fillMaxWidth().weight(1f),
                contentPadding = PaddingValues(WDSpacing.s5),
                verticalArrangement = Arrangement.spacedBy(WDSpacing.s3),
            ) {
                item {
                    Text(
                        "向下滚动：大标题折叠、Tab 栏收起、FAB 缩小；本轮为静态展示，滚动联动 API 已登记【未验证】。",
                        style = WDType.body.toTextStyle(),
                        color = colors.textSecondary,
                    )
                }
                items(12) { index ->
                    Text(
                        "第 ${index + 1} 行 · 滚动这一段来观察顶栏与底栏联动",
                        style = WDType.body.toTextStyle(),
                        color = colors.textSecondary,
                        modifier = Modifier.fillMaxWidth().padding(vertical = WDSpacing.s3),
                    )
                }
            }
            WDTabBar(
                items = listOf(
                    WDTabBarItem("today", WDIconName.Home, "今天"),
                    WDTabBarItem("tasks", WDIconName.Todo, "任务"),
                    WDTabBarItem("family", WDIconName.Members, "家庭"),
                ),
                selection = tabSelection,
                onSelectionChange = { tabSelection = it },
            )
        }
        WDFAB(
            icon = WDIconName.Add,
            accessibilityLabel = "新建任务",
            modifier = Modifier.align(Alignment.BottomEnd).padding(WDSpacing.s5),
            actions = listOf(
                WDFABAction("task", WDIconName.Task, "任务", {}),
                WDFABAction("chore", WDIconName.Chore, "家务", {}),
            ),
        )
    }
}

/** 范围滑杆：库仅单值 WDSlider，用两个独立 Slider 组合区间并说明差异。 */
@Composable
private fun DemoRangeSliderComposition() {
    val colors = WDTheme.colors
    var lower by remember { mutableFloatStateOf(0.4f) }
    var upper by remember { mutableFloatStateOf(0.9f) }

    LazyColumn(
        modifier = Modifier.fillMaxSize().testTag("composition-rangeSlider"),
        contentPadding = PaddingValues(WDSpacing.s5),
        verticalArrangement = Arrangement.spacedBy(WDSpacing.s5),
    ) {
        item {
            Text(
                "两个手柄，两端不允许交叉，最小间隔 = 1 步长；库为单值 WDSlider，这里用两个独立滑杆组合并说明差异。",
                style = WDType.body.toTextStyle(),
                color = colors.textSecondary,
            )
        }
        item {
            DemoSectionCard(title = "区间下限", subtitle = "拖动不超过上限") {
                WDSlider(
                    value = lower,
                    onValueChange = { lower = it.coerceAtMost(upper - 0.1f) },
                    label = "预算下限",
                    modifier = Modifier.fillMaxWidth().testTag("composition-range-lower"),
                )
            }
        }
        item {
            DemoSectionCard(title = "区间上限", subtitle = "拖动不低于下限") {
                WDSlider(
                    value = upper,
                    onValueChange = { upper = it.coerceAtLeast(lower + 0.1f) },
                    label = "预算上限",
                    modifier = Modifier.fillMaxWidth().testTag("composition-range-upper"),
                )
            }
        }
        item {
            Text(
                text = "当前区间：${(lower * 100).toInt()}% – ${(upper * 100).toInt()}%",
                style = WDType.callout.toTextStyle(),
                color = colors.textSecondary,
                modifier = Modifier.semantics { contentDescription = "当前区间：${(lower * 100).toInt()}% – ${(upper * 100).toInt()}%" },
            )
        }
    }
}

/** 日期过期提示：过期日期用 statusDanger 色并挂读屏提示（B17-3 场景的静态形态）。 */
@Composable
private fun DemoExpiredDateComposition() {
    val colors = WDTheme.colors
    var pickerValue by remember { mutableStateOf<Long?>(null) }
    val today = remember { System.currentTimeMillis() / 86_400_000L * 86_400_000L }

    LazyColumn(
        modifier = Modifier.fillMaxSize().testTag("composition-expiredDate"),
        contentPadding = PaddingValues(WDSpacing.s5),
        verticalArrangement = Arrangement.spacedBy(WDSpacing.s5),
    ) {
        item {
            Text(
                "已过期的日期用 status.danger，并挂调用方给的读屏提示；跨午夜由系统日变更通知自己翻转。",
                style = WDType.body.toTextStyle(),
                color = colors.textSecondary,
            )
        }
        item {
            DemoSectionCard(title = "选择日期", subtitle = "过期日期 danger 色 + 读屏 hint") {
                Column(verticalArrangement = Arrangement.spacedBy(WDSpacing.s3)) {
                    WDPicker(
                        selection = pickerValue?.let { "expired" } ?: "none",
                        onSelectionChange = { id -> pickerValue = if (id == "expired") today - 5 * 86_400_000L else null },
                        label = "日期状态",
                        options = listOf(
                            WDPickerOption("none", "未设置"),
                            WDPickerOption("expired", "已过期（5 天前）"),
                        ),
                        modifier = Modifier.fillMaxWidth(),
                    )
                    if (pickerValue != null) {
                        Text(
                            "上次完成：已过期",
                            style = WDType.subheadline.toTextStyle(),
                            color = colors.statusDanger,
                            modifier = Modifier.semantics { contentDescription = "上次完成，已过期" },
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun DemoSectionCard(
    title: String,
    subtitle: String? = null,
    content: @Composable () -> Unit,
) {
    val colors = WDTheme.colors
    Column(verticalArrangement = Arrangement.spacedBy(WDSpacing.s3)) {
        Column(verticalArrangement = Arrangement.spacedBy(WDSpacing.s1)) {
            Text(title, style = WDType.headline.toTextStyle(), color = colors.textPrimary)
            if (subtitle != null) {
                Text(subtitle, style = WDType.footnote.toTextStyle(), color = colors.textSecondary)
            }
        }
        content()
    }
}

@Composable
private fun DemoBullet(text: String) {
    val colors = WDTheme.colors
    Row(horizontalArrangement = Arrangement.spacedBy(WDSpacing.s3)) {
        Box(
            modifier = Modifier
                .padding(top = WDSpacing.s3)
                .clip(RoundedCornerShape(WDRadius.full))
                .background(colors.textBrand)
                .padding(WDSpacing.s1),
        )
        Text(text, style = WDType.subheadline.toTextStyle(), color = colors.textSecondary)
    }
}