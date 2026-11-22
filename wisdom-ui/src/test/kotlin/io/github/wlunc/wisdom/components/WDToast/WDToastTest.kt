package io.github.wlunc.wisdom.components.WDToast

import io.github.wlunc.wisdom.components.primitives.WDToast.WDToastAction
import io.github.wlunc.wisdom.components.primitives.WDToast.WDToastTiming
import io.github.wlunc.wisdom.components.primitives.WDToast.WDToastVariant
import io.github.wlunc.wisdom.components.primitives.WDToast.WDToastVisualState
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/** WDToast JVM 单测：签名枚举、受控值、时长真源、U6 优先级、零文案。 */
class WDToastTest {
    @Test
    fun toastVariantAllCases() {
        assertEquals(listOf("neutral", "success", "warning", "danger"), WDToastVariant.entries.map { it.name.lowercase() })
    }

    @Test
    fun durationDefaultsAndActionMinimum() {
        assertEquals(3000, WDToastTiming.DEFAULT_DURATION_MILLIS)
        assertEquals(3000, WDToastTiming.resolve(3000, false))
        assertEquals(3000, WDToastTiming.resolve(1000, false))
        assertEquals(5000, WDToastTiming.resolve(3000, true))
        assertEquals(5000, WDToastTiming.resolve(1000, true))
        assertEquals(7000, WDToastTiming.resolve(7000, true))
        assertEquals(3000, WDToastTiming.resolve(-1, false))
    }

    @Test
    fun actionCarriesCallerTextOnly() {
        var called = 0
        val action = WDToastAction(label = "undo") { called++ }
        assertEquals("undo", action.label)
        action.onClick()
        assertEquals(1, called)
    }

    @Test
    fun u6Precedence() {
        val all = WDToastVisualState(true, true, true, true, true)
        assertEquals("Disabled", all.visible.name)
        assertFalse(all.interactionEnabled)
        assertEquals("Loading", WDToastVisualState(loading = true, pressed = true).visible.name)
        assertEquals("Pressed", WDToastVisualState(pressed = true, focused = true).visible.name)
        assertEquals("Focused", WDToastVisualState(focused = true, hovered = true).visible.name)
        assertEquals("Hover", WDToastVisualState(hovered = true).visible.name)
        assertEquals("Default", WDToastVisualState().visible.name)
        assertTrue(WDToastVisualState().interactionEnabled)
        assertFalse(WDToastVisualState(loading = true).interactionEnabled)
    }
}
