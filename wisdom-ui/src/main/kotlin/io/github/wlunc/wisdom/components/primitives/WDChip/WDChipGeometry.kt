package io.github.wlunc.wisdom.components.primitives.WDChip

import io.github.wlunc.wisdom.foundation.generated.WDSize

/** 可 JVM 单测的几何/显隐逻辑（所有尺寸来自令牌）。 */
internal object WDChipGeometry {
    /** 芯片高度：standard 用 controlSm(32)，compact 用 avatarSm - s1 = 26 的令牌组合。 */
    internal fun height(size: WDChipSize): androidx.compose.ui.unit.Dp = when (size) {
        WDChipSize.Standard -> WDSize.controlSm
        WDChipSize.Compact -> WDSize.avatarSm - WDSpacingStep
    }

    private val WDSpacingStep: androidx.compose.ui.unit.Dp = io.github.wlunc.wisdom.foundation.generated.WDSpacing.s1

    /** 可选型受控值：selected == null 表示展示型（无受控值），不响应点击。 */
    internal fun isSelectable(selected: Boolean?): Boolean = selected != null

    /** 可删除型：标签与回调同时存在才显示删除键（独立可达，热区 ≥48dp）。 */
    internal fun isDeletable(label: String?, onDelete: (() -> Unit)?): Boolean = label != null && onDelete != null

    /** 点击后的新选中值：仅在可选型下翻转。 */
    internal fun toggled(selected: Boolean?): Boolean? = selected?.not()
}