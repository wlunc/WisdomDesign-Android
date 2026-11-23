package io.github.wlunc.wisdom.components.composites.WDAssigneePicker

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.style.TextOverflow
import io.github.wlunc.wisdom.components.primitives.WDAvatar.WDAvatar
import io.github.wlunc.wisdom.components.primitives.WDAvatar.WDAvatarSize
import io.github.wlunc.wisdom.foundation.accessibility.rememberWDHaptics
import io.github.wlunc.wisdom.foundation.generated.WDIconName
import io.github.wlunc.wisdom.foundation.generated.WDState
import io.github.wlunc.wisdom.foundation.generated.WDSize
import io.github.wlunc.wisdom.foundation.generated.WDSpacing
import io.github.wlunc.wisdom.foundation.generated.WDType
import io.github.wlunc.wisdom.foundation.icons.WDIconSize
import io.github.wlunc.wisdom.foundation.icons.rememberWDIconResolve
import io.github.wlunc.wisdom.foundation.layout.wdTouchTarget
import io.github.wlunc.wisdom.foundation.theme.WDTheme
import io.github.wlunc.wisdom.foundation.theme.rememberWDMotionScale
import io.github.wlunc.wisdom.foundation.typography.toTextStyle

/** 单选（默认）：null = 未指派/未选；点已选项不回调。 */
@Composable
public fun WDAssigneePicker(
    selection: String?,
    onSelectionChange: (String?) -> Unit,
    label: String,
    items: List<WDAssigneePickerItem>,
    modifier: Modifier = Modifier,
    unassigned: WDAssigneePickerUnassigned? = null,
    size: WDAssigneePickerSize = WDAssigneePickerSize.Standard,
    positionText: ((Int, Int) -> String?)? = null,
    onOverflowTap: (() -> Unit)? = null,
    overflowAccessibilityLabel: String? = null,
) {
    val entries = remember(items, unassigned) {
        buildList<WDAssigneePickerEntry> {
            if (unassigned != null) add(WDAssigneePickerEntry.Unassigned(unassigned))
            items.forEach { add(WDAssigneePickerEntry.Assignee(it)) }
        }
    }
    val selectedIndex = entries.indexOfFirst { entry ->
        entry is WDAssigneePickerEntry.Assignee && entry.item.id == selection
    }.takeIf { it >= 0 }
    WDAssigneePickerBody(
        entries = entries,
        label = label,
        modifier = modifier,
        size = size,
        positionText = positionText,
        onOverflowTap = onOverflowTap,
        overflowAccessibilityLabel = overflowAccessibilityLabel,
        selectedIndex = selectedIndex,
        singleSelectionId = selection,
        isSingleMode = true,
        multiSelection = null,
        onSingleClick = { id ->
            val shouldSelect = WDAssigneePickerSelection.shouldSelectSingle(selection, id)
            if (shouldSelect) onSelectionChange(id)
            shouldSelect
        },
        onClearClick = { onSelectionChange(null) },
        onMultiClick = null,
    )
}

/** 多选：点已选项移除，点未选项加入；无「未指派」项。 */
@Composable
public fun WDAssigneePicker(
    selection: Set<String>,
    onSelectionChange: (Set<String>) -> Unit,
    label: String,
    items: List<WDAssigneePickerItem>,
    modifier: Modifier = Modifier,
    size: WDAssigneePickerSize = WDAssigneePickerSize.Standard,
    positionText: ((Int, Int) -> String?)? = null,
    onOverflowTap: (() -> Unit)? = null,
    overflowAccessibilityLabel: String? = null,
) {
    val itemsState = remember(items) { items }
    val entries = remember(itemsState) { itemsState.map(WDAssigneePickerEntry::Assignee) }
    val selectedIndex = itemsState.indexOfFirst { it.id in selection }.takeIf { it >= 0 }
    WDAssigneePickerBody(
        entries = entries,
        label = label,
        modifier = modifier,
        size = size,
        positionText = positionText,
        onOverflowTap = onOverflowTap,
        overflowAccessibilityLabel = overflowAccessibilityLabel,
        selectedIndex = selectedIndex,
        singleSelectionId = null,
        isSingleMode = false,
        multiSelection = selection,
        onSingleClick = null,
        onClearClick = null,
        onMultiClick = { id ->
            onSelectionChange(WDAssigneePickerSelection.toggledMulti(selection, id))
            true
        },
    )
}

/** LazyRow 渐进滚动到选中窗口；具体动画由 LazyListState 的 animateScrollToItem 完成（reduceMotion 分支走 scrollToItem）。 */
private suspend fun animateLazyScrollToSelection(state: LazyListState, index: Int) {
    state.animateScrollToItem(index)
}


private sealed interface WDAssigneePickerEntry {
    data class Assignee(val item: WDAssigneePickerItem) : WDAssigneePickerEntry
    data class Unassigned(val value: WDAssigneePickerUnassigned) : WDAssigneePickerEntry
}

@Composable
private fun WDAssigneePickerBody(
    entries: List<WDAssigneePickerEntry>,
    label: String,
    modifier: Modifier,
    size: WDAssigneePickerSize,
    positionText: ((Int, Int) -> String?)?,
    onOverflowTap: (() -> Unit)?,
    overflowAccessibilityLabel: String?,
    selectedIndex: Int?,
    singleSelectionId: String?,
    isSingleMode: Boolean,
    multiSelection: Set<String>?,
    onSingleClick: ((String?) -> Boolean)?,
    onClearClick: (() -> Unit)?,
    onMultiClick: ((String) -> Boolean)?,
) {
    val colors = WDTheme.colors
    val haptics = rememberWDHaptics()
    val motionScale = rememberWDMotionScale()
    val windowStart = WDAssigneePickerGeometry.initialWindowStart(selectedIndex, entries.size)
    val listState = rememberLazyListState(initialFirstVisibleItemIndex = 0)
    val slotDiameter = WDAssigneePickerGeometry.slotDiameter(size)
    val avatarDiameter = WDAssigneePickerGeometry.avatarDiameter(size)
    val ringWidth = WDAssigneePickerGeometry.ringWidth
    val unassignedIcon = rememberWDIconResolve(WDIconName.Unassigned, WDIconSize.Sm)

    LaunchedEffect(windowStart) {
        if (motionScale == 0f) {
            listState.scrollToItem(windowStart)
        } else {
            animateLazyScrollToSelection(listState, windowStart)
        }
    }

    Column(modifier = modifier) {
        BasicText(
            text = label,
            style = WDType.footnote.toTextStyle().copy(color = colors.textSecondary),
            maxLines = Int.MAX_VALUE,
        )
        LazyRow(
            state = listState,
            horizontalArrangement = Arrangement.spacedBy(WDAssigneePickerGeometry.slotSpacing),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            items(
                count = WDAssigneePickerGeometry.visibleCount(entries.size),
                key = { index -> (entries[windowStart + index] as? WDAssigneePickerEntry.Assignee)?.item?.id ?: "unassigned" },
            ) { offset ->
                val index = windowStart + offset
                when (val entry = entries[index]) {
                    is WDAssigneePickerEntry.Assignee -> WDAssigneePickerSlot(
                        item = entry.item,
                        selected = when {
                            isSingleMode -> entry.item.id == singleSelectionId
                            multiSelection != null -> entry.item.id in multiSelection
                            else -> false
                        },
                        size = size,
                        slotDiameter = slotDiameter,
                        avatarDiameter = avatarDiameter,
                        ringWidth = ringWidth,
                        stateDescription = positionText?.invoke(index, entries.size),
                        onClick = {
                            if (entry.item.isEnabled) {
                                val handled = when {
                                    onSingleClick != null -> onSingleClick(entry.item.id)
                                    onMultiClick != null -> onMultiClick(entry.item.id)
                                    else -> false
                                }
                                if (handled) haptics.toggle()
                            }
                        },
                    )
                    is WDAssigneePickerEntry.Unassigned -> WDAssigneePickerUnassignedSlot(
                        value = entry.value,
                        selected = singleSelectionId == null,
                        size = size,
                        slotDiameter = slotDiameter,
                        ringWidth = ringWidth,
                        stateDescription = positionText?.invoke(index, entries.size),
                        icon = unassignedIcon.vector,
                        iconSize = unassignedIcon.placeholderSize,
                        onClick = {
                            haptics.toggle()
                            onClearClick?.invoke()
                        },
                    )
                }
            }
            val overflow = WDAssigneePickerGeometry.overflowCount(entries.size)
            if (overflow > 0) {
                item(key = "overflow") {
                    WDAssigneePickerOverflow(
                        count = overflow,
                        slotDiameter = slotDiameter,
                        onClick = {
                            haptics.press()
                            onOverflowTap?.invoke()
                        },
                        accessibilityLabel = overflowAccessibilityLabel,
                    )
                }
            }
        }
    }
}

@Composable
private fun WDAssigneePickerSlot(
    item: WDAssigneePickerItem,
    selected: Boolean,
    size: WDAssigneePickerSize,
    slotDiameter: androidx.compose.ui.unit.Dp,
    avatarDiameter: androidx.compose.ui.unit.Dp,
    ringWidth: androidx.compose.ui.unit.Dp,
    stateDescription: String?,
    onClick: () -> Unit,
) {
    val colors = WDTheme.colors
    val role = if (item.isEnabled) Role.RadioButton else null
    val disabledAlpha = WDState.disabledAlpha / 100f
    val hint = if (item.isEnabled) stateDescription else item.unavailableReason ?: stateDescription
    Column(
        modifier = Modifier
            .then(if (item.isEnabled) Modifier.clickable(enabled = true, role = role, onClick = onClick) else Modifier)
            .semantics(mergeDescendants = true) {
                contentDescription = item.accessibilityLabel
                if (item.isEnabled) this.selected = selected
                if (hint != null) this.stateDescription = hint
            }
            .widthIn(min = WDSize.touchTargetMin)
            .wdTouchTarget(),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Box(
            modifier = Modifier
                .size(slotDiameter)
                .clip(CircleShape)
                .border(
                    width = ringWidth,
                    color = if (selected) colors.textBrand else androidx.compose.ui.graphics.Color.Transparent,
                    shape = CircleShape,
                )
                .alpha(if (item.isEnabled) 1f else disabledAlpha),
            contentAlignment = Alignment.Center,
        ) {
            WDAvatar(
                value = item.avatar,
                size = if (size == WDAssigneePickerSize.Standard) WDAvatarSize.Lg else WDAvatarSize.Md,
                isDisabled = !item.isEnabled,
                tone = io.github.wlunc.wisdom.foundation.theme.WDMemberTone.assign(item.id),
            )
        }
        if (size == WDAssigneePickerSize.Standard && item.name != null) {
            BasicText(
                text = item.name,
                modifier = Modifier.alpha(if (item.isEnabled) 1f else disabledAlpha),
                style = WDType.caption1.toTextStyle().copy(
                    color = if (selected) colors.textBrand else colors.textSecondary,
                ),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
private fun WDAssigneePickerUnassignedSlot(
    value: WDAssigneePickerUnassigned,
    selected: Boolean,
    size: WDAssigneePickerSize,
    slotDiameter: androidx.compose.ui.unit.Dp,
    ringWidth: androidx.compose.ui.unit.Dp,
    stateDescription: String?,
    icon: androidx.compose.ui.graphics.vector.ImageVector?,
    iconSize: androidx.compose.ui.unit.Dp,
    onClick: () -> Unit,
) {
    val colors = WDTheme.colors
    Column(
        modifier = Modifier
            .clickable(role = Role.RadioButton, onClick = onClick)
            .semantics(mergeDescendants = true) {
                contentDescription = value.accessibilityLabel
                this.selected = selected
                if (stateDescription != null) this.stateDescription = stateDescription
            }
            .widthIn(min = WDSize.touchTargetMin)
            .wdTouchTarget(),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Box(
            modifier = Modifier
                .size(slotDiameter)
                .clip(CircleShape)
                .border(
                    width = ringWidth,
                    color = if (selected) colors.textBrand else colors.borderHairlineStrong,
                    shape = CircleShape,
                ),
            contentAlignment = Alignment.Center,
        ) {
            if (icon != null) {
                Image(
                    imageVector = icon,
                    contentDescription = null,
                    modifier = Modifier.size(iconSize),
                    colorFilter = ColorFilter.tint(colors.textSecondary),
                    contentScale = ContentScale.Fit,
                )
            } else {
                Box(modifier = Modifier.size(iconSize))
            }
        }
        if (size == WDAssigneePickerSize.Standard) {
            BasicText(
                text = value.label,
                style = WDType.caption1.toTextStyle().copy(color = colors.textSecondary),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
private fun WDAssigneePickerOverflow(
    count: Int,
    slotDiameter: androidx.compose.ui.unit.Dp,
    onClick: () -> Unit,
    accessibilityLabel: String?,
) {
    val colors = WDTheme.colors
    Box(
        modifier = Modifier
            .size(slotDiameter)
            .clip(CircleShape)
            .background(colors.surfaceTint)
            .clickable(role = Role.Button, onClick = onClick)
            .then(
                if (accessibilityLabel != null) Modifier.semantics { contentDescription = accessibilityLabel } else Modifier,
            )
            .widthIn(min = WDSize.touchTargetMin)
            .wdTouchTarget(),
        contentAlignment = Alignment.Center,
    ) {
        BasicText(
            text = "+$count",
            style = WDType.footnote.toTextStyle().copy(color = colors.textOnSoft),
            maxLines = 1,
        )
    }
}
