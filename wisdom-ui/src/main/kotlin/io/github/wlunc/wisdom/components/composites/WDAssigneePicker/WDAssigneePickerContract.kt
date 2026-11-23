package io.github.wlunc.wisdom.components.composites.WDAssigneePicker

import androidx.compose.runtime.Immutable
import io.github.wlunc.wisdom.components.primitives.WDAvatar.WDAvatarValue
import io.github.wlunc.wisdom.foundation.generated.WDSize
import io.github.wlunc.wisdom.foundation.generated.WDSpacing

/** 尺寸档位：标准头像 40 / 紧凑头像 32；项槽 52 / 44（设计 37 §3）。 */
public enum class WDAssigneePickerSize { Standard, Compact }

/** 一位候选人；文案与头像值全部由调用方提供（L-B）。 */
@Immutable
public data class WDAssigneePickerItem(
    public val id: String,
    public val avatar: WDAvatarValue,
    public val accessibilityLabel: String,
    public val name: String? = null,
    public val isEnabled: Boolean = true,
    public val unavailableReason: String? = null,
)

/** 单选「未指派」虚拟项；点击回传 null，使受控选择可以被清空。 */
@Immutable
public data class WDAssigneePickerUnassigned(
    public val label: String,
    public val accessibilityLabel: String,
)

/** 契约 params[].name（8 项）与冻结签名同序。 */
internal object WDAssigneePickerContract {
    internal val params: List<String> = listOf(
        "selection", "label", "items", "unassigned", "size",
        "positionText", "onOverflowTap", "overflowAccessibilityLabel",
    )
    internal val slots: List<String> = listOf("items", "label")
    internal val defaults: Map<String, String> = mapOf(
        "unassigned" to "null",
        "size" to "Standard",
        "positionText" to "null",
        "onOverflowTap" to "null",
        "overflowAccessibilityLabel" to "null",
    )
    internal val enums: Map<String, List<String>> = mapOf(
        "WDAssigneePickerSize" to WDAssigneePickerSize.entries.map { it.name.lowercase() },
    )
    internal const val CONTROLLED_VALUE_NAME: String = "selection"
    internal const val MAX_VISIBLE: Int = 6
}

/** 可 JVM 断言的几何；全部由令牌推导，无裸值。 */
internal object WDAssigneePickerGeometry {
    internal fun avatarDiameter(size: WDAssigneePickerSize) = when (size) {
        WDAssigneePickerSize.Standard -> WDSize.avatarLg
        WDAssigneePickerSize.Compact -> WDSize.avatarMd
    }

    internal fun slotDiameter(size: WDAssigneePickerSize) = when (size) {
        WDAssigneePickerSize.Standard -> WDSize.controlLg
        WDAssigneePickerSize.Compact -> WDSize.controlMd
    }

    internal val slotSpacing: androidx.compose.ui.unit.Dp get() = WDSpacing.s4
    internal val ringWidth: androidx.compose.ui.unit.Dp get() = WDSize.avatarRing

    internal fun initialWindowStart(selectedIndex: Int?, total: Int): Int {
        if (total <= WDAssigneePickerContract.MAX_VISIBLE) return 0
        val selected = selectedIndex ?: return 0
        val maxStart = total - WDAssigneePickerContract.MAX_VISIBLE
        return (selected - WDAssigneePickerContract.MAX_VISIBLE + 1).coerceIn(0, maxStart)
    }

    internal fun visibleCount(total: Int): Int = minOf(total, WDAssigneePickerContract.MAX_VISIBLE)

    internal fun overflowCount(total: Int): Int =
        (total - WDAssigneePickerContract.MAX_VISIBLE).coerceAtLeast(0)
}

/** 受控值变换的纯规则；重复选择不回调、禁用的项不可选。 */
internal object WDAssigneePickerSelection {
    internal fun shouldSelectSingle(selection: String?, id: String?): Boolean = selection != id

    internal fun toggledMulti(selection: Set<String>, id: String): Set<String> =
        if (id in selection) selection - id else selection + id
}
