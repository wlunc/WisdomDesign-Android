package io.github.wlunc.wisdom.components.primitives.WDAlert

/** 动作角色（契约 WDAlertAction.Role，顺序 default / cancel / destructive）。 */
public enum class WDAlertActionRole { Default, Cancel, Destructive }

/** Alert 动作值类型（label 由调用方传入，库内零文案）。 */
public data class WDAlertAction(
    public val label: String,
    public val role: WDAlertActionRole = WDAlertActionRole.Default,
    public val onClick: () -> Unit = {},
)
