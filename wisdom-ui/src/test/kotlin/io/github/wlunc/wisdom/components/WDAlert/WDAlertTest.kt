package io.github.wlunc.wisdom.components.WDAlert

import io.github.wlunc.wisdom.components.primitives.WDAlert.WDAlertAction
import io.github.wlunc.wisdom.components.primitives.WDAlert.WDAlertActionRole
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

class WDAlertTest {
    private fun src(name: String): String = File(
        "src/main/kotlin/io/github/wlunc/wisdom/components/primitives/WDAlert/$name",
    ).readText()

    @Test
    fun frozenSignatureWithPresented() {
        val signature = src("WDAlert.kt").substringAfter("public fun WDAlert(").substringBefore(") {")
        val expected = listOf(
            "presented: Boolean", "onDismissRequest: () -> Unit", "title: String",
            "message: String? = null", "actions: List<WDAlertAction> = emptyList()",
            "onDismiss: (() -> Unit)? = null", "modifier: Modifier = Modifier",
            "content: (@Composable () -> Unit)? = null",
        )
        expected.forEach { assertTrue("missing $it", signature.contains(it)) }
    }

    @Test
    fun roleCasesMatchContractOrder() {
        assertEquals(
            listOf("default", "cancel", "destructive"),
            WDAlertActionRole.entries.map { it.name.lowercase() },
        )
        val action = WDAlertAction("ok", WDAlertActionRole.Cancel) {}
        assertEquals("ok", action.label)
        assertEquals(WDAlertActionRole.Cancel, action.role)
    }

    @Test
    fun noBarePreviewM3OrText() {
        val all = listOf("WDAlert.kt", "WDAlertAction.kt").map { src(it) }.joinToString("\n")
        assertFalse(all.contains("@Preview"))
        assertFalse(all.contains("androidx.compose.material3"))
        assertFalse(all.contains("Color(0x"))
        assertFalse(all.contains("stringResource"))
        assertFalse(Regex("""(?<![A-Za-z0-9_.])\d+(?:\.\d+)?\.(?:dp|sp)\b""").containsMatchIn(all))
    }
}
