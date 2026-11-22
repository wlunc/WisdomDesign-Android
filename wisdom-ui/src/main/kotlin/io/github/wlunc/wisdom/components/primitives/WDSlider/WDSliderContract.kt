package io.github.wlunc.wisdom.components.primitives.WDSlider

/** C-15 #08 canonical（value）；载体 Float 为 F 登记差异（契约 Binding<Double>）。 */
public const val WDSliderControlledValueName: String = "value"

/** 契约默认 bounds = 0...1 / step = null；Android 用 ClosedFloatingPointRange<Float>。 */
internal val WDSliderDefaultBounds: ClosedFloatingPointRange<Float> = 0f..1f
internal val WDSliderDefaultStep: Float? = null

/** U6 状态优先级：disabled > loading > pressed > focused > hover > default（本组件无 disabled/loading 入参）。 */
internal val WDSliderStateOrder: List<WDSliderVisualState> = listOf(
    WDSliderVisualState.Disabled,
    WDSliderVisualState.Loading,
    WDSliderVisualState.Pressed,
    WDSliderVisualState.Focused,
    WDSliderVisualState.Hover,
    WDSliderVisualState.Default,
)
