package io.github.wlunc.wisdom.components.primitives.WDBanner

import androidx.compose.runtime.Immutable

/** WDBanner 三变体（契约 WDBannerVariant，全量 case 冻结）。 */
public enum class WDBannerVariant {
    Info, Warning, Danger,
}

/** Banner 上的单个操作；文案由调用方传入，库内零文案。 */
@Immutable
public data class WDBannerAction(
    public val label: String,
    public val onClick: () -> Unit,
)

/** U6 状态优先级：disabled > loading > pressed > focused > hover > default。 */
@Immutable
internal data class WDBannerVisualState(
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
