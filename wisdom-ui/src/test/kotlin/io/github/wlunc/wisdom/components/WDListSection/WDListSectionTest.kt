package io.github.wlunc.wisdom.components.WDListSection

import io.github.wlunc.wisdom.components.primitives.WDListSection.WDListSectionAction
import io.github.wlunc.wisdom.components.primitives.WDListSection.WDListSectionItemID
import io.github.wlunc.wisdom.components.primitives.WDListSection.WDListSectionRowContext
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

/** JVM assertions for the frozen M3 signature, slots, value types and static constraints. */
class WDListSectionTest {
    private fun sources(): List<String> = listOf(
        "src/main/kotlin/io/github/wlunc/wisdom/components/primitives/WDListSection/WDListSection.kt",
    ).map { File(it).readText() }

    @Test
    fun frozenSignatureMatchesM3Contract() {
        val src = sources().single()
        assertEquals(1, src.split("public fun <Item> WDListSection(").size - 1)
        val signature = src.substringAfter("public fun <Item> WDListSection(").substringBefore(") {")
        val expected = listOf(
            "items: List<Item>",
            "selection: Set<WDListSectionItemID<Item>>",
            "onSelectionChange: (Set<WDListSectionItemID<Item>>) -> Unit",
            "header: String? = null",
            "headerAction: WDListSectionAction? = null",
            "row: @Composable (item: Item, context: WDListSectionRowContext) -> Unit",
            "footer: (@Composable () -> Unit)? = null",
            "modifier: Modifier = Modifier",
        )
        expected.forEach { assertTrue("missing $it", signature.contains(it)) }
        assertFalse("legacy selected must not appear", signature.contains("selected:"))
        assertTrue(signature.indexOf("items:") < signature.indexOf("selection:"))
    }

    @Test
    fun selectionValueIsControlledSet() {
        val src = sources().single()
        assertTrue(src.contains("selection: Set<WDListSectionItemID<Item>>"))
        assertTrue(src.contains("onSelectionChange: (Set<WDListSectionItemID<Item>>) -> Unit"))
        assertFalse(src.contains("selection: MutableSet"))
        assertFalse(src.contains("var selection"))
    }

    @Test
    fun lastRowHasNoSeparatorAndSlotsAreHeaderItemsFooter() {
        val src = sources().single()
        assertTrue(src.contains("isLast = index == items.lastIndex"))
        assertFalse(src.contains("showsSeparator"))
        assertFalse(src.contains("Divider"))
        assertFalse(src.contains("WDDivider"))
        assertTrue(src.contains("header/items/footer"))
    }

    @Test
    fun rowContextAndActionAreValueTypes() {
        val selected = WDListSectionRowContext(isSelected = true, isLast = false)
        val same = WDListSectionRowContext(isSelected = true, isLast = false)
        val different = WDListSectionRowContext(isSelected = true, isLast = true)
        assertEquals(selected, same)
        assertNotEquals(selected, different)

        var invoked = 0
        val action = WDListSectionAction(label = "label") { invoked++ }
        val sameAction = WDListSectionAction(label = "label", action = action.action)
        assertEquals(action, sameAction)
        action.action()
        assertEquals(1, invoked)
    }

    @Test
    fun identifiableItemIdHoldsItemIdentity() {
        val id = WDListSectionItemID(42)
        assertEquals(42, id.value)
        assertEquals(WDListSectionItemID(42), id)
    }

    @Test
    fun u6SectionLayerIsStatelessAndDelegatesToRow() {
        val src = sources().single()
        assertTrue(src.contains("disabled > loading > pressed > focused > hover > default"))
        assertTrue(src.contains("row states remain delegated to WDListRow"))
        assertFalse(src.contains("interactionSource"))
        assertFalse(src.contains("pointerInput"))
    }

    @Test
    fun semanticChainUsesThemeAndTouchTarget() {
        val src = sources().single()
        // P3 横版：内容限宽包装接管调用方 modifier；语义链（fillMaxWidth + mergeDescendants）不变。
        assertTrue(src.contains("Modifier.fillMaxWidth().semantics(mergeDescendants = true)"))
        assertTrue(src.contains("WDContentMaxWidth(metrics = metrics, modifier = modifier)"))
        assertTrue(src.contains("WDSemantics.join("))
        assertTrue(src.contains("Role.Button"))
        assertTrue(src.contains(".wdTouchTarget()"))
        assertTrue(src.contains("WDTheme.colors"))
    }

    @Test
    fun noPreviewNoM3NoBareValues() {
        val src = sources().single()
        assertFalse(src.contains("@Preview"))
        assertFalse(src.contains("androidx.compose.material3"))
        assertFalse(src.contains("Color(0x"))
        val bareDpSp = Regex("""(?<![A-Za-z0-9_.])[0-9]+(?:\.[0-9]+)?\.(?:dp|sp|em)\b""")
        assertFalse(bareDpSp.containsMatchIn(src))
        assertFalse(src.contains("stringResource"))
    }
}
