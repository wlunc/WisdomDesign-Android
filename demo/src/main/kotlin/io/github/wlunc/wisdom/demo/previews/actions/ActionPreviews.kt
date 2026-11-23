package io.github.wlunc.wisdom.demo.previews.actions

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import io.github.wlunc.wisdom.demo.catalog.DemoSettingKeys
import io.github.wlunc.wisdom.demo.catalog.DemoSettings
import io.github.wlunc.wisdom.components.composites.WDFAB.WDFAB
import io.github.wlunc.wisdom.components.composites.WDFAB.WDFABAction
import io.github.wlunc.wisdom.components.composites.WDFAB.WDFABShape
import io.github.wlunc.wisdom.components.composites.WDFAB.WDFABSize
import io.github.wlunc.wisdom.components.composites.WDNavigationBar.WDNavigationBar
import io.github.wlunc.wisdom.components.composites.WDNavigationBar.WDNavigationBarAction
import io.github.wlunc.wisdom.components.composites.WDNavigationBar.WDNavigationBarMode
import io.github.wlunc.wisdom.components.composites.WDNavigationBar.WDNavigationBarStyle
import io.github.wlunc.wisdom.components.composites.WDPullToRefresh.wdPullRefresh
import io.github.wlunc.wisdom.components.composites.WDTabBar.WDTabBar
import io.github.wlunc.wisdom.components.composites.WDTabBar.WDTabBarItem
import io.github.wlunc.wisdom.components.composites.WDToolbar.WDToolbar
import io.github.wlunc.wisdom.components.composites.WDToolbar.WDToolbarItem
import io.github.wlunc.wisdom.components.primitives.WDActionSheet.WDActionSheet
import io.github.wlunc.wisdom.components.primitives.WDActionSheet.WDActionSheetItem
import io.github.wlunc.wisdom.components.primitives.WDActionSheet.WDActionSheetItemRole
import io.github.wlunc.wisdom.components.primitives.WDAlert.WDAlert
import io.github.wlunc.wisdom.components.primitives.WDAlert.WDAlertAction
import io.github.wlunc.wisdom.components.primitives.WDAlert.WDAlertActionRole
import io.github.wlunc.wisdom.components.primitives.WDBadge.WDBadgeValue
import io.github.wlunc.wisdom.components.primitives.WDBottomSheet.WDBottomSheet
import io.github.wlunc.wisdom.components.primitives.WDButton
import io.github.wlunc.wisdom.components.primitives.WDButtonSize
import io.github.wlunc.wisdom.components.primitives.WDButtonVariant
import io.github.wlunc.wisdom.components.primitives.WDIcon
import io.github.wlunc.wisdom.components.primitives.WDIconButton
import io.github.wlunc.wisdom.components.primitives.WDToast.WDToast
import io.github.wlunc.wisdom.components.primitives.WDToast.WDToastAction
import io.github.wlunc.wisdom.components.primitives.WDToast.WDToastVariant
import io.github.wlunc.wisdom.foundation.generated.WDIconName
import io.github.wlunc.wisdom.foundation.generated.WDRadius
import io.github.wlunc.wisdom.foundation.generated.WDSize
import io.github.wlunc.wisdom.foundation.generated.WDSpacing
import io.github.wlunc.wisdom.foundation.generated.WDType
import io.github.wlunc.wisdom.foundation.theme.WDTheme
import io.github.wlunc.wisdom.foundation.typography.toTextStyle

// 预览内部小工具：全部走公开令牌，避免裸 dp/sp 与颜色字面量。
@Composable
private fun DemoCaption(text: String, modifier: Modifier = Modifier) {
    BasicText(
        text = text,
        style = WDType.caption1.toTextStyle().copy(color = WDTheme.colors.textTertiary),
        modifier = modifier,
    )
}

@Composable
private fun DemoBody(text: String, modifier: Modifier = Modifier) {
    BasicText(
        text = text,
        style = WDType.body.toTextStyle().copy(color = WDTheme.colors.textSecondary),
        modifier = modifier,
    )
}

/** 读枚举档：缺失 key → 库默认档 ordinal；越界 → clamp 到 values().lastIndex。 */
private fun demoOrdinal(settings: DemoSettings, key: String, fallback: Int, lastIndex: Int): Int =
    settings.enums[key]?.coerceIn(0, lastIndex.coerceAtLeast(0)) ?: fallback

@Composable
public fun DemoButtonPreview(modifier: Modifier = Modifier, settings: DemoSettings = DemoSettings()) {
    val variants = WDButtonVariant.entries
    val sizes = WDButtonSize.entries
    val variant = variants[demoOrdinal(settings, DemoSettingKeys.ButtonVariant, WDButtonVariant.Filled.ordinal, variants.lastIndex)]
    val size = sizes[demoOrdinal(settings, DemoSettingKeys.ButtonSize, WDButtonSize.Md.ordinal, sizes.lastIndex)]
    var taps by remember { mutableIntStateOf(0) }
    var loading by remember { mutableStateOf(false) }
    val labels = mapOf(
        WDButtonVariant.Filled to "提交任务", WDButtonVariant.Tonal to "分享",
        WDButtonVariant.Glass to "浮层操作", WDButtonVariant.Outline to "继续",
        WDButtonVariant.Plain to "了解更多", WDButtonVariant.Destructive to "删除",
    )
    val leading: WDIconName? = when (variant) {
        WDButtonVariant.Filled -> WDIconName.Add
        WDButtonVariant.Tonal -> WDIconName.Share
        WDButtonVariant.Destructive -> WDIconName.Delete
        else -> null
    }
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(WDSpacing.s3)) {
        WDButton(
            text = labels[variant] ?: "操作",
            onClick = { taps++ },
            variant = variant,
            size = size,
            loading = loading,
            loadingLabel = "处理中",
            leadingIcon = leading?.let { { WDIcon(it, size = WDSize.iconSm) } },
        )
        Row(horizontalArrangement = Arrangement.spacedBy(WDSpacing.s3)) {
            WDButton(text = "禁用", onClick = {}, enabled = false, size = size)
            WDButton(text = if (loading) "停止加载" else "模拟加载", onClick = { loading = !loading }, size = size)
        }
        DemoCaption(text = "轻触 " + taps + " 次")
    }
}

@Composable
public fun DemoIconButtonPreview(modifier: Modifier = Modifier, settings: DemoSettings = DemoSettings()) {
    val sizes = WDButtonSize.entries
    val names = WDIconName.entries
    // 契约：variant 复用 WDButtonVariant 子集（Destructive 不用），ordinal 按子集顺序。
    val allowed = listOf(
        WDButtonVariant.Plain, WDButtonVariant.Filled, WDButtonVariant.Tonal,
        WDButtonVariant.Glass, WDButtonVariant.Outline,
    )
    val size = sizes[demoOrdinal(settings, DemoSettingKeys.IconButtonSize, WDButtonSize.Md.ordinal, sizes.lastIndex)]
    val icon = names[demoOrdinal(settings, DemoSettingKeys.IconButtonIcon, WDIconName.Add.ordinal, names.lastIndex)]
    val variant = allowed[demoOrdinal(settings, DemoSettingKeys.IconButtonVariant, allowed.indexOf(WDButtonVariant.Plain), allowed.lastIndex)]
    var taps by remember { mutableIntStateOf(0) }
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(WDSpacing.s3)) {
        WDIconButton(icon = icon, accessibilityLabel = "图标动作", onClick = { taps++ }, variant = variant, size = size)
        Row(horizontalArrangement = Arrangement.spacedBy(WDSpacing.s3)) {
            WDIconButton(icon = WDIconName.Add, accessibilityLabel = "添加", onClick = {}, size = size, loading = true)
            WDIconButton(icon = WDIconName.More, accessibilityLabel = "更多", onClick = {}, size = size, shape = io.github.wlunc.wisdom.components.primitives.WDIconButtonShape.RoundedSquare)
        }
        DemoCaption(text = "轻触 " + taps + " 次")
    }
}

@Composable
public fun DemoAlertPreview(modifier: Modifier = Modifier, settings: DemoSettings = DemoSettings()) {
    var shown by remember { mutableStateOf(false) }
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(WDSpacing.s4),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        DemoBody(text = "阻断式弹窗：必须做出选择。", modifier = Modifier.fillMaxWidth())
        WDButton(text = "删除任务", onClick = { shown = true }, variant = WDButtonVariant.Destructive)
        DemoCaption(text = if (shown) "已弹出" else "已关闭")
    }
    WDAlert(
        presented = shown,
        onDismissRequest = { shown = false },
        title = "删除这条任务？",
        message = "删除后无法恢复，其他成员也看不到了。",
        actions = listOf(
            WDAlertAction("取消", WDAlertActionRole.Cancel) { shown = false },
            WDAlertAction("删除", WDAlertActionRole.Destructive) { shown = false },
        ),
    )
}

@Composable
public fun DemoActionSheetPreview(modifier: Modifier = Modifier, settings: DemoSettings = DemoSettings()) {
    var shown by remember { mutableStateOf(false) }
    var result by remember { mutableStateOf("未选择") }
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(WDSpacing.s3),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        WDButton(text = "打开操作表", onClick = { shown = true })
        DemoCaption(text = "结果：" + result)
    }
    WDActionSheet(
        presented = shown,
        onDismissRequest = { shown = false },
        items = listOf(
            WDActionSheetItem(WDActionSheetItem.ID("share"), "分享", icon = WDIconName.Share),
            WDActionSheetItem(WDActionSheetItem.ID("delete"), "删除", WDActionSheetItemRole.Destructive, WDIconName.Delete),
            WDActionSheetItem(WDActionSheetItem.ID("cancel"), "取消", WDActionSheetItemRole.Cancel),
        ),
        onSelect = { result = it.value; shown = false },
        title = "任务操作",
        message = "选择要执行的操作。",
        onCancel = { shown = false },
    )
}

@Composable
public fun DemoBottomSheetPreview(modifier: Modifier = Modifier, settings: DemoSettings = DemoSettings()) {
    var shown by remember { mutableStateOf(false) }
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(WDSpacing.s3),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        WDButton(text = "打开底部面板", onClick = { shown = true })
        DemoCaption(text = "把手可拖拽/点击切换档位；下滑或点遮罩关闭。")
    }
    WDBottomSheet(
        presented = shown,
        onDismissRequest = { shown = false },
        content = {
            Column(verticalArrangement = Arrangement.spacedBy(WDSpacing.s4)) {
                BasicText(
                    text = "整理储物间",
                    style = WDType.headline.toTextStyle().copy(color = WDTheme.colors.textPrimary),
                )
                DemoBody(text = "面板内部为可滚动内容，关闭按钮位置保持不变。")
            }
        },
        title = "任务详情",
        closeButtonAccessibilityLabel = "关闭任务详情",
        onCloseButtonTap = { shown = false },
        footer = { WDButton(text = "完成", onClick = { shown = false }) },
    )
}

@Composable
public fun DemoToastPreview(modifier: Modifier = Modifier, settings: DemoSettings = DemoSettings()) {
    var actionShown by remember { mutableStateOf(false) }
    var plainShown by remember { mutableStateOf(false) }
    var variantIndex by remember { mutableIntStateOf(0) }
    val variants = WDToastVariant.entries
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(WDSpacing.s3)) {
        WDButton(text = "显示 Toast", onClick = { actionShown = true })
        WDButton(text = "自动消失提示", onClick = { plainShown = true }, variant = WDButtonVariant.Tonal)
        Row(horizontalArrangement = Arrangement.spacedBy(WDSpacing.s2)) {
            variants.forEachIndexed { index, variant ->
                WDButton(
                    text = variant.name,
                    onClick = { variantIndex = index },
                    variant = if (index == variantIndex) WDButtonVariant.Tonal else WDButtonVariant.Plain,
                    size = WDButtonSize.Sm,
                )
            }
        }
        DemoCaption(text = "当前变体：" + variants[variantIndex].name)
    }
    WDToast(
        presented = actionShown,
        message = "任务已保存",
        variant = variants[variantIndex],
        action = WDToastAction("撤销") { actionShown = false },
        onDismiss = { actionShown = false },
    )
    WDToast(
        presented = plainShown,
        message = "已同步到家庭",
        variant = WDToastVariant.Neutral,
        onDismiss = { plainShown = false },
    )
}

@Composable
public fun DemoPullRefreshPreview(modifier: Modifier = Modifier, settings: DemoSettings = DemoSettings()) {
    var refreshing by remember { mutableStateOf(false) }
    var count by remember { mutableIntStateOf(0) }
    var rows by remember { mutableStateOf((1..8).toList()) }
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(WDSpacing.s2)) {
        LazyColumn(
            modifier = Modifier
                .fillMaxWidth()
                .height(WDSize.rowHeightComfortable * 3)
                .background(WDTheme.colors.surfaceCard, RoundedCornerShape(WDRadius.md))
                .wdPullRefresh(refreshing = refreshing) {
                    refreshing = true
                    count++
                    rows = rows.shuffled()
                    refreshing = false
                },
        ) {
            items(rows) { row ->
                DemoBody(text = "第 " + row + " 条动态", modifier = Modifier.padding(WDSpacing.s3))
            }
        }
        DemoCaption(text = if (refreshing) "刷新中" else "下拉可刷新 · 已刷新 " + count + " 次")
    }
}

@Composable
public fun DemoNavigationBarPreview(modifier: Modifier = Modifier, settings: DemoSettings = DemoSettings()) {
    val modes = WDNavigationBarMode.entries
    val styles = WDNavigationBarStyle.entries
    val mode = modes[demoOrdinal(settings, DemoSettingKeys.NavMode, WDNavigationBarMode.Standard.ordinal, modes.lastIndex)]
    val style = styles[demoOrdinal(settings, DemoSettingKeys.NavStyle, WDNavigationBarStyle.Transparent.ordinal, styles.lastIndex)]
    var backCount by remember { mutableIntStateOf(0) }
    var editCount by remember { mutableIntStateOf(0) }
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(WDSpacing.s2)) {
        WDNavigationBar(
            title = "家庭",
            mode = mode,
            style = style,
            backAccessibilityLabel = "返回家庭列表",
            onBack = { backCount++ },
            actions = listOf(
                WDNavigationBarAction("edit", WDIconName.Edit, "编辑") { editCount++ },
            ),
        )
        DemoCaption(text = "返回 " + backCount + " 次 · 编辑 " + editCount + " 次")
    }
}

@Composable
public fun DemoTabBarPreview(modifier: Modifier = Modifier, settings: DemoSettings = DemoSettings()) {
    val badge = settings.flag(DemoSettingKeys.TabBadge)
    var selection by remember { mutableStateOf("today") }
    val items = listOf(
        WDTabBarItem("today", WDIconName.Home, "今天"),
        WDTabBarItem("tasks", WDIconName.Todo, "任务", if (badge) WDBadgeValue.count(3) else null),
        WDTabBarItem("family", WDIconName.Members, "家庭"),
    )
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(WDSpacing.s2)) {
        WDTabBar(items = items, selection = selection, onSelectionChange = { selection = it })
        DemoCaption(text = "当前：" + selection)
    }
}

@Composable
public fun DemoToolbarPreview(modifier: Modifier = Modifier, settings: DemoSettings = DemoSettings()) {
    val overflow = settings.flag(DemoSettingKeys.ToolbarOverflow)
    val count = if (overflow) 9 else 4
    var selected by remember { mutableStateOf(false) }
    var last by remember { mutableStateOf("未操作") }
    val items = (1..count).map { index ->
        WDToolbarItem(
            id = index.toString(),
            icon = when (index % 3) { 1 -> WDIconName.Undo; 2 -> WDIconName.Redo; else -> WDIconName.Edit },
            accessibilityLabel = "工具 " + index,
            isSelected = index == 3 && selected,
            isEnabled = index != count,
            action = { if (index == 3) selected = !selected; last = "工具 " + index },
        )
    }
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(WDSpacing.s2)) {
        WDToolbar(
            items = items,
            accessibilityLabel = "编辑工具",
            overflowAccessibilityLabel = if (overflow) "更多工具" else null,
            showsTooltips = true,
        )
        DemoCaption(text = "最近：" + last)
    }
}

@Composable
public fun DemoFabPreview(modifier: Modifier = Modifier, settings: DemoSettings = DemoSettings()) {
    val sizes = WDFABSize.entries
    val shapes = WDFABShape.entries
    val size = sizes[demoOrdinal(settings, DemoSettingKeys.FabSize, WDFABSize.Standard.ordinal, sizes.lastIndex)]
    val shape = shapes[demoOrdinal(settings, DemoSettingKeys.FabShape, WDFABShape.RoundedSquare.ordinal, shapes.lastIndex)]
    val expandable = settings.flag(DemoSettingKeys.FabExpandable)
    var taps by remember { mutableIntStateOf(0) }
    var lastAction by remember { mutableStateOf("未操作") }
    val actions = if (expandable) listOf(
        WDFABAction("task", WDIconName.Task, "任务") { lastAction = "任务" },
        WDFABAction("chore", WDIconName.Chore, "家务") { lastAction = "家务" },
    ) else emptyList()
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(WDSpacing.s3)) {
        WDFAB(
            icon = WDIconName.Add,
            accessibilityLabel = "新建任务",
            size = size,
            shape = shape,
            actions = actions,
            action = { taps++; lastAction = "新建任务" },
        )
        DemoCaption(text = "主按钮 " + taps + " 次 · " + lastAction)
    }
}
