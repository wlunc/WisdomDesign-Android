package io.github.wlunc.wisdom.foundation.layout

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.isSpecified
import io.github.wlunc.wisdom.foundation.generated.WDPaneListWidth

/**
 * 布局形态（对应 Page Spec 1.2 的 `layoutVariant`，09-layout §5.5.3）：
 * [ListDetail] = 宽容器两栏、窄容器单列；[Single] = 显式退化，恒单列（不因变宽而升级）。
 */
public enum class WDListDetailVariant { Single, ListDetail }

/**
 * 只读分栏容器原语（openspec change add-landscape-layout-support / design D7；tasks 2.6）。
 *
 * 职责边界：
 * - **唯一宽度真源** = 适配层下发的 [LocalLayoutMetrics]（`containerWidth`）；容器内部不再量一次宽、
 *   不读 `WindowSizeClass`/`LocalConfiguration`，因此不会出现两套断点；
 * - 容器总宽 ≥ 840 且 [variant] = [WDListDetailVariant.ListDetail] 时两栏：list pane 固定
 *   [WDLayoutMetrics.paneWidth]（320，夹在 320–360），detail 占剩余且 ≥ 480；否则单列只渲染 list；
 * - **受控选中 + 回调**：[selection]/[onSelectionChange] 由宿主持有；list 插槽拿到同一对值，
 *   容器自身不保存选中、不 push、不接管导航或状态恢复，单列时的页面跳转归宿主；
 * - **空详情插槽**：两栏且未选中时渲染 [emptyDetail]（宿主应传 `WDEmptyState`），不留白、不自动跳页。
 *
 * 不进 38 个 canonical 组件枚举、不新增组件默认参数；容器自身单独建基线。
 *
 * 典型用法（Page Spec 1.2 `layoutVariant=listDetail`）：
 * ```
 * WDProvideLayoutMetrics {
 *     WDListDetailContainer(
 *         selection = selectedId,
 *         onSelectionChange = { selectedId = it },
 *         list = { selection, onSelectionChange -> ListSlot(selection, onSelectionChange) },
 *         detail = { id -> DetailSlot(id) },
 *         emptyDetail = { WDEmptyState(title = "未选择", message = "从左侧选择一项") },
 *     )
 * }
 * ```
 *
 * @param selection 宿主受控选中；null = 未选中。
 * @param onSelectionChange 宿主回调；容器只透传给 list 插槽，不自行改选中。
 * @param list 列表插槽；收到受控选中与回调，单列时全宽渲染。
 * @param detail 详情插槽；仅两栏且 [selection] 非 null 时以非空 id 渲染。
 * @param emptyDetail 空详情插槽；两栏且未选中时渲染（宿主传入 `WDEmptyState`）。
 * @param modifier 作用于容器根节点。
 * @param variant 显式布局形态；默认 [WDListDetailVariant.ListDetail]（是否两栏仍由宽度规则决定）。
 */
@Composable
public fun <ID> WDListDetailContainer(
    selection: ID?,
    onSelectionChange: (ID?) -> Unit,
    list: @Composable (selection: ID?, onSelectionChange: (ID?) -> Unit) -> Unit,
    detail: @Composable (selection: ID) -> Unit,
    emptyDetail: @Composable () -> Unit,
    modifier: Modifier = Modifier,
    variant: WDListDetailVariant = WDListDetailVariant.ListDetail,
) {
    val metrics = LocalLayoutMetrics.current
    val containerWidth = metrics.containerWidth
    val isTwoPane = variant == WDListDetailVariant.ListDetail &&
        containerWidth.isSpecified &&
        containerWidth >= WDLandscapeTokens.LIST_DETAIL_MIN_TOTAL_WIDTH.dp
    if (!isTwoPane) {
        Box(modifier = modifier.fillMaxSize()) {
            list(selection, onSelectionChange)
        }
        return
    }
    val paneWidth = wdResolveListPaneWidth(containerWidth, metrics.paneWidth)
    Row(modifier = modifier.fillMaxSize()) {
        Box(modifier = Modifier.width(paneWidth).fillMaxHeight()) {
            list(selection, onSelectionChange)
        }
        Box(modifier = Modifier.weight(1f).fillMaxHeight()) {
            if (selection != null) {
                detail(selection)
            } else {
                emptyDetail()
            }
        }
    }
}

/**
 * list pane 宽：取 metrics 的 paneWidth（令牌 default=320），夹在 320…360，
 * 并保证 detail pane ≥ 480（容器只在 ≥ 840 时两栏，正常不会触发兜底）。
 */
internal fun wdResolveListPaneWidth(containerWidth: Dp, preferredPaneWidth: Dp): Dp {
    val minWidth = WDPaneListWidth.min
    val clamped = preferredPaneWidth.coerceIn(minWidth, WDPaneListWidth.max)
    val maxForDetail = containerWidth - WDLandscapeTokens.DETAIL_PANE_MIN_WIDTH.dp
    return if (maxForDetail >= clamped) clamped else maxForDetail.coerceAtLeast(minWidth)
}
