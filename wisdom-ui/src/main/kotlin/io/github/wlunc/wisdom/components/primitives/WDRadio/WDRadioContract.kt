package io.github.wlunc.wisdom.components.primitives.WDRadio

/** C-15 #07 canonical（selected→selection；14 行改名之一）。 */
public const val WDRadioControlledValueName: String = "selection"

/** 主签名默认尺寸档：契约 size = .standard（B7 增量）。 */
internal val WDRadioDefaultSize: WDRadioSize = WDRadioSize.Standard

/** U6 状态优先级：disabled > loading > pressed > focused > hover > default。 */
internal val WDRadioStateOrder: List<WDRadioVisualState> = listOf(
    WDRadioVisualState.Disabled,
    WDRadioVisualState.Loading,
    WDRadioVisualState.Pressed,
    WDRadioVisualState.Focused,
    WDRadioVisualState.Hover,
    WDRadioVisualState.Default,
)
