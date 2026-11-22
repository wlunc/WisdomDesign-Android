package io.github.wlunc.wisdom.components.WDFAB

import io.github.wlunc.wisdom.components.composites.WDFAB.WDFABContract
import io.github.wlunc.wisdom.components.composites.WDFAB.WDFABGeometry
import io.github.wlunc.wisdom.components.composites.WDFAB.WDFABAction
import io.github.wlunc.wisdom.components.composites.WDFAB.WDFABShape
import io.github.wlunc.wisdom.components.composites.WDFAB.WDFABSize
import io.github.wlunc.wisdom.foundation.generated.WDIconName
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class WDFABTest {
    @Test fun `frozen contract and enum cases`() {
        assertEquals(listOf("icon", "accessibilityLabel", "size", "shape", "actions", "action"), WDFABContract.params)
        assertEquals("Standard", WDFABContract.defaults["size"])
        assertEquals("RoundedSquare", WDFABContract.defaults["shape"])
        assertEquals(listOf("small", "standard", "large"), WDFABSize.entries.map { it.name.lowercase() })
        assertEquals(listOf("roundedsquare", "circle"), WDFABShape.entries.map { it.name.lowercase() })
    }
    @Test fun `expanded actions at most four and visual sizes`() {
        val actions = (1..4).map { WDFABAction("a$it", WDIconName.Add, "动作$it") {} }
        assertTrue(WDFABGeometry.validActions(actions))
        assertFalse(WDFABGeometry.validActions(actions + WDFABAction("a5", WDIconName.Add, "动作5") {}))
        assertEquals(48f, WDFABGeometry.visualSize(WDFABSize.Small))
        assertEquals(96f, WDFABGeometry.visualSize(WDFABSize.Standard))
        assertEquals(112f, WDFABGeometry.visualSize(WDFABSize.Large))
    }
}

