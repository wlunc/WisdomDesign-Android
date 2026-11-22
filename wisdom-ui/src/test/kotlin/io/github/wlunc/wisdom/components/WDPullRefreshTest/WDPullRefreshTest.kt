package io.github.wlunc.wisdom.components.WDPullRefresh

import io.github.wlunc.wisdom.components.composites.WDPullToRefresh.WDPullToRefreshContract
import io.github.wlunc.wisdom.components.composites.WDPullToRefresh.WDPullToRefreshGeometry
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class WDPullRefreshTest {
    @Test fun `frozen contract uses refreshing canonical`() {
        assertEquals(listOf("refreshing", "label", "onRefresh"), WDPullToRefreshContract.params)
        assertEquals(mapOf("label" to "null"), WDPullToRefreshContract.defaults)
        assertEquals(listOf("label"), WDPullToRefreshContract.slots)
        assertTrue(WDPullToRefreshContract.enums.isEmpty())
    }

    @Test fun `threshold triggers once`() {
        assertTrue(WDPullToRefreshGeometry.shouldTrigger(64f, false, false))
        assertFalse(WDPullToRefreshGeometry.shouldTrigger(63f, false, false))
        assertFalse(WDPullToRefreshGeometry.shouldTrigger(100f, true, false))
        assertFalse(WDPullToRefreshGeometry.shouldTrigger(100f, false, true))
    }
}
