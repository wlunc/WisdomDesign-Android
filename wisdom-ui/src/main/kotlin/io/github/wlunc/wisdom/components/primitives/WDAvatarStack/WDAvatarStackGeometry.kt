package io.github.wlunc.wisdom.components.primitives.WDAvatarStack

import io.github.wlunc.wisdom.foundation.generated.WDSize

/** 可 JVM 单测的重叠/计数几何：max 4 + “+n”；重叠 30%；sm 28 / md 32（令牌口径）。 */
internal object WDAvatarStackGeometry {
    internal const val MAX_VISIBLE: Int = 4
    internal const val OVERLAP_RATIO: Float = 0.3f

    internal fun diameter(size: WDAvatarStackSize): androidx.compose.ui.unit.Dp = when (size) {
        WDAvatarStackSize.Sm -> WDSize.avatarSm
        WDAvatarStackSize.Md -> WDSize.avatarMd
    }

    /** 重叠步长 = 直径 × (1 - 30%)，返回 Float 供 JVM 断言。 */
    internal fun stepPx(size: WDAvatarStackSize): Float =
        diameter(size).value * (1f - OVERLAP_RATIO)

    /** 可见头像数量 = min(items.size, 4)；超出部分折叠为 “+n”。 */
    internal fun visibleCount(total: Int): Int = minOf(total, MAX_VISIBLE)

    /** 溢出数量 = max(total - 4, 0)；0 时隐藏 “+n”。 */
    internal fun overflowCount(total: Int): Int = (total - MAX_VISIBLE).coerceAtLeast(0)

    /** 栈总宽 = 直径 + (可见数 - 1) × 步长；无项时为 0。 */
    internal fun totalWidth(size: WDAvatarStackSize, total: Int): androidx.compose.ui.unit.Dp {
        val visible = visibleCount(total)
        if (visible == 0) return androidx.compose.ui.unit.Dp(0f)
        return diameter(size) + (stepPx(size) * (visible - 1)).let { androidx.compose.ui.unit.Dp(it) }
    }
}
