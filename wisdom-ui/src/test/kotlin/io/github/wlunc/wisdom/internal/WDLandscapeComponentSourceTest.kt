package io.github.wlunc.wisdom.internal

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

/**
 * P3 横版 8 组件的源码约束（openspec add-landscape-layout-support / tasks 3.2 Android 半）：
 * - 每个适配组件只读 [LocalLayoutMetrics]（P3 组件矩阵的 8 行 / 9 个文件）；
 * - 组件内不得再读 LocalConfiguration / BoxWithConstraints / WindowSizeClass（第二宽度真源）；
 * - 组件层不得引 androidx.window 或 material3（G1/G9 口径）。
 */
class WDLandscapeComponentSourceTest {
    private val componentFiles: List<String> = listOf(
        "io/github/wlunc/wisdom/components/composites/WDNavigationBar/WDNavigationBar.kt",
        "io/github/wlunc/wisdom/components/composites/WDTabBar/WDTabBar.kt",
        "io/github/wlunc/wisdom/components/composites/WDFormRow/WDFormRow.kt",
        "io/github/wlunc/wisdom/components/primitives/WDBottomSheet/WDBottomSheet.kt",
        "io/github/wlunc/wisdom/components/primitives/WDAlert/WDAlert.kt",
        "io/github/wlunc/wisdom/components/primitives/WDListRow/WDListRow.kt",
        "io/github/wlunc/wisdom/components/primitives/WDListSection/WDListSection.kt",
        "io/github/wlunc/wisdom/components/primitives/WDCard/WDCard.kt",
        "io/github/wlunc/wisdom/components/primitives/WDEmptyState/WDEmptyState.kt",
    )

    /** 去掉注释后再扫，避免 KDoc 的「不读/禁止」说明被误判为代码引用。 */
    private fun code(relative: String): String =
        File("src/main/kotlin/$relative").readText()
            .replace(Regex("""/\*[\s\S]*?\*/"""), "")
            .replace(Regex("""//[^\n]*"""), "")

    @Test
    fun `8 组件只读 LocalLayoutMetrics`() {
        componentFiles.forEach { relative ->
            assertTrue(
                "缺少 LocalLayoutMetrics 读取：$relative",
                code(relative).contains("LocalLayoutMetrics.current"),
            )
        }
    }

    @Test
    fun `组件内不再有第二宽度真源`() {
        componentFiles.forEach { relative ->
            val source = code(relative)
            listOf("LocalConfiguration", "BoxWithConstraints", "WindowSizeClass", "calculateWindowSizeClass")
                .forEach { forbidden ->
                    assertFalse(
                        "$relative 不得再读 $forbidden",
                        source.contains(forbidden),
                    )
                }
        }
    }

    @Test
    fun `组件层不引 androidx window 或 material3`() {
        componentFiles.forEach { relative ->
            val source = code(relative)
            assertFalse(relative, source.contains("androidx.window"))
            assertFalse(relative, source.contains("androidx.compose.material3"))
        }
    }

    @Test
    fun `矩阵 8 行映射到 9 个组件文件`() {
        // 8 行矩阵 = 导航 / Tab / Sheet / Alert / ListSection+ListRow / Form / Card / EmptyState；
        // ListSection 与 ListRow 各一个文件，共 9 个。
        assertEquals(9, componentFiles.size)
    }
}
