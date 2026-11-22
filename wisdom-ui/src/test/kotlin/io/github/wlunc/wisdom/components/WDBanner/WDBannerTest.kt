package io.github.wlunc.wisdom.components.WDBanner

import io.github.wlunc.wisdom.components.primitives.WDBanner.WDBannerAction
import io.github.wlunc.wisdom.components.primitives.WDBanner.WDBannerVariant
import io.github.wlunc.wisdom.components.primitives.WDBanner.WDBannerVisualState
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/** WDBanner JVM 单测：三 case 枚举、受控值 visible 例外、动作语义、U6。 */
class WDBannerTest {
    @Test
    fun bannerVariantAllCases() {
        assertEquals(listOf("info", "warning", "danger"), WDBannerVariant.entries.map { it.name.lowercase() })
    }

    @Test
    fun actionCarriesCallerTextOnly() {
        var called = 0
        val action = WDBannerAction(label = "gotIt") { called++ }
        assertEquals("gotIt", action.label)
        action.onClick()
        assertEquals(1, called)
    }

    @Test
    fun u6Precedence() {
        assertEquals("Disabled", WDBannerVisualState(true, true, true, true, true).visible.name)
        assertEquals("Loading", WDBannerVisualState(loading = true).visible.name)
        assertEquals("Pressed", WDBannerVisualState(pressed = true, focused = true).visible.name)
        assertEquals("Focused", WDBannerVisualState(focused = true, hovered = true).visible.name)
        assertEquals("Hover", WDBannerVisualState(hovered = true).visible.name)
        assertEquals("Default", WDBannerVisualState().visible.name)
        assertFalse(WDBannerVisualState(loading = true).interactionEnabled)
        assertTrue(WDBannerVisualState().interactionEnabled)
    }
}
