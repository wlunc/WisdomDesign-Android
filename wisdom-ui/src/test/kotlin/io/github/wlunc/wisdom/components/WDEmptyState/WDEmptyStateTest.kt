package io.github.wlunc.wisdom.components.WDEmptyState

import io.github.wlunc.wisdom.components.primitives.WDEmptyState.WDEmptyStateAction
import io.github.wlunc.wisdom.components.primitives.WDEmptyState.WDEmptyStateVisualState
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/** WDEmptyState JVM 单测：无受控值、动作/加载形态、U6 优先级。 */
class WDEmptyStateTest {
    @Test
    fun actionCarriesCallerTextOnly() {
        var called = 0
        val action = WDEmptyStateAction(label = "retry", loading = false) { called++ }
        assertEquals("retry", action.label)
        assertFalse(action.loading)
        action.onClick()
        assertEquals(1, called)
    }

    @Test
    fun u6Precedence() {
        assertEquals("Disabled", WDEmptyStateVisualState(disabled = true, loading = true).visible.name)
        assertEquals("Loading", WDEmptyStateVisualState(loading = true).visible.name)
        assertEquals("Pressed", WDEmptyStateVisualState(pressed = true, focused = true).visible.name)
        assertEquals("Focused", WDEmptyStateVisualState(focused = true, hovered = true).visible.name)
        assertEquals("Hover", WDEmptyStateVisualState(hovered = true).visible.name)
        assertEquals("Default", WDEmptyStateVisualState().visible.name)
        assertFalse(WDEmptyStateVisualState(loading = true).interactionEnabled)
        assertTrue(WDEmptyStateVisualState().interactionEnabled)
    }
}
