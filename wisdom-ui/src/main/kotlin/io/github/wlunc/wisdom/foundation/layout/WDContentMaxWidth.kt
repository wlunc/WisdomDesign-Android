package io.github.wlunc.wisdom.foundation.layout

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.widthIn
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier

/**
 * 横版单列内容限宽（P3 组件通用；**内部**，不新增公开 API）。
 *
 * 口径对齐 iOS `WDContentMaxWidth`：只有适配层实测注入（[isMeasured]）时才生效——
 * - 未注入 ⇒ 不套新布局，旧 1.1 页面像素不变；
 * - 已注入 ⇒ 内容按 `contentMaxWidth`（compact/regular 640、expanded 720）限宽并水平居中。
 *
 * 分栏场景里 list pane 已被 [WDListDetailContainer] 固定为 pane 宽（默认 320 < 限宽）⇒
 * 本包装不改变几何：列表按 pane 限宽，不套整版 640/720。
 */
@Composable
internal fun WDContentMaxWidth(
    metrics: WDLayoutMetrics,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    if (!metrics.isMeasured) {
        Box(modifier = modifier) { content() }
        return
    }
    // 调用方 modifier（含 RowScope.weight 等父级数据）必须留在外层，否则会脱离父布局；
    // 外层撑满父宽并居中，内层负责内容限宽（content.maxWidth）。
    Box(modifier = modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
        Box(modifier = Modifier.widthIn(max = metrics.contentMaxWidth).fillMaxWidth()) {
            content()
        }
    }
}
