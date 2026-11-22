package io.github.wlunc.wisdom.components.primitives.WDChip

/** C-15 #10 canonical（selected；iOS isSelected 仅作 params[].ios，is 前缀 = F1）。 */
public const val WDChipControlledValueName: String = "selected"

/** 契约默认：selected = null / leadingIcon = null / size = .standard / deleteAccessibilityLabel = null / onDelete = null。 */
internal val WDChipDefaultSize: WDChipSize = WDChipSize.Standard

/** U6 状态优先级：disabled > loading > pressed > focused > hover > default。 */
internal val WDChipStateOrder: List<WDChipVisualState> = listOf(
    WDChipVisualState.Disabled,
    WDChipVisualState.Loading,
    WDChipVisualState.Pressed,
    WDChipVisualState.Focused,
    WDChipVisualState.Hover,
    WDChipVisualState.Default,
)
