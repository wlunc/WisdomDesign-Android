package io.github.wlunc.wisdom.components.primitives.WDActionSheet

import io.github.wlunc.wisdom.foundation.generated.WDIconName

/** 动作语义角色（契约 WDActionSheetItem.Role，顺序 default / destructive / cancel）。 */
public enum class WDActionSheetItemRole { Default, Destructive, Cancel }

/** WDActionSheetItem 值类型（id / label / role / icon），完全由调用方提供文案。 */
public data class WDActionSheetItem(
    public val id: ID,
    public val label: String,
    public val role: WDActionSheetItemRole = WDActionSheetItemRole.Default,
    public val icon: WDIconName? = null,
) {
    /** 稳定标识（契约 WDActionSheetItem.ID；签名逐字引用此嵌套类型）。 */
    public data class ID(public val value: String)
}
