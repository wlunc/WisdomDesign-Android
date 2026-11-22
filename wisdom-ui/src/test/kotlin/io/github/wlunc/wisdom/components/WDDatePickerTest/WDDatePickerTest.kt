package io.github.wlunc.wisdom.components.WDDatePicker

import io.github.wlunc.wisdom.components.composites.WDDatePicker.WDDatePickerContract
import io.github.wlunc.wisdom.components.composites.WDDatePicker.WDDatePickerContractLogic
import io.github.wlunc.wisdom.components.composites.WDDatePicker.WDDatePickerMode
import io.github.wlunc.wisdom.components.composites.WDDatePicker.WDDatePickerQuickOption
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class WDDatePickerTest {
    @Test fun `B6 full params defaults and enum cases`() {
        assertEquals(9, WDDatePickerContract.params.size)
        assertTrue(WDDatePickerContract.params.containsAll(listOf("range", "showsClearButton", "clearAccessibilityLabel")))
        assertEquals("false", WDDatePickerContract.defaults["showsClearButton"])
        assertEquals("null", WDDatePickerContract.defaults["range"])
        assertEquals(listOf("date", "time", "dateandtime"), WDDatePickerMode.entries.map { it.name.lowercase() })
    }
    @Test fun `B6 range and date are mutually exclusive`() {
        assertTrue(WDDatePickerContractLogic.isMutuallyExclusive(100L, null))
        assertTrue(WDDatePickerContractLogic.isMutuallyExclusive(null, 100L..200L))
        assertFalse(WDDatePickerContractLogic.isMutuallyExclusive(100L, 100L..200L))
        assertEquals("100-200", WDDatePickerContractLogic.displayText(null, 100L..200L, "placeholder"))
    }
    @Test fun `bounds and UTC fields are stable`() {
        assertTrue(WDDatePickerContractLogic.isWithinBounds(150L, 100L..200L))
        assertFalse(WDDatePickerContractLogic.isWithinBounds(300L, 100L..200L))
        assertEquals(Triple(1970, 0, 1), WDDatePickerContractLogic.fields(0L))
    }
    @Test fun `quick options match selected date`() {
        val option = WDDatePickerQuickOption("today", "今天", 100L)
        assertTrue(WDDatePickerContractLogic.quickOptionMatches(option, 100L))
        assertFalse(WDDatePickerContractLogic.quickOptionMatches(option, 200L))
    }
}

