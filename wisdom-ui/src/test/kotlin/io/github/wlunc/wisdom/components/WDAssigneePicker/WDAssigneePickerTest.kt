package io.github.wlunc.wisdom.components.WDAssigneePicker

import io.github.wlunc.wisdom.components.composites.WDAssigneePicker.WDAssigneePickerContract
import io.github.wlunc.wisdom.components.composites.WDAssigneePicker.WDAssigneePickerGeometry
import io.github.wlunc.wisdom.components.composites.WDAssigneePicker.WDAssigneePickerItem
import io.github.wlunc.wisdom.components.composites.WDAssigneePicker.WDAssigneePickerSelection
import io.github.wlunc.wisdom.components.composites.WDAssigneePicker.WDAssigneePickerSize
import io.github.wlunc.wisdom.components.composites.WDAssigneePicker.WDAssigneePickerUnassigned
import io.github.wlunc.wisdom.components.primitives.WDAvatar.WDAvatarValue
import io.github.wlunc.wisdom.foundation.generated.WDSize
import io.github.wlunc.wisdom.foundation.generated.WDSpacing
import java.io.File
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/** WDAssigneePicker JVM 断言：冻结 8 params、几何、选择规则、数据类与源码级 L-B/语义。 */
class WDAssigneePickerTest {
    private val root: File = run {
        var dir = File(".").absoluteFile
        repeat(8) {
            val candidate = File(dir, "android/wisdom-ui/src/main/kotlin/io/github/wlunc/wisdom/components/composites/WDAssigneePicker")
            if (candidate.exists()) return@run candidate
            dir = dir.parentFile ?: return@run error("root not found")
        }
        error("root not found")
    }

    private fun sources(): List<File> = root.walkTopDown().filter { it.isFile && it.extension == "kt" }.toList()

    private fun signatureSource(selectionType: String): String {
        val source = sources().first { it.name == "WDAssigneePicker.kt" }.readText()
        val marker = "public fun WDAssigneePicker(\n    selection: $selectionType,"
        val start = source.indexOf(marker)
        assertTrue("missing $selectionType overload", start >= 0)
        return source.substring(start, source.indexOf(") {", start))
    }

    private fun item(id: String, enabled: Boolean = true) = WDAssigneePickerItem(
        id = id,
        avatar = WDAvatarValue.label(id),
        accessibilityLabel = "label-$id",
        name = id,
        isEnabled = enabled,
        unavailableReason = if (enabled) null else "unavailable-$id",
    )

    @Test
    fun frozen_contract_params_slots_defaults_and_enum() {
        assertEquals(
            listOf("selection", "label", "items", "unassigned", "size", "positionText", "onOverflowTap", "overflowAccessibilityLabel"),
            WDAssigneePickerContract.params,
        )
        assertEquals(listOf("items", "label"), WDAssigneePickerContract.slots)
        assertEquals("selection", WDAssigneePickerContract.CONTROLLED_VALUE_NAME)
        assertEquals("null", WDAssigneePickerContract.defaults["positionText"])
        assertEquals("null", WDAssigneePickerContract.defaults["onOverflowTap"])
        assertEquals("null", WDAssigneePickerContract.defaults["unassigned"])
        assertEquals("Standard", WDAssigneePickerContract.defaults["size"])
        assertEquals(listOf("standard", "compact"), WDAssigneePickerContract.enums["WDAssigneePickerSize"])
        assertEquals(WDAssigneePickerSize.Standard, WDAssigneePickerSize.entries.first())
    }

    @Test
    fun frozen_single_and_multi_signatures() {
        val single = signatureSource("String?")
        listOf(
            "onSelectionChange: (String?) -> Unit", "label: String", "items: List<WDAssigneePickerItem>",
            "modifier: Modifier = Modifier", "unassigned: WDAssigneePickerUnassigned? = null",
            "size: WDAssigneePickerSize = WDAssigneePickerSize.Standard",
            "positionText: ((Int, Int) -> String?)? = null", "onOverflowTap: (() -> Unit)? = null",
            "overflowAccessibilityLabel: String? = null",
        ).forEach { assertTrue("single missing $it", single.contains(it)) }

        val multi = signatureSource("Set<String>")
        listOf(
            "onSelectionChange: (Set<String>) -> Unit", "label: String", "items: List<WDAssigneePickerItem>",
            "modifier: Modifier = Modifier",
            "size: WDAssigneePickerSize = WDAssigneePickerSize.Standard",
            "positionText: ((Int, Int) -> String?)? = null", "onOverflowTap: (() -> Unit)? = null",
            "overflowAccessibilityLabel: String? = null",
        ).forEach { assertTrue("multi missing $it", multi.contains(it)) }
        assertFalse("multi must not expose unassigned", multi.contains("unassigned"))
    }

    @Test
    fun geometry_uses_frozen_tokens() {
        assertEquals(WDSize.avatarLg, WDAssigneePickerGeometry.avatarDiameter(WDAssigneePickerSize.Standard))
        assertEquals(WDSize.avatarMd, WDAssigneePickerGeometry.avatarDiameter(WDAssigneePickerSize.Compact))
        assertEquals(WDSize.controlLg, WDAssigneePickerGeometry.slotDiameter(WDAssigneePickerSize.Standard))
        assertEquals(WDSize.controlMd, WDAssigneePickerGeometry.slotDiameter(WDAssigneePickerSize.Compact))
        assertEquals(WDSpacing.s4, WDAssigneePickerGeometry.slotSpacing)
        assertEquals(WDSize.avatarRing, WDAssigneePickerGeometry.ringWidth)
        assertEquals(52f, WDAssigneePickerGeometry.slotDiameter(WDAssigneePickerSize.Standard).value, 0f)
        assertEquals(44f, WDAssigneePickerGeometry.slotDiameter(WDAssigneePickerSize.Compact).value, 0f)
        assertTrue(WDSize.touchTargetMin.value >= 48f)
    }

    @Test
    fun max_six_overflow_and_initial_window() {
        assertEquals(6, WDAssigneePickerContract.MAX_VISIBLE)
        assertEquals(3, WDAssigneePickerEntryCount(9))
        assertEquals(6, WDAssigneePickerGeometry.visibleCount(9))
        assertEquals(3, WDAssigneePickerGeometry.overflowCount(9))
        assertEquals(0, WDAssigneePickerGeometry.overflowCount(6))
        assertEquals(0, WDAssigneePickerGeometry.initialWindowStart(2, 9))
        assertEquals(3, WDAssigneePickerGeometry.initialWindowStart(8, 9))
        assertEquals(0, WDAssigneePickerGeometry.initialWindowStart(null, 9))
        assertNull(WDAssigneePickerGeometry.initialWindowStart(null, 3).takeIf { it != 0 })
    }

    @Test
    fun single_tap_rules_and_multi_toggle() {
        assertTrue(WDAssigneePickerSelection.shouldSelectSingle(null, "a"))
        assertFalse(WDAssigneePickerSelection.shouldSelectSingle("a", "a"))
        assertTrue(WDAssigneePickerSelection.shouldSelectSingle("a", "b"))
        assertEquals(setOf("a"), WDAssigneePickerSelection.toggledMulti(emptySet(), "a"))
        assertEquals(emptySet<String>(), WDAssigneePickerSelection.toggledMulti(setOf("a"), "a"))
        assertEquals(setOf("a", "b"), WDAssigneePickerSelection.toggledMulti(setOf("a"), "b"))
    }

    @Test
    fun value_types_keep_defaults_and_equality() {
        val avatar = WDAvatarValue.label("妈")
        val item = WDAssigneePickerItem("u-1", avatar, "妈妈")
        assertEquals("u-1", item.id)
        assertEquals(avatar, item.avatar)
        assertEquals("妈妈", item.accessibilityLabel)
        assertNull(item.name)
        assertTrue(item.isEnabled)
        assertNull(item.unavailableReason)
        assertEquals(item, WDAssigneePickerItem("u-1", avatar, "妈妈"))

        val unassigned = WDAssigneePickerUnassigned("未指派", "未指派，单选按钮")
        assertEquals("未指派", unassigned.label)
        assertEquals("未指派，单选按钮", unassigned.accessibilityLabel)
    }

    @Test
    fun disabled_item_stays_in_tree_and_source_uses_no_material3_or_resources() {
        val disabled = item("u-2", enabled = false)
        assertFalse(disabled.isEnabled)
        assertEquals("unavailable-u-2", disabled.unavailableReason)
        sources().forEach { file ->
            val text = file.readText()
            assertFalse(file.name, text.contains("androidx.compose.material3"))
            assertFalse(file.name, text.contains("R.string."))
            assertFalse(file.name, Regex("""Color\(0x""").containsMatchIn(text))
            assertFalse(file.name, Regex("""(^|[^A-Za-z0-9_.])[0-9]+(?:\.[0-9]+)?\.(?:dp|sp|em)\b""").containsMatchIn(text))
        }
        val body = sources().first { it.name == "WDAssigneePicker.kt" }.readText()
        assertTrue(body.contains("contentDescription = item.accessibilityLabel"))
        assertTrue(body.contains("if (item.isEnabled) this.selected = selected"))
        assertTrue(body.contains("if (item.isEnabled)"))
        assertTrue(body.contains("haptics.toggle()"))
        assertTrue(body.contains("onSelectionChange(null)"))
        assertTrue(body.contains("rememberWDMotionScale()"))
        assertTrue(body.contains("TextOverflow.Ellipsis"))
        assertTrue(body.contains("listState.scrollToItem(windowStart)"))
        assertTrue(body.contains("animateLazyScrollToSelection(listState, windowStart)"))
        assertTrue(body.contains("widthIn(min = WDSize.touchTargetMin)"))
    }

    private fun WDAssigneePickerEntryCount(total: Int) = WDAssigneePickerGeometry.overflowCount(total)
}
