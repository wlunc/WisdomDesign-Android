package io.github.wlunc.wisdom.components.WDSkeleton

import io.github.wlunc.wisdom.components.primitives.WDSkeleton.WDSkeletonGeometry
import io.github.wlunc.wisdom.components.primitives.WDSkeleton.WDSkeletonModel
import io.github.wlunc.wisdom.components.primitives.WDSkeleton.WDSkeletonShimmerQuota
import io.github.wlunc.wisdom.components.primitives.WDSkeleton.WDSkeletonVariant
import io.github.wlunc.wisdom.components.primitives.WDSkeleton.resolveSkeletonState
import io.github.wlunc.wisdom.components.primitives.WDSkeleton.skeletonShimmerEnabled
import io.github.wlunc.wisdom.foundation.generated.WDComponent
import io.github.wlunc.wisdom.foundation.generated.WDMotion
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class WDSkeletonTest {
    @Test
    fun `三变体全量且默认 text`() {
        assertEquals(listOf("Text", "List", "Card"), WDSkeletonVariant.entries.map { it.name })
        assertEquals(WDSkeletonVariant.Text, WDSkeletonVariant.entries.first())
    }

    @Test
    fun `lineCount 真源键默认与钳制`() {
        assertEquals(3, WDSkeletonGeometry.DEFAULT_LINE_COUNT)
        assertEquals(3, WDSkeletonModel(WDSkeletonVariant.Text, 3).lineCount)
        assertEquals(1, WDSkeletonModel(WDSkeletonVariant.Text, 0).lineCount)
        assertEquals(6, WDSkeletonModel(WDSkeletonVariant.Text, 99).lineCount)
    }

    @Test
    fun `三变体块数与卡片额外块`() {
        assertEquals(3, WDSkeletonModel(WDSkeletonVariant.Text, 3).blockCount)
        assertEquals(5, WDSkeletonModel(WDSkeletonVariant.List, 5).blockCount)
        assertEquals(5, WDSkeletonModel(WDSkeletonVariant.Card, 3).blockCount)
    }

    @Test
    fun `微光同屏6_第7个静态`() {
        assertEquals(6, WDSkeletonShimmerQuota)
        (0 until 6).forEach { assertTrue(skeletonShimmerEnabled(it, allowAmbientAnimation = true)) }
        assertFalse(skeletonShimmerEnabled(6, allowAmbientAnimation = true))
        assertFalse(skeletonShimmerEnabled(0, allowAmbientAnimation = false))
    }

    @Test
    fun `动效令牌与减弱动效`() {
        assertEquals(WDComponent.skeletonShimmerMillis, WDSkeletonGeometry.SHIMMER_MILLIS)
        assertEquals(WDMotion.durationReduced, WDSkeletonGeometry.REDUCED_MILLIS)
    }

    @Test
    fun `U6_状态优先级_full`() {
        val order = listOf(
            resolveSkeletonState(true, true, true, true, true),
            resolveSkeletonState(false, true, true, true, true),
            resolveSkeletonState(false, false, true, true, true),
            resolveSkeletonState(false, false, false, true, true),
            resolveSkeletonState(false, false, false, false, true),
            resolveSkeletonState(false, false, false, false, false),
        )
        assertEquals(listOf("Disabled", "Loading", "Pressed", "Focused", "Hover", "Default"), order)
    }
}
