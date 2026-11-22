package io.github.wlunc.wisdom.components.WDFormRow

import io.github.wlunc.wisdom.components.composites.WDFormRow.WDFormRowContract
import io.github.wlunc.wisdom.components.composites.WDFormRow.WDFormRowGeometry
import io.github.wlunc.wisdom.components.composites.WDFormRow.WDFormRowLayout
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class WDFormRowTest {
    @Test fun `frozen contract and layout cases`() {
        assertEquals(listOf("label", "layout", "helper", "error", "requiredLabel", "control"), WDFormRowContract.params)
        assertEquals("Horizontal", WDFormRowContract.defaults["layout"])
        assertEquals(listOf("horizontal", "vertical"), WDFormRowContract.enums["WDFormRowLayout"])
        assertEquals(listOf("horizontal", "vertical"), WDFormRowLayout.entries.map { it.name.lowercase() })
    }
    @Test fun `error replaces helper and required label`() {
        assertEquals("错误", WDFormRowGeometry.helperText("说明", "错误"))
        assertEquals("说明", WDFormRowGeometry.helperText("说明", null))
        assertEquals(null, WDFormRowGeometry.helperText(null, null))
        assertTrue(WDFormRowGeometry.isRequired("必填"))
        assertFalse(WDFormRowGeometry.isRequired(null))
    }
}

