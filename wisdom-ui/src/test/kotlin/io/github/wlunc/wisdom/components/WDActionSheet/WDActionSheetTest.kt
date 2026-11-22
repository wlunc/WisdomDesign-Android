package io.github.wlunc.wisdom.components.WDActionSheet

import io.github.wlunc.wisdom.components.primitives.WDActionSheet.WDActionSheetItem
import io.github.wlunc.wisdom.components.primitives.WDActionSheet.WDActionSheetItemRole
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

class WDActionSheetTest {
    private fun src(name: String): String = File(
        "src/main/kotlin/io/github/wlunc/wisdom/components/primitives/WDActionSheet/$name",
    ).readText()

    @Test
    fun frozenSignatureWithPresented() {
        val signature = src("WDActionSheet.kt").substringAfter("public fun WDActionSheet(").substringBefore(") {")
        val expected = listOf(
            "presented: Boolean", "onDismissRequest: () -> Unit", "items: List<WDActionSheetItem>",
            "onSelect: (WDActionSheetItem.ID) -> Unit", "modifier: Modifier = Modifier",
            "title: String? = null", "message: String? = null", "onCancel: (() -> Unit)? = null",
        )
        expected.forEach { assertTrue("missing $it", signature.contains(it)) }
    }

    @Test
    fun roleCasesMatchContractOrder() {
        assertEquals(
            listOf("default", "destructive", "cancel"),
            WDActionSheetItemRole.entries.map { it.name.lowercase() },
        )
        val item = WDActionSheetItem(WDActionSheetItem.ID("id"), "label", WDActionSheetItemRole.Destructive)
        assertEquals("id", item.id.value)
        assertEquals(WDActionSheetItemRole.Destructive, item.role)
    }

    @Test
    fun noBarePreviewM3OrText() {
        val all = listOf("WDActionSheet.kt", "WDActionSheetItem.kt").map { src(it) }.joinToString("\n")
        assertFalse(all.contains("@Preview"))
        assertFalse(all.contains("androidx.compose.material3"))
        assertFalse(all.contains("Color(0x"))
        assertFalse(all.contains("stringResource"))
        assertFalse(Regex("""(?<![A-Za-z0-9_.])\d+(?:\.\d+)?\.(?:dp|sp)\b""").containsMatchIn(all))
    }
}
