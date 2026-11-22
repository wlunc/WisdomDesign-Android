package io.github.wlunc.wisdom.components.WDAvatarStack

import io.github.wlunc.wisdom.components.primitives.WDAvatar.WDAvatarValue
import io.github.wlunc.wisdom.components.primitives.WDAvatarStack.WDAvatarStackControlledValueName
import io.github.wlunc.wisdom.components.primitives.WDAvatarStack.WDAvatarStackDefaultSize
import io.github.wlunc.wisdom.components.primitives.WDAvatarStack.WDAvatarStackGeometry
import io.github.wlunc.wisdom.components.primitives.WDAvatarStack.WDAvatarStackItem
import io.github.wlunc.wisdom.components.primitives.WDAvatarStack.WDAvatarStackSize
import io.github.wlunc.wisdom.components.primitives.WDAvatarStack.WDAvatarStackStateOrder
import io.github.wlunc.wisdom.components.primitives.WDAvatarStack.WDAvatarStackVisualState
import io.github.wlunc.wisdom.components.primitives.WDAvatarStack.wdAvatarStackVisualState
import io.github.wlunc.wisdom.foundation.generated.WDSize
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

/** WDAvatarStack JVM 断言：枚举与默认 / 几何 / 溢出 / 数据类 / U6 / 令牌。 */
class WDAvatarStackTest {
    @Test
    fun `无受控值且默认md`() {
        assertNull(WDAvatarStackControlledValueName)
        assertEquals(WDAvatarStackSize.Md, WDAvatarStackDefaultSize)
        assertEquals(listOf("sm", "md"), WDAvatarStackSize.entries.map { it.name.lowercase() })
    }

    @Test
    fun `直径走令牌sm28md32`() {
        assertEquals(WDSize.avatarSm.value, WDAvatarStackGeometry.diameter(WDAvatarStackSize.Sm).value, 0f)
        assertEquals(WDSize.avatarMd.value, WDAvatarStackGeometry.diameter(WDAvatarStackSize.Md).value, 0f)
        assertEquals(28f, WDAvatarStackGeometry.diameter(WDAvatarStackSize.Sm).value, 0.5f)
        assertEquals(32f, WDAvatarStackGeometry.diameter(WDAvatarStackSize.Md).value, 0.5f)
    }

    @Test
    fun `重叠30百分比与步长`() {
        assertEquals(0.3f, WDAvatarStackGeometry.OVERLAP_RATIO, 0f)
        assertEquals(32f * 0.7f, WDAvatarStackGeometry.stepPx(WDAvatarStackSize.Md), 0.01f)
    }

    @Test
    fun `最多4个加n溢出`() {
        assertEquals(0, WDAvatarStackGeometry.visibleCount(0))
        assertEquals(4, WDAvatarStackGeometry.visibleCount(4))
        assertEquals(4, WDAvatarStackGeometry.visibleCount(9))
        assertEquals(0, WDAvatarStackGeometry.overflowCount(4))
        assertEquals(5, WDAvatarStackGeometry.overflowCount(9))
        assertEquals(0f, WDAvatarStackGeometry.totalWidth(WDAvatarStackSize.Md, 0).value, 0f)
        assertEquals(32f + 3 * 32f * 0.7f, WDAvatarStackGeometry.totalWidth(WDAvatarStackSize.Md, 9).value, 0.01f)
    }

    @Test
    fun `条目数据类id与头像值形态`() {
        val avatar = WDAvatarValue.label("妈")
        val item = WDAvatarStackItem("u-1", avatar)
        assertEquals("u-1", item.id)
        assertEquals(avatar, item.avatar)
        assertEquals(item, WDAvatarStackItem("u-1", avatar))
    }

    @Test
    fun `U6_状态优先级_full`() {
        assertEquals(
            listOf("Disabled", "Loading", "Pressed", "Focused", "Hover", "Default"),
            WDAvatarStackVisualState.entries.map { it.name },
        )
        assertEquals(WDAvatarStackStateOrder[0], wdAvatarStackVisualState(disabled = true, loading = true, pressed = true, focused = true, hovered = true))
        assertEquals(WDAvatarStackStateOrder[1], wdAvatarStackVisualState(loading = true, pressed = true, focused = true, hovered = true))
        assertEquals(WDAvatarStackStateOrder[2], wdAvatarStackVisualState(pressed = true, focused = true, hovered = true))
        assertEquals(WDAvatarStackStateOrder[3], wdAvatarStackVisualState(focused = true, hovered = true))
        assertEquals(WDAvatarStackStateOrder[4], wdAvatarStackVisualState(hovered = true))
        assertEquals(WDAvatarStackStateOrder[5], wdAvatarStackVisualState())
    }
}
