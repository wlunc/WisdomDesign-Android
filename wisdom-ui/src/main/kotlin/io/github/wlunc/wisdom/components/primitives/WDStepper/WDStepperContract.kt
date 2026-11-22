package io.github.wlunc.wisdom.components.primitives.WDStepper

/** C-15 #09 canonical（value）。 */
public const val WDStepperControlledValueName: String = "value"

/** 契约默认：step = 1 / size = .standard / unit = null。 */
internal const val WDStepperDefaultStep: Int = 1
internal val WDStepperDefaultSize: WDStepperSize = WDStepperSize.Standard
internal val WDStepperDefaultUnit: String? = null

/** U6 状态优先级：disabled > loading > pressed > focused > hover > default。 */
internal val WDStepperStateOrder: List<WDStepperVisualState> = listOf(
    WDStepperVisualState.Disabled,
    WDStepperVisualState.Loading,
    WDStepperVisualState.Pressed,
    WDStepperVisualState.Focused,
    WDStepperVisualState.Hover,
    WDStepperVisualState.Default,
)
