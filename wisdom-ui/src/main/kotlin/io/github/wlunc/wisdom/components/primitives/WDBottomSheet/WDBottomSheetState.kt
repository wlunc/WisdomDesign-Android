package io.github.wlunc.wisdom.components.primitives.WDBottomSheet

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.saveable.Saver
import androidx.compose.runtime.saveable.rememberSaveable

/** U6 状态优先级：disabled > loading > pressed > focused > hover > default。 */
@Immutable
public data class WDBottomSheetVisualState(
    public val disabled: Boolean = false,
    public val loading: Boolean = false,
    public val pressed: Boolean = false,
    public val focused: Boolean = false,
    public val hovered: Boolean = false,
) {
    public enum class Visible { Disabled, Loading, Pressed, Focused, Hover, Default }

    public val visible: Visible
        get() = when {
            disabled -> Visible.Disabled
            loading -> Visible.Loading
            pressed -> Visible.Pressed
            focused -> Visible.Focused
            hovered -> Visible.Hover
            else -> Visible.Default
        }

    public val interactionEnabled: Boolean get() = !disabled && !loading
}

/**
 * BottomSheet 档位状态（命名铁律：WDBottomSheetState；禁止旧家族前缀）。
 * presented 仍是受控值，state 只保存当前档位。
 */
@Immutable
public class WDBottomSheetState(
    initialDetent: WDBottomSheetDetent,
    currentDetent: WDBottomSheetDetent,
) {
    public val initialDetent: WDBottomSheetDetent = initialDetent
    public val currentDetent: WDBottomSheetDetent = currentDetent


    public fun isAt(detent: WDBottomSheetDetent): Boolean = currentDetent == detent

    public companion object {
        internal const val CURRENT_VERSION: Int = 1

        public fun saver(): Saver<WDBottomSheetState, Any> = Saver(
            save = { state -> listOf(CURRENT_VERSION, state.initialDetent.name, state.currentDetent.name) },
            restore = { saved ->
                val values = saved as? List<*> ?: return@Saver null
                if (values.size != 3 || values[0] != CURRENT_VERSION) return@Saver null
                val initial = runCatching { WDBottomSheetDetent.valueOf(values[1] as? String ?: return@Saver null) }.getOrNull()
                    ?: return@Saver null
                val current = runCatching { WDBottomSheetDetent.valueOf(values[2] as? String ?: return@Saver null) }.getOrNull()
                    ?: return@Saver null
                WDBottomSheetState(initial, current)
            },
        )
    }
}

@Composable
public fun rememberWDBottomSheetState(
    initialDetent: WDBottomSheetDetent = WDBottomSheetDetent.Half,
): WDBottomSheetState = rememberSaveable(saver = WDBottomSheetState.saver()) {
    WDBottomSheetState(initialDetent, initialDetent)
}
