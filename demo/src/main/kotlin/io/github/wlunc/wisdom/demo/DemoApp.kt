package io.github.wlunc.wisdom.demo

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import io.github.wlunc.wisdom.demo.theme.DemoIcons
import io.github.wlunc.wisdom.foundation.theme.WDTheme

/** Gallery composable root; scheme 切换触发重组，不重启 Activity/进程。 */
@Composable
public fun DemoApp(modifier: Modifier = Modifier) {
    var darkTheme by rememberSaveable { mutableStateOf(false) }
    WDTheme(
        darkTheme = darkTheme,
        icons = DemoIcons.iconSet,
    ) {
        DemoRoot(
            darkTheme = darkTheme,
            onSchemeChange = { darkTheme = it },
            modifier = modifier,
        )
    }
}
