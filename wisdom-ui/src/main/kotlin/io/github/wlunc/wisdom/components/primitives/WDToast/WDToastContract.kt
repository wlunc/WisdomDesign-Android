package io.github.wlunc.wisdom.components.primitives.WDToast

import androidx.compose.runtime.Immutable

/** WDToast 四变体（契约 WDToastVariant，全量 case 冻结）。 */
public enum class WDToastVariant {
    Neutral, Success, Warning, Danger,
}

/** Toast 上的单个操作；文案由调用方传入，库内零文案。 */
@Immutable
public data class WDToastAction(
    public val label: String,
    public val onClick: () -> Unit,
)

/**
 * U6 可见状态全序串：disabled > loading > pressed > focused > hover > default。
 * disabled/loading 只吞输入且保留无障碍树；focused/hover 为叠加维度。
 */
@Immutable
internal data class WDToastVisualState(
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

/** Toast 停留时长解析：真源 durationMilliseconds 默认 3000；带操作至少 5000。 */
internal object WDToastTiming {
    internal const val DEFAULT_DURATION_MILLIS: Int = 3000
    internal const val ACTION_MIN_DURATION_MILLIS: Int = 5000

    internal fun resolve(requestedMillis: Int, hasAction: Boolean): Int {
        val requested = maxOf(requestedMillis, 0)
        val minimum = if (hasAction) ACTION_MIN_DURATION_MILLIS else DEFAULT_DURATION_MILLIS
        return maxOf(requested, minimum)
    }
}
