package io.github.wlunc.wisdom.components.primitives.WDAvatarStack

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.IntOffset
import io.github.wlunc.wisdom.components.primitives.WDAvatar.WDAvatar
import io.github.wlunc.wisdom.foundation.generated.WDType
import io.github.wlunc.wisdom.foundation.theme.WDTheme
import io.github.wlunc.wisdom.foundation.typography.toTextStyle

/** U6 状态维度：头像栈只读，不暴露交互态入参；全序串保留以便契约断言。 */
internal enum class WDAvatarStackVisualState { Disabled, Loading, Pressed, Focused, Hover, Default }

internal fun wdAvatarStackVisualState(
    disabled: Boolean = false,
    loading: Boolean = false,
    pressed: Boolean = false,
    focused: Boolean = false,
    hovered: Boolean = false,
): WDAvatarStackVisualState = when {
    disabled -> WDAvatarStackVisualState.Disabled
    loading -> WDAvatarStackVisualState.Loading
    pressed -> WDAvatarStackVisualState.Pressed
    focused -> WDAvatarStackVisualState.Focused
    hovered -> WDAvatarStackVisualState.Hover
    else -> WDAvatarStackVisualState.Default
}

/**
 * 契约主签名（t2 冻结 §2.6）：无受控值；accessibilityLabel 必填（整叠只读一次的完整句，L-B）。
 * 实现约束：max 4 + “+n”、重叠 30%、sm 28 / md 32。
 */
@Composable
public fun WDAvatarStack(
    items: List<WDAvatarStackItem>,
    accessibilityLabel: String,
    modifier: Modifier = Modifier,
    size: WDAvatarStackSize = WDAvatarStackSize.Md,
) {
    val diameter = WDAvatarStackGeometry.diameter(size)
    val visible = WDAvatarStackGeometry.visibleCount(items.size)
    val overflow = WDAvatarStackGeometry.overflowCount(items.size)
    val stepPx = WDAvatarStackGeometry.stepPx(size)

    Box(
        modifier = modifier
            .size(
                WDAvatarStackGeometry.totalWidth(size, items.size),
                diameter,
            )
            .semantics { contentDescription = accessibilityLabel },
        contentAlignment = Alignment.CenterStart,
    ) {
        items.take(visible).forEachIndexed { index, item ->
            Box(
                modifier = Modifier
                    .offset { IntOffset(x = (stepPx * index).toInt(), y = 0) }
                    .size(diameter)
                    .clearAndSetSemantics {},
            ) {
                WDAvatar(value = item.avatar, size = io.github.wlunc.wisdom.components.primitives.WDAvatar.WDAvatarSize.Md)
            }
        }
        if (overflow > 0) {
            Box(
                modifier = Modifier
                    .offset { IntOffset(x = (stepPx * visible).toInt(), y = 0) }
                    .size(diameter)
                    .clearAndSetSemantics {},
                contentAlignment = Alignment.Center,
            ) {
                BasicText(
                    text = "+$overflow",
                    style = WDType.footnote.toTextStyle().copy(color = WDTheme.colors.textOnSoft),
                )
            }
        }
    }
}
