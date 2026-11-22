package io.github.wlunc.wisdom.components.primitives.WDEmptyState

import androidx.compose.runtime.Immutable

/**
 * 空状态主操作。文案由调用方给；loading 忽略 onClick 但留在无障碍树（U6）。
 */
@Immutable
public data class WDEmptyStateAction(
    public val label: String,
    public val loading: Boolean = false,
    public val onClick: () -> Unit,
)

/** U6 状态优先级：disabled > loading > pressed > focused > hover > default。 */
@Immutable
internal data class WDEmptyStateVisualState(
    internal val disabled: Boolean = false,
    internal val loading: Boolean = false,
    internal val pressed: Boolean = false,
    internal val focused: Boolean = false,
    internal val hovered: Boolean = false,
) {
    internal enum class Visible { Disabled, Loading, Pressed, Focused, Hover, Default }

    internal val visible: Visible
        get() = when {
            disabled -> Visible.Disabled
            loading -> Visible.Loading
            pressed -> Visible.Pressed
            focused -> Visible.Focused
            hovered -> Visible.Hover
            else -> Visible.Default
        }

    internal val interactionEnabled: Boolean get() = !disabled && !loading
}
