package io.github.wlunc.wisdom.internal

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

/**
 * 横版适配层的架构约束扫描（openspec add-landscape-layout-support / tasks 2.4、2.6）：
 * - 容器不再调用 `WindowSizeClass`（也不全库出现），断点真源只有 LocalLayoutMetrics；
 * - `androidx.window` 只出现在适配层（订阅/铰链），不参与断点、不透出公开 API；
 * - 分栏容器不自己量宽（不读 BoxWithConstraints/LocalConfiguration），避免第二真源；
 * - 新增 foundation 文件不碰 material3（G1/G9 口径）。
 */
class WDLandscapeSourceScanTest {
    /** 去掉注释后再扫，避免 KDoc 里「禁止/不读」这类说明文字被误判为代码引用。 */
    private fun codeOf(file: File): String = file.readText()
        .replace(Regex("""/\*[\s\S]*?\*/"""), "")
        .replace(Regex("""//[^\n]*"""), "")

    private fun mainSources(): List<File> =
        File("src/main/kotlin").walkTopDown()
            .filter { it.isFile && it.extension == "kt" }
            .toList()

    private fun source(relative: String): String = codeOf(File("src/main/kotlin/$relative"))

    @Test
    fun `全库不调用 WindowSizeClass`() {
        val hits = mainSources().filter { file ->
            val text = codeOf(file)
            text.contains("WindowSizeClass") || text.contains("calculateWindowSizeClass")
        }
        assertTrue("主源码不得出现 WindowSizeClass：${hits.map { it.name }}", hits.isEmpty())
    }

    @Test
    fun `androidx window 只出现在适配层`() {
        val hits = mainSources()
            .filter { codeOf(it).contains("androidx.window") }
            .map { it.name }
            .sorted()
        assertEquals(listOf("WDLayoutMetricsProvider.kt"), hits)
    }

    @Test
    fun `适配层之外不写 LocalLayoutMetrics`() {
        val hits = mainSources()
            .filter { codeOf(it).contains("LocalLayoutMetrics provides") }
            .map { it.name }
            .sorted()
        assertEquals(listOf("WDLayoutMetricsProvider.kt"), hits)
    }

    @Test
    fun `分栏容器不自己量宽`() {
        val container = source("io/github/wlunc/wisdom/foundation/layout/WDListDetailContainer.kt")
        assertTrue(container.contains("LocalLayoutMetrics"))
        assertFalse(container.contains("BoxWithConstraints"))
        assertFalse(container.contains("LocalConfiguration"))
        assertFalse(container.contains("WindowSizeClass"))
    }

    @Test
    fun `新增 foundation 文件不碰 material3`() {
        listOf(
            "io/github/wlunc/wisdom/foundation/layout/WDLayoutMetrics.kt",
            "io/github/wlunc/wisdom/foundation/layout/WDLayoutMetricsProvider.kt",
            "io/github/wlunc/wisdom/foundation/layout/WDLandscapeTokens.kt",
            "io/github/wlunc/wisdom/foundation/layout/WDListDetailContainer.kt",
        ).forEach { relative ->
            assertFalse(relative, source(relative).contains("androidx.compose.material3"))
        }
    }

    @Test
    fun `公开 API 基线不泄漏 androidx window 类型`() {
        val api = File("api/wisdom-ui.api").readText()
        assertFalse(api.contains("androidx/window"))
    }

    @Test
    fun `debug-only 测试只放 src-testDebug`() {
        // t12：Robolectric / Compose UI 测试与 golden fixtures 依赖 debugImplementation 的
        // ui-test-manifest，只能放 src/testDebug；src/test 保持纯 JVM，releaseUnitTest 才不会红。
        val shared = File("src/test/kotlin").walkTopDown()
            .filter { it.isFile && it.extension == "kt" }
            // 本护栏自身持有这些模式串，跳过自身。
            .filter { it.name != "WDLandscapeSourceScanTest.kt" }
            .toList()
        val rules = listOf(
            "RobolectricTestRunner",
            "io.github.wlunc.wisdom.golden",
            "createComposeRule",
            "createAndroidComposeRule",
        )
        val hits = shared.filter { file ->
            val body = file.readText()
            rules.any { body.contains(it) }
        }.map { it.name }
        assertTrue("debug-only 测试请放 src/testDebug，src/test 只留纯 JVM：$hits", hits.isEmpty())
    }
}
