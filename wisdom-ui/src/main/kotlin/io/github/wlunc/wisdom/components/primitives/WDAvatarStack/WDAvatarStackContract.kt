package io.github.wlunc.wisdom.components.primitives.WDAvatarStack

/** 契约默认 size = .md。 */
internal val WDAvatarStackDefaultSize: WDAvatarStackSize = WDAvatarStackSize.Md

/** C-15 #13 无受控值；整叠只读一次的完整句由 accessibilityLabel 提供（L-B）。 */
public val WDAvatarStackControlledValueName: String? = null

/** U6 状态优先级：disabled > loading > pressed > focused > hover > default（本组件无交互态入参）。 */
internal val WDAvatarStackStateOrder: List<WDAvatarStackVisualState> = listOf(
    WDAvatarStackVisualState.Disabled,
    WDAvatarStackVisualState.Loading,
    WDAvatarStackVisualState.Pressed,
    WDAvatarStackVisualState.Focused,
    WDAvatarStackVisualState.Hover,
    WDAvatarStackVisualState.Default,
)