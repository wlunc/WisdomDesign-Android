package io.github.wlunc.wisdom.demo

import androidx.activity.compose.BackHandler
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import io.github.wlunc.wisdom.demo.catalog.DemoComponentDetailView
import io.github.wlunc.wisdom.demo.catalog.DemoComponentEntry
import io.github.wlunc.wisdom.demo.catalog.DemoComponentListView
import io.github.wlunc.wisdom.demo.composition.DemoCompositionView
import io.github.wlunc.wisdom.demo.a11y.DemoAuditViewport

internal sealed interface DemoRoute {
    data object Catalog : DemoRoute
    data class Detail(val entry: DemoComponentEntry) : DemoRoute
    data object Theme : DemoRoute
    data object Audit : DemoRoute
    data class Composition(val scenarioId: String) : DemoRoute
}

/** 单 Activity 内部状态导航；非目录页 BackHandler 返回目录。 */
@Composable
public fun DemoRoot(
    darkTheme: Boolean = false,
    onSchemeChange: (Boolean) -> Unit = {},
    modifier: Modifier = Modifier,
) {
    // 规格要求普通 remember（DemoRoute 非可序列化，也不需要跨进程恢复）。
    var route by remember { mutableStateOf<DemoRoute>(DemoRoute.Catalog) }

    val onBack: () -> Unit = { route = DemoRoute.Catalog }

    BackHandler(enabled = route != DemoRoute.Catalog) { onBack() }

    when (val current = route) {
        DemoRoute.Catalog -> DemoComponentListView(
            onComponentClick = { route = DemoRoute.Detail(it) },
            onScenarioClick = { route = DemoRoute.Composition(it) },
            onThemeClick = { route = DemoRoute.Theme },
            modifier = modifier,
        )

        is DemoRoute.Detail -> DemoComponentDetailView(
            component = current.entry,
            onBack = onBack,
            modifier = modifier,
        )

        DemoRoute.Theme -> DemoThemeView(
            darkTheme = darkTheme,
            onSchemeChange = onSchemeChange,
            onBack = onBack,
            onAuditClick = { route = DemoRoute.Audit },
            modifier = modifier,
        )

        DemoRoute.Audit -> DemoAuditViewport(
            onBack = onBack,
            modifier = modifier,
        )

        is DemoRoute.Composition -> DemoCompositionView(
            scenarioId = current.scenarioId,
            onBack = onBack,
            modifier = modifier,
        )
    }
}
