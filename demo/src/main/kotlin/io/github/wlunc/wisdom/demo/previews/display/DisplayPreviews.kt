package io.github.wlunc.wisdom.demo.previews.display

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import io.github.wlunc.wisdom.components.primitives.WDAvatar.WDAvatar
import io.github.wlunc.wisdom.components.primitives.WDAvatar.WDAvatarSize
import io.github.wlunc.wisdom.components.primitives.WDAvatar.WDAvatarValue
import io.github.wlunc.wisdom.components.primitives.WDAvatarStack.WDAvatarStack
import io.github.wlunc.wisdom.components.primitives.WDAvatarStack.WDAvatarStackItem
import io.github.wlunc.wisdom.components.primitives.WDAvatarStack.WDAvatarStackSize
import io.github.wlunc.wisdom.components.primitives.WDBadge.WDBadge
import io.github.wlunc.wisdom.components.primitives.WDBadge.WDBadgeValue
import io.github.wlunc.wisdom.components.primitives.WDBadge.WDBadgeVariant
import io.github.wlunc.wisdom.components.primitives.WDBanner.WDBanner
import io.github.wlunc.wisdom.components.primitives.WDBanner.WDBannerAction
import io.github.wlunc.wisdom.components.primitives.WDBanner.WDBannerVariant
import io.github.wlunc.wisdom.components.primitives.WDCard.WDCard
import io.github.wlunc.wisdom.components.primitives.WDCard.WDCardStyle
import io.github.wlunc.wisdom.components.primitives.WDCheckbox.WDCheckbox
import io.github.wlunc.wisdom.components.primitives.WDChip.WDChip
import io.github.wlunc.wisdom.components.primitives.WDChip.WDChipSize
import io.github.wlunc.wisdom.components.primitives.WDDivider.WDDivider
import io.github.wlunc.wisdom.components.primitives.WDEmptyState.WDEmptyState
import io.github.wlunc.wisdom.components.primitives.WDEmptyState.WDEmptyStateAction
import io.github.wlunc.wisdom.components.primitives.WDIcon
import io.github.wlunc.wisdom.components.primitives.WDListRow.WDListRow
import io.github.wlunc.wisdom.components.primitives.WDProgressBar.WDProgressBar
import io.github.wlunc.wisdom.components.primitives.WDProgressRing.WDProgressRing
import io.github.wlunc.wisdom.components.primitives.WDProgressRing.WDProgressRingSize
import io.github.wlunc.wisdom.components.primitives.WDSkeleton.WDSkeleton
import io.github.wlunc.wisdom.components.primitives.WDSkeleton.WDSkeletonVariant
import io.github.wlunc.wisdom.demo.catalog.DemoSettings
import io.github.wlunc.wisdom.foundation.generated.WDIconName
import io.github.wlunc.wisdom.foundation.generated.WDSize
import io.github.wlunc.wisdom.foundation.generated.WDSpacing
import io.github.wlunc.wisdom.foundation.generated.WDType
import io.github.wlunc.wisdom.foundation.icons.WDIconSize
import io.github.wlunc.wisdom.foundation.theme.WDTheme
import io.github.wlunc.wisdom.foundation.typography.toTextStyle

private fun demoEnumOrdinal(settings: DemoSettings, key: String, size: Int): Int {
    if (size <= 0) return 0
    val raw = settings.enums[key] ?: return 0
    return raw.coerceIn(0, size - 1)
}

@Composable
private fun DemoActionText(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    emphasized: Boolean = false,
) {
    BasicText(
        text = text,
        modifier = modifier.clickable(onClickLabel = text, onClick = onClick),
        style = WDType.caption1.toTextStyle().copy(
            color = if (emphasized) WDTheme.colors.textBrand else WDTheme.colors.textSecondary,
        ),
    )
}

@Composable
private fun DemoCaption(text: String, modifier: Modifier = Modifier) {
    BasicText(
        text = text,
        modifier = modifier,
        style = WDType.caption1.toTextStyle().copy(color = WDTheme.colors.textSecondary),
    )
}

@Composable
fun DemoListRowPreview(modifier: Modifier = Modifier, settings: DemoSettings = DemoSettings()) {
    val leadingValues = listOf("无", "图标", "头像", "勾选", "选择")
    val trailingValues = listOf("无", "文字", "徽标", "头像", "展开")
    var selected by remember { mutableStateOf(false) }
    var checked by remember { mutableStateOf(false) }
    var tapCount by remember { mutableIntStateOf(0) }
    val leading = demoEnumOrdinal(settings, "listRow.leading", leadingValues.size)
    val trailing = demoEnumOrdinal(settings, "listRow.trailing", trailingValues.size)
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(WDSpacing.s3),
    ) {
        WDListRow(
            title = "整理储物间",
            subtitle = "今天 18:00 前 · 家务",
            modifier = Modifier.fillMaxWidth(),
            onClick = {
                tapCount += 1
                if (leading == 3 || leading == 4) selected = !selected
            },
            selected = selected,
            leading = when (leading) {
                1 -> { { WDIcon(WDIconName.Task, contentDescription = "家务任务", size = WDSize.iconLg) } }
                2 -> { { WDAvatar(WDAvatarValue.label("妈"), size = WDAvatarSize.Sm) } }
                3 -> { {
                    WDCheckbox(
                        checked = checked,
                        onCheckedChange = { checked = it },
                        modifier = Modifier.size(WDSize.iconLg),
                    )
                } }
                4 -> { {
                    BasicText(
                        if (selected) "已选" else "待选",
                        style = WDType.footnote.toTextStyle().copy(color = WDTheme.colors.textBrand),
                    )
                } }
                else -> null
            },
            trailing = when (trailing) {
                1 -> { {
                    BasicText(
                        "今天",
                        style = WDType.footnote.toTextStyle().copy(color = WDTheme.colors.textSecondary),
                    )
                } }
                2 -> { { WDBadge("3 件", variant = WDBadgeVariant.Schedule) } }
                3 -> { { WDAvatar(WDAvatarValue.label("李"), size = WDAvatarSize.Sm) } }
                4 -> { { WDIcon(WDIconName.Disclose, contentDescription = "查看详情", size = WDSize.iconLg) } }
                else -> null
            },
        )
        WDListRow(
            title = "静态行",
            subtitle = "没有 action：纯内容，不可点",
            modifier = Modifier.fillMaxWidth(),
            showsSeparator = false,
        )
        DemoCaption("前导：${leadingValues[leading]} · 尾部：${trailingValues[trailing]} · 轻触 $tapCount 次")
    }
}

@Composable
fun DemoCardPreview(modifier: Modifier = Modifier, settings: DemoSettings = DemoSettings()) {
    val styles = WDCardStyle.entries.toTypedArray()
    val style = styles[demoEnumOrdinal(settings, "card.style", styles.size)]
    var actionCount by remember { mutableIntStateOf(0) }
    WDCard(
        style = style,
        modifier = modifier.fillMaxWidth(),
        action = { actionCount += 1 },
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(WDSpacing.s3)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                BasicText(
                    "本周家务",
                    style = WDType.headline.toTextStyle().copy(color = WDTheme.colors.textPrimary),
                    modifier = Modifier.weight(1f),
                )
                WDBadge("进行中", variant = WDBadgeVariant.Shared)
            }
            BasicText(
                "已完成 3 项，共 5 项 · 卡片轻触 $actionCount 次",
                style = WDType.footnote.toTextStyle().copy(color = WDTheme.colors.textSecondary),
            )
            WDDivider()
            Row(verticalAlignment = Alignment.CenterVertically) {
                WDIcon(WDIconName.Task, contentDescription = "家务任务", size = WDSize.iconLg)
                Column(modifier = Modifier.padding(start = WDSpacing.s3).weight(1f)) {
                    BasicText(
                        "整理储物间",
                        style = WDType.subheadline.toTextStyle().copy(color = WDTheme.colors.textPrimary),
                    )
                    BasicText(
                        "今天 18:00 前",
                        style = WDType.caption1.toTextStyle().copy(color = WDTheme.colors.textSecondary),
                    )
                }
                BasicText(
                    "3 件",
                    style = WDType.footnote.toTextStyle().copy(color = WDTheme.colors.textSecondary),
                )
            }
        }
    }
}

@Composable
fun DemoBadgePreview(modifier: Modifier = Modifier, settings: DemoSettings = DemoSettings()) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(WDSpacing.s3),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        WDBadge("进行中", variant = WDBadgeVariant.Shared)
        WDBadge("已完成", variant = WDBadgeVariant.Success)
        WDBadge("已逾期", variant = WDBadgeVariant.Danger)
        WDBadge("3 件", value = WDBadgeValue.count(3))
        WDBadge("提示", value = WDBadgeValue.Dot)
    }
}

@Composable
fun DemoAvatarPreview(modifier: Modifier = Modifier, settings: DemoSettings = DemoSettings()) {
    var online by remember { mutableStateOf(true) }
    var disabled by remember { mutableStateOf(false) }
    Column(modifier = modifier.fillMaxWidth()) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(WDSpacing.s5),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            WDAvatar(WDAvatarValue.icon(WDIconName.Profile), size = WDAvatarSize.Md)
            WDAvatar(WDAvatarValue.label("妈"), size = WDAvatarSize.Lg, isOnline = online, isDisabled = disabled)
            WDAvatar(WDAvatarValue.label("阿杰"), size = WDAvatarSize.Xl)
        }
        DemoActionText(
            "点我切换在线/离线与禁用态",
            onClick = { online = !online; disabled = !disabled },
            modifier = Modifier.padding(top = WDSpacing.s3),
        )
    }
}

@Composable
fun DemoIconPreview(modifier: Modifier = Modifier, settings: DemoSettings = DemoSettings()) {
    val names = WDIconName.entries.toTypedArray()
    val sizes = WDIconSize.entries.toTypedArray()
    val name = names[demoEnumOrdinal(settings, "icon.name", names.size)]
    val size = sizes[demoEnumOrdinal(settings, "icon.size", sizes.size)]
    val tokenSize = when (size) {
        WDIconSize.Sm -> WDSize.iconSm
        WDIconSize.Md -> WDSize.iconMd
        WDIconSize.Lg -> WDSize.iconLg
        WDIconSize.Xl -> WDSize.iconXl
    }
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(WDSpacing.s3),
    ) {
        WDIcon(
            icon = name,
            contentDescription = "示例图标：${name.id}",
            size = tokenSize,
            tint = WDTheme.colors.textBrand,
        )
        DemoCaption("${name.id} · $size")
    }
}

@Composable
fun DemoProgressBarPreview(modifier: Modifier = Modifier, settings: DemoSettings = DemoSettings()) {
    var value by remember { mutableFloatStateOf(0.45f) }
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(WDSpacing.s5),
    ) {
        WDProgressBar(value = value, label = "上传进度", valueText = "${(value * 100).toInt()}%")
        WDProgressBar(value = null, segments = 5, completed = 3, label = "家务完成度")
        WDProgressBar(value = null, label = "加载中")
        WDProgressBar(value = 1f, label = "整理储物间", valueText = "100%")
        WDProgressBar(value = 0.6f, label = "禁用态示例")
        Row(horizontalArrangement = Arrangement.spacedBy(WDSpacing.s4)) {
            DemoActionText("调低进度", onClick = { value = (value - 0.15f).coerceIn(0f, 1f) }, emphasized = true)
            DemoActionText("调高进度", onClick = { value = (value + 0.15f).coerceIn(0f, 1f) }, emphasized = true)
        }
    }
}

@Composable
fun DemoProgressRingPreview(modifier: Modifier = Modifier, settings: DemoSettings = DemoSettings()) {
    var value by remember { mutableFloatStateOf(0.6f) }
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(WDSpacing.s5),
    ) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(WDSpacing.s6),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            WDProgressRing(value = value, label = "本周家务", valueText = "${(value * 100).toInt()}%")
            WDProgressRing(
                value = 0.45f,
                size = WDProgressRingSize.Compact,
                label = "紧凑",
                valueText = "45%",
            )
            WDProgressRing(value = 1f, label = "完成")
        }
        DemoActionText(
            "点击切换进度",
            onClick = { value = if (value >= 1f) 0.2f else (value + 0.2f).coerceAtMost(1f) },
            emphasized = true,
        )
    }
}

@Composable
fun DemoBannerPreview(modifier: Modifier = Modifier, settings: DemoSettings = DemoSettings()) {
    var visible by remember { mutableStateOf(true) }
    var infoVisible by remember { mutableStateOf(true) }
    var actionCount by remember { mutableIntStateOf(0) }
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(WDSpacing.s4),
    ) {
        if (visible) {
            WDBanner(
                visible = true,
                message = "已同步到家庭空间（点操作 $actionCount 次）",
                variant = WDBannerVariant.Info,
                action = WDBannerAction("查看") { actionCount += 1 },
            )
            DemoActionText("隐藏信息提示", onClick = { visible = false })
        } else {
            DemoActionText("重新显示信息提示", onClick = { visible = true }, emphasized = true)
        }
        WDBanner(visible = infoVisible, message = "试用期还剩 3 天", variant = WDBannerVariant.Warning)
        WDBanner(visible = true, message = "网络不可用，改动已暂存本地", variant = WDBannerVariant.Danger)
        DemoActionText(
            if (infoVisible) "隐藏警告提示" else "显示警告提示",
            onClick = { infoVisible = !infoVisible },
        )
    }
}

@Composable
fun DemoEmptyStatePreview(modifier: Modifier = Modifier, settings: DemoSettings = DemoSettings()) {
    var created by remember { mutableIntStateOf(0) }
    WDEmptyState(
        title = "还没有任务",
        modifier = modifier.fillMaxWidth(),
        icon = WDIconName.Task,
        message = "新建第一个任务，把要做的事记下来。（已新建 $created 次）",
        action = WDEmptyStateAction("新建第一个任务") { created += 1 },
    )
}

@Composable
fun DemoSkeletonPreview(modifier: Modifier = Modifier, settings: DemoSettings = DemoSettings()) {
    var variant by remember { mutableIntStateOf(0) }
    val variants = WDSkeletonVariant.entries.toTypedArray()
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(WDSpacing.s5),
    ) {
        WDSkeleton(variant = variants[variant], accessibilityLabel = "加载中")
        Row(horizontalArrangement = Arrangement.spacedBy(WDSpacing.s4)) {
            variants.forEachIndexed { index, item ->
                DemoActionText(
                    when (item) {
                        WDSkeletonVariant.Text -> "文本骨架"
                        WDSkeletonVariant.List -> "列表骨架"
                        WDSkeletonVariant.Card -> "卡片骨架"
                    },
                    onClick = { variant = index },
                    emphasized = variant == index,
                )
            }
        }
    }
}

@Composable
fun DemoChipPreview(modifier: Modifier = Modifier, settings: DemoSettings = DemoSettings()) {
    val sizes = WDChipSize.entries.toTypedArray()
    val size = sizes[demoEnumOrdinal(settings, "chip.size", sizes.size)]
    var selected by remember { mutableStateOf(true) }
    var deleted by remember { mutableStateOf(false) }
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(WDSpacing.s3),
    ) {
        Row(horizontalArrangement = Arrangement.spacedBy(WDSpacing.s3)) {
            WDChip("全家共享", size = size)
            WDChip("家务", leadingIcon = WDIconName.Task, size = size)
            WDChip("已完成", selected = selected, onSelectedChange = { selected = it }, size = size)
        }
        Row(horizontalArrangement = Arrangement.spacedBy(WDSpacing.s3)) {
            if (!deleted) {
                WDChip(
                    "妈妈",
                    size = size,
                    deleteAccessibilityLabel = "移除筛选：妈妈",
                    onDelete = { deleted = true },
                )
            } else {
                DemoActionText("已删除：妈妈（点我恢复）", onClick = { deleted = false }, emphasized = true)
            }
        }
        DemoCaption("size = $size · 选中 = $selected · 可删除项 = ${!deleted}")
    }
}

@Composable
fun DemoAvatarStackPreview(modifier: Modifier = Modifier, settings: DemoSettings = DemoSettings()) {
    val sizes = WDAvatarStackSize.entries.toTypedArray()
    val size = sizes[demoEnumOrdinal(settings, "avatarStack.size", sizes.size)]
    var count by remember { mutableIntStateOf(6) }
    val labels = listOf("我", "妈", "爸", "妹", "甲", "乙")
    val items = labels.take(count).mapIndexed { index, label ->
        WDAvatarStackItem(id = "member-$index", avatar = WDAvatarValue.label(label))
    }
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(WDSpacing.s4),
    ) {
        WDAvatarStack(items = items, accessibilityLabel = "家庭成员 $count 人", size = size)
        DemoActionText(
            "成员：$count（点我切换 2/6）",
            onClick = { count = if (count == 6) 2 else 6 },
            emphasized = true,
        )
    }
}
