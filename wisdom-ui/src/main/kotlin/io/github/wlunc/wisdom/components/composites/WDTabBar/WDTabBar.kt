package io.github.wlunc.wisdom.components.composites.WDTabBar

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Dp
import io.github.wlunc.wisdom.components.primitives.WDBadge.WDBadgeValue
import io.github.wlunc.wisdom.foundation.accessibility.rememberWDHaptics
import io.github.wlunc.wisdom.foundation.generated.WDColors
import io.github.wlunc.wisdom.foundation.generated.WDComponent
import io.github.wlunc.wisdom.foundation.generated.WDIconName
import io.github.wlunc.wisdom.foundation.generated.WDMotion
import io.github.wlunc.wisdom.foundation.generated.WDRadius
import io.github.wlunc.wisdom.foundation.generated.WDSize
import io.github.wlunc.wisdom.foundation.generated.WDSpacing
import io.github.wlunc.wisdom.foundation.generated.WDState
import io.github.wlunc.wisdom.foundation.generated.WDType
import io.github.wlunc.wisdom.foundation.icons.WDIconSize
import io.github.wlunc.wisdom.foundation.icons.rememberWDIconResolve
import io.github.wlunc.wisdom.foundation.layout.LocalLayoutMetrics
import io.github.wlunc.wisdom.foundation.layout.WDLayoutMetrics
import io.github.wlunc.wisdom.foundation.layout.WDTabBarLayout
import io.github.wlunc.wisdom.foundation.layout.wdTouchTarget
import io.github.wlunc.wisdom.foundation.theme.WDTheme
import io.github.wlunc.wisdom.foundation.theme.rememberWDMotionScale
import io.github.wlunc.wisdom.foundation.typography.toTextStyle
import kotlin.math.roundToInt

public data class WDTabBarItem(
    public val id: String,
    public val icon: WDIconName,
    public val label: String,
    public val badge: WDBadgeValue? = null,
)

/**
 * Tab 栏附属动作位值类型（N1 / 2026-11-29 裁决 D-2）。
 *
 * 它是值、不是组件：不设独立 composite、不另设契约 YAML、不进组件基线，
 * 只经 [WDTabBar] 的新增重载进入 API（旧签名一字不改）。
 * - [icon] 必填；语义是创建 / 记录 / 捕捉类动作，不与栏内任何 Tab 图标重复。
 * - [label] 必填（读屏标签由调用方给，库内零文案）；动作位无可见文字。
 * - [slotIndex] = 动作位左侧的 Tab 数（0..n）；null 取 floor(n/2)；越界由组件夹取到 0..n。
 * - [isEnabled] 禁用通道，缺省 true；禁用不隐藏（保留在无障碍树、不可激活、不触觉）。
 * - [action] 单一动作；不得改变 selection、不得切页或重置导航栈。
 */
@Immutable
public data class WDTabBarAccessory(
    public val icon: WDIconName,
    public val label: String,
    public val slotIndex: Int? = null,
    public val isEnabled: Boolean = true,
    public val action: () -> Unit,
)

internal object WDTabBarGeometry {
    internal fun uniqueIds(items: List<WDTabBarItem>): Boolean = items.map { it.id }.toSet().size == items.size
    internal fun shouldCallback(id: String, selection: String): Boolean = id != selection

    /** 缺省槽位 = floor(n/2). 4 Tab 时动作位中心与内容区中心重合 (文档 15 6.2). */
    internal fun defaultAccessorySlot(itemCount: Int): Int = itemCount / 2

    /** slotIndex 的有效域 0..n. null 走缺省, 越界夹取 (不崩溃, 不产生重复动作位). */
    internal fun accessorySlot(slotIndex: Int?, itemCount: Int): Int =
        (slotIndex ?: defaultAccessorySlot(itemCount)).coerceIn(0, itemCount)

    /**
     * 单个 Tab 宽 = (内容宽 - 动作位列宽) / n (文档 15 7.2).
     * 未配置动作位时 accessoryWidth = 0，退化为内容宽 / n（旧路径几何不变）。
     */
    internal fun tabWidth(contentWidth: Float, accessoryWidth: Float, itemCount: Int): Float =
        if (itemCount <= 0) 0f else ((contentWidth - accessoryWidth) / itemCount).coerceAtLeast(0f)

    /** 动作位左边界 = slotIndex x 单个 Tab 宽 (叠加定位的落位起点). */
    internal fun accessoryOffset(slotIndex: Int, tabWidth: Float): Float = slotIndex * tabWidth

    /** 动作位视觉圆直径 44 (size.control.md, 两端一致). */
    internal fun accessoryVisualSize(): Dp = WDSize.controlMd

    /** 动作位列宽 / 热区宽 48 (size.touch-target-min, 本端触控下限). */
    internal fun accessoryColumnWidth(): Dp = WDSize.touchTargetMin

    /** P3 横版：Tab 栏形态由 metrics 决定（MVP 只有底部等宽一档，不因方向/宽档转侧轨）。 */
    internal fun resolvedLayout(metrics: WDLayoutMetrics): WDTabBarLayout = metrics.tabBarLayout

    /**
     * 底部安全区：系统 navigationBars 与 metrics.safeAreaBottom 取较大值，**只承担一次**
     * （F 键 `insets.strategy.*`：不叠加）。
     */
    internal fun bottomInset(systemBottom: Dp, metrics: WDLayoutMetrics): Dp =
        maxOf(systemBottom, metrics.safeAreaBottom)
}

/**
 * 品牌实底上的图标色：浅色端 text.brand 深、取 text.on-dark（白）；
 * 深色端 text.brand 浅、取 text.on-light-primary（深墨）。
 * 库内没有 appearance 入口（组件不得读 isSystemInDarkTheme），所以按对比度择高者，
 * 两端实测比例见单测（浅 4.86:1 / 深 8.94:1，均过图形 3:1 与文字 4.5:1）。
 */
internal object WDTabBarAccessoryTone {
    private const val CONTRAST_DIVISOR_OFFSET = 0.05f

    internal fun contrastRatio(a: Color, b: Color): Float {
        val la = a.luminance()
        val lb = b.luminance()
        return (maxOf(la, lb) + CONTRAST_DIVISOR_OFFSET) / (minOf(la, lb) + CONTRAST_DIVISOR_OFFSET)
    }

    internal fun iconOnBrand(colors: WDColors): Color =
        if (contrastRatio(colors.textBrand, colors.textOnLightPrimary) >
            contrastRatio(colors.textBrand, colors.textOnDark)
        ) {
            colors.textOnLightPrimary
        } else {
            colors.textOnDark
        }
}

/**
 * 顶层导航栏.签名 = M5-SIGNATURE-FREEZE 2.14.
 *
 * 旧签名保持不变 (A2: 不给既有 public 函数追加默认参数. @Composable 的默认值走 changed/default mask,
 * 旧方法的 JVM 描述符逐字节不动). 需要栏内附属动作位时改用带 accessory 的重载.
 */
@Composable
public fun WDTabBar(
    items: List<WDTabBarItem>,
    selection: String,
    onSelectionChange: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    check(WDTabBarGeometry.uniqueIds(items)) { "WDTabBar item ids must be unique" }
    // P3 横版：只读 metrics 的形态与底部安全区，组件不自行判断方向/宽档。
    val metrics = LocalLayoutMetrics.current
    val layout = WDTabBarGeometry.resolvedLayout(metrics)
    val bottomInset = WDTabBarGeometry.bottomInset(
        systemBottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding(),
        metrics = metrics,
    )
    val colors = WDTheme.colors
    Row(
        modifier = modifier.wdTabBarSurface(colors, layout, bottomInset),
        horizontalArrangement = Arrangement.SpaceEvenly,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        items.forEach { item ->
            WDTabBarCell(
                item = item,
                selected = item.id == selection,
                onClick = {
                    if (WDTabBarGeometry.shouldCallback(item.id, selection)) onSelectionChange(item.id)
                },
                modifier = Modifier.weight(1f),
            )
        }
    }
}

/**
 * 顶层导航栏 + 栏内附属动作位（A2 新增重载，文档 15 6/7/11）。
 *
 * 布局：Tab 仍是单行、在剩余宽度里等分（(内容宽 - 48) / n），动作位是固定 48 列、
 * 叠加定位到 slotIndex 指定的间隔上（不压缩胶囊、不改栏高、不把 Tab 拆成左右两组）。
 * 语义：动作位是 Role.Button + contentDescription，不是 Tab（不挂 selected、不进 Tab 计数）；
 * 树序 = Tab 各项 -> 动作位，读屏顺序随之；禁用走可点击禁用语义（保留在树里、不可激活）。
 */
@Composable
public fun WDTabBar(
    items: List<WDTabBarItem>,
    selection: String,
    onSelectionChange: (String) -> Unit,
    accessory: WDTabBarAccessory,
    modifier: Modifier = Modifier,
) {
    check(WDTabBarGeometry.uniqueIds(items)) { "WDTabBar item ids must be unique" }
    val metrics = LocalLayoutMetrics.current
    val layout = WDTabBarGeometry.resolvedLayout(metrics)
    val bottomInset = WDTabBarGeometry.bottomInset(
        systemBottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding(),
        metrics = metrics,
    )
    val colors = WDTheme.colors
    val slotIndex = WDTabBarGeometry.accessorySlot(accessory.slotIndex, items.size)
    Box(modifier.wdTabBarSurface(colors, layout, bottomInset)) {
        Layout(
            content = {
                items.forEach { item ->
                    WDTabBarCell(
                        item = item,
                        selected = item.id == selection,
                        onClick = {
                            if (WDTabBarGeometry.shouldCallback(item.id, selection)) onSelectionChange(item.id)
                        },
                    )
                }
                // 动作位排在 Tab 之后：视觉上叠加在中间间隙，语义树序仍是 Tab -> 动作位。
                WDTabBarAccessoryButton(accessory)
            },
        ) { measurables, constraints ->
            val contentWidth = constraints.maxWidth
            val contentHeight = constraints.maxHeight
            val slotWidth = WDTabBarGeometry.accessoryColumnWidth().roundToPx()
            val tabWidth = WDTabBarGeometry.tabWidth(contentWidth.toFloat(), slotWidth.toFloat(), items.size)
            val bounds = List(items.size) { index ->
                (index * tabWidth).roundToInt() to ((index + 1) * tabWidth).roundToInt()
            }
            val tabPlaceables = bounds.mapIndexed { index, (left, right) ->
                measurables[index].measure(
                    Constraints(minWidth = right - left, maxWidth = right - left, maxHeight = contentHeight),
                )
            }
            val accessoryPlaceable = measurables[items.size].measure(Constraints.fixed(slotWidth, contentHeight))
            layout(contentWidth, contentHeight) {
                tabPlaceables.forEachIndexed { index, placeable ->
                    // slotIndex 之后的 Tab 整体右移一个动作位列宽：动作位是插入的固定列，不是叠加在 Tab 上。
                    val shift = if (index >= slotIndex) slotWidth else 0
                    placeable.placeRelative(bounds[index].first + shift, (contentHeight - placeable.height) / 2)
                }
                accessoryPlaceable.placeRelative(
                    WDTabBarGeometry.accessoryOffset(slotIndex, tabWidth).roundToInt(),
                    0,
                )
            }
        }
    }
}

/**
 * 胶囊外框: 旧路径与新路径复用同一串修饰符, 材质/圆角/内边距逐值一致。
 * 横版 P3：底部安全区由 metrics + 系统 insets 取较大值承担一次（不叠加，不重复留白）。
 */
@Composable
private fun Modifier.wdTabBarSurface(
    colors: WDColors,
    layout: WDTabBarLayout,
    bottomInset: Dp,
): Modifier {
    // MVP 只有底部等宽一档（侧轨【未验证】）；显式消费 metrics，保留分支给后续侧轨 change。
    val bottom = if (layout == WDTabBarLayout.BottomEqualWidth) bottomInset else Dp(0f)
    return this
        .fillMaxWidth()
        .height(WDSize.tabbarHeight)
        .padding(bottom = bottom)
        .clip(RoundedCornerShape(WDRadius.lg))
        .background(colors.surfaceCardSolid)
        .padding(horizontal = WDSpacing.s2)
}

@Composable
private fun WDTabBarCell(
    item: WDTabBarItem,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = WDTheme.colors
    val haptics = rememberWDHaptics()
    val resolved = rememberWDIconResolve(item.icon, WDIconSize.Md)
    Column(
        modifier = modifier
            .wdTouchTarget()
            .clickable(role = Role.Tab) {
                haptics.press()
                onClick()
            }
            .semantics {
                this.selected = selected
                contentDescription = item.label
            },
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        val vector = resolved.vector
        if (vector != null) Image(vector, contentDescription = null, modifier = Modifier.size(resolved.placeholderSize))
        else Box(Modifier.size(resolved.placeholderSize))
        BasicText(
            text = item.label,
            style = WDType.caption1.toTextStyle().copy(color = if (selected) colors.textBrand else colors.textSecondary),
        )
    }
}

@Composable
private fun WDTabBarAccessoryButton(accessory: WDTabBarAccessory) {
    val colors = WDTheme.colors
    val haptics = rememberWDHaptics()
    val motionScale = rememberWDMotionScale()
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val resolved = rememberWDIconResolve(accessory.icon, WDIconSize.Lg)
    val iconTint = WDTabBarAccessoryTone.iconOnBrand(colors)
    // 减弱动态时取消缩放（文档 15 8/10）：scale 不动，只保留 40% 禁用差。
    val targetScale = if (pressed && accessory.isEnabled && motionScale > 0f) WDComponent.pressScale else 1f
    val scale by animateFloatAsState(
        targetValue = targetScale,
        animationSpec = tween(durationMillis = WDMotion.durationInstant),
        label = "WDTabBarAccessoryScale",
    )
    Box(
        modifier = Modifier
            .clickable(
                interactionSource = interaction,
                indication = null,
                enabled = accessory.isEnabled,
                role = Role.Button,
            ) {
                haptics.press()
                accessory.action()
            }
            .semantics { contentDescription = accessory.label },
        contentAlignment = Alignment.Center,
    ) {
        Box(
            modifier = Modifier
                .scale(scale)
                .alpha(if (accessory.isEnabled) 1f else WDState.disabledAlpha / 100f)
                .size(WDTabBarGeometry.accessoryVisualSize())
                .clip(CircleShape)
                .background(colors.textBrand),
            contentAlignment = Alignment.Center,
        ) {
            val vector = resolved.vector
            if (vector != null) {
                Image(
                    imageVector = vector,
                    contentDescription = null,
                    colorFilter = ColorFilter.tint(iconTint),
                    modifier = Modifier.size(resolved.placeholderSize),
                )
            } else {
                Box(Modifier.size(resolved.placeholderSize))
            }
        }
    }
}
