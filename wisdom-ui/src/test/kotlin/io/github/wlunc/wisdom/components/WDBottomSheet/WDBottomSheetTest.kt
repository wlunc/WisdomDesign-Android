package io.github.wlunc.wisdom.components.WDBottomSheet

import io.github.wlunc.wisdom.components.primitives.WDBottomSheet.WDBottomSheetDetent
import io.github.wlunc.wisdom.components.primitives.WDBottomSheet.WDBottomSheetDetents
import io.github.wlunc.wisdom.components.primitives.WDBottomSheet.WDBottomSheetGeometry
import io.github.wlunc.wisdom.components.primitives.WDBottomSheet.WDBottomSheetState
import io.github.wlunc.wisdom.components.primitives.WDBottomSheet.WDBottomSheetVisualState
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

class WDBottomSheetTest {
    private fun src(name: String): String = File(
        "src/main/kotlin/io/github/wlunc/wisdom/components/primitives/WDBottomSheet/$name",
    ).readText()

    private fun allSrc(): List<String> = listOf(
        "WDBottomSheet.kt", "WDBottomSheetDetent.kt", "WDBottomSheetGeometry.kt",
        "WDBottomSheetState.kt",
    ).map { src(it) }

    @Test
    fun frozenMainSignatureAndPresentedC15() {
        val signature = src("WDBottomSheet.kt")
            .substringAfter("public fun WDBottomSheet(").substringBefore(") {")
        val expected = listOf(
            "presented: Boolean", "onDismissRequest: () -> Unit", "content: @Composable () -> Unit",
            "modifier: Modifier = Modifier", "detents: WDBottomSheetDetents = WDBottomSheetDetents.All",
            "initialDetent: WDBottomSheetDetent = WDBottomSheetDetent.Half",
            "interactiveDismissDisabled: Boolean = false", "title: String? = null",
            "closeButtonAccessibilityLabel: String", "onCloseButtonTap: (() -> Unit)? = null",
            "onDismiss: (() -> Unit)? = null", "footer: (@Composable () -> Unit)? = null",
        )
        expected.forEach { assertTrue("missing $it", signature.contains(it)) }
        assertEquals(expected.map { it.substringBefore(":").trim() }, signatureNames(signature))
        assertTrue(signature.contains("presented: Boolean"))
    }

    @Test
    fun detentsAndDetentCasesAreComplete() {
        assertEquals(listOf("half", "large"), WDBottomSheetDetent.entries.map { it.name.lowercase() })
        val all = allSrc().joinToString("\n")
        assertTrue(all.contains("data object All"))
        assertTrue(all.contains("data class Fixed"))
        assertTrue(all.contains("WDBottomSheetDetents.All"))
        assertEquals(WDBottomSheetDetent.entries.toSet(), WDBottomSheetDetents.All.available)
        assertEquals(setOf(WDBottomSheetDetent.Large), WDBottomSheetDetents.Fixed(WDBottomSheetDetent.Large).available)
    }

    @Test
    fun frozenGeometryUsesTokens() {
        assertEquals(0.5f, WDBottomSheetDetent.Half.fraction, 0f)
        assertEquals(0.92f, WDBottomSheetDetent.Large.fraction, 0f)
        val s = src("WDBottomSheetGeometry.kt")
        listOf("WDSize.sheetMaxWidth", "WDSize.sheetCornerRadius", "WDSize.sheetHandleWidth",
            "WDSize.sheetHandleHeight", "WDSize.sheetHandleTopOffset").forEach {
            assertTrue("missing $it", s.contains(it))
        }
        val main = src("WDBottomSheet.kt")
        assertTrue(main.contains("WDBottomSheetGeometry.handleWidth"))
        assertTrue(main.contains("WDBottomSheetGeometry.cornerRadius"))
    }

    @Test
    fun stateNamingSaverAndFallback() {
        val all = allSrc().joinToString("\n")
        assertTrue(all.contains("class WDBottomSheetState"))
        assertTrue(all.contains("public fun saver()"))
        assertTrue(all.contains("rememberWDBottomSheetState"))
        assertFalse(Regex("WDSheet[A-Za-z]*").containsMatchIn(all))
        val state = WDBottomSheetState(WDBottomSheetDetent.Half, WDBottomSheetDetent.Large)
        assertEquals(WDBottomSheetDetent.Large, state.currentDetent)
        assertTrue(state.isAt(WDBottomSheetDetent.Large))
        assertEquals(WDBottomSheetDetent.Large, WDBottomSheetGeometry.resolveInitial(
            WDBottomSheetDetents.Fixed(WDBottomSheetDetent.Large), WDBottomSheetDetent.Half,
        ))
    }

    @Test
    fun u6StatePriority() {
        val all = WDBottomSheetVisualState(disabled = true, loading = true, pressed = true, focused = true, hovered = true)
        assertEquals("Disabled", all.visible.name)
        assertEquals("Loading", WDBottomSheetVisualState(loading = true, pressed = true).visible.name)
        assertEquals("Pressed", WDBottomSheetVisualState(pressed = true, focused = true).visible.name)
        assertEquals("Focused", WDBottomSheetVisualState(focused = true, hovered = true).visible.name)
        assertEquals("Hover", WDBottomSheetVisualState(hovered = true).visible.name)
        assertEquals("Default", WDBottomSheetVisualState().visible.name)
    }

    @Test
    fun noPreviewNoM3NoBareTokens() {
        val all = allSrc().joinToString("\n")
        assertFalse(all.contains("@Preview"))
        assertFalse(all.contains("androidx.compose.material3"))
        assertFalse(all.contains("Color(0x"))
        assertFalse(Regex("""(?<![A-Za-z0-9_.])\d+(?:\.\d+)?\.(?:dp|sp)\b""").containsMatchIn(all))
    }

    private fun signatureNames(signature: String): List<String> = signature
        .lines().map { it.trim().substringBefore(":").removePrefix("public fun WDBottomSheet(").trim() }
        .filter { it.isNotEmpty() && it != ")" }
}
