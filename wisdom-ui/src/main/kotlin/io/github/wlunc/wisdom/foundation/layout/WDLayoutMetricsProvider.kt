package io.github.wlunc.wisdom.foundation.layout

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.content.res.Configuration
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.isSpecified
import androidx.window.layout.WindowInfoTracker
import androidx.window.layout.WindowLayoutInfo
import io.github.wlunc.wisdom.foundation.generated.WDBreakpoint
import io.github.wlunc.wisdom.foundation.generated.WDContentMaxWidth
import io.github.wlunc.wisdom.foundation.generated.WDPaneListWidth
import io.github.wlunc.wisdom.foundation.generated.WDSize
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.emptyFlow

/**
 * 横版适配层入口：把只读 [WDLayoutMetrics] 通过 [LocalLayoutMetrics] 下发。
 *
 * 订阅三路信号，任一变化都会重算并重新下发 metrics：
 * 1. `LocalConfiguration`（方向 / 配置变更）；
 * 2. 容器实测宽高（`BoxWithConstraints`，唯一断点真源）；
 * 3. `WindowInfoTracker.windowLayoutInfo`（分屏 / 折叠等窗口布局变化；只做订阅，
 *    不参与断点，铰链语义按 design D6 留待后续【未验证】项）。
 *
 * **边界**：
 * - 组件 MUST 只读 [LocalLayoutMetrics]，MUST NOT 再调 `WindowSizeClass`/`calculateWindowSizeClass`；
 * - 适配层 MUST 挂在页面根（容器宽 = 页面宽）；未挂载时默认竖屏 Compact，旧 1.1 页面不变；
 * - 不写 Environment 之外的状态、不新增组件默认参数。
 *
 * @param modifier 传给 `BoxWithConstraints` 的修饰符；容器宽 = 该 scope 的 `maxWidth`。
 * @param content 页面内容，在整个子树内可读 [LocalLayoutMetrics]。
 */
@Composable
public fun WDProvideLayoutMetrics(
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    val context = LocalContext.current
    val activity = remember(context) { context.wdFindActivity() }
    val windowLayoutInfo: Flow<WindowLayoutInfo> = remember(activity) {
        if (activity == null) {
            emptyFlow()
        } else {
            // 预览 / JVM 单测等没有窗口后端的宿主：降级为不订阅，metrics 仍由配置与容器宽驱动。
            runCatching { WindowInfoTracker.getOrCreate(activity).windowLayoutInfo(activity) }
                .getOrElse { emptyFlow() }
        }
    }
    WDProvideLayoutMetrics(
        windowLayoutInfo = windowLayoutInfo,
        modifier = modifier,
        content = content,
    )
}

/**
 * 内部注入入口：窗口布局信息以 [Flow] 注入，供 JVM/Robolectric 测试验证订阅确实驱动
 * metrics 刷新；公开 API 不暴露 `androidx.window` 类型（G9 白名单）。
 */
@Composable
internal fun WDProvideLayoutMetrics(
    windowLayoutInfo: Flow<WindowLayoutInfo>,
    modifier: Modifier = Modifier,
    onWindowLayoutInfo: (WindowLayoutInfo) -> Unit = {},
    content: @Composable () -> Unit,
) {
    val configuration = LocalConfiguration.current
    val latestWindowLayoutInfo by produceState<WindowLayoutInfo?>(initialValue = null) {
        try {
            windowLayoutInfo.collect { value = it }
        } catch (cancelled: CancellationException) {
            throw cancelled
        } catch (_: Throwable) {
            // 宿主没有可用的窗口后端（预览 / 非 Android 运行环境）：保持未订阅，不阻塞渲染。
        }
    }
    LaunchedEffect(latestWindowLayoutInfo) {
        latestWindowLayoutInfo?.let(onWindowLayoutInfo)
    }
    BoxWithConstraints(modifier) {
        val metrics = remember(configuration, maxWidth, maxHeight, latestWindowLayoutInfo) {
            wdComputeLayoutMetrics(configuration, maxWidth, maxHeight)
        }
        CompositionLocalProvider(LocalLayoutMetrics provides metrics) {
            content()
        }
    }
}

/**
 * 由配置与容器实测宽高计算 metrics（纯函数，便于三档断点单测）。
 *
 * 断点真源 = 容器宽；方向优先取 [Configuration.orientation]（Android 的窗口配置方向），
 * 配置未定义时退回容器宽高比。容器宽无界（Unspecified/Infinity）时按 Compact 处理，
 * 避免在横向滚动容器里误触发两栏。
 */
internal fun wdComputeLayoutMetrics(
    configuration: Configuration,
    containerWidth: Dp,
    containerHeight: Dp,
): WDLayoutMetrics {
    val measuredWidth = if (containerWidth.isSpecified && containerWidth.value.isFinite()) {
        containerWidth
    } else {
        Dp(0f)
    }
    val measuredHeight = if (containerHeight.isSpecified && containerHeight.value.isFinite()) {
        containerHeight
    } else {
        Dp(0f)
    }
    val widthDp = measuredWidth.value.takeIf { it.isFinite() } ?: 0f
    val heightDp = measuredHeight.value.takeIf { it.isFinite() } ?: 0f
    val widthClass = when {
        widthDp < WDBreakpoint.regularMin.value -> WDWidthClass.Compact
        widthDp < WDBreakpoint.expandedMin.value -> WDWidthClass.Regular
        else -> WDWidthClass.Expanded
    }
    val orientation = when (configuration.orientation) {
        Configuration.ORIENTATION_LANDSCAPE -> WDOrientation.Landscape
        Configuration.ORIENTATION_PORTRAIT -> WDOrientation.Portrait
        else -> if (widthDp > heightDp) WDOrientation.Landscape else WDOrientation.Portrait
    }
    val contentMaxWidth = if (widthClass == WDWidthClass.Expanded) {
        WDContentMaxWidth.expanded
    } else {
        WDContentMaxWidth.compact
    }
    val paneWidth = WDPaneListWidth.defaultWidth.coerceIn(
        WDPaneListWidth.min,
        WDPaneListWidth.max,
    )
    val navTitleMode = if (orientation == WDOrientation.Landscape || widthClass != WDWidthClass.Compact) {
        WDNavigationTitleMode.Inline
    } else {
        WDNavigationTitleMode.CallerDefault
    }
    return WDLayoutMetrics(
        widthClass = widthClass,
        orientation = orientation,
        containerWidth = measuredWidth,
        contentMaxWidth = contentMaxWidth,
        paneWidth = paneWidth,
        navTitleMode = navTitleMode,
        tabBarLayout = WDTabBarLayout.BottomEqualWidth,
        sheetMaxWidth = WDSize.sheetMaxWidth,
        alertMaxWidth = WDLandscapeTokens.ALERT_MAX_WIDTH.dp,
        // P2：Android 的系统栏 insets 订阅受 G10 约束（只允许 6 个栏/弹层组件读取 insets），
        // 安全区登记在 2.7/3.2，当前一律 0，标【未验证】。
        safeAreaHorizontal = Dp(0f),
        safeAreaBottom = Dp(0f),
    )
}

/** 从 Compose 的 Context 链里取 Activity；非 Activity 宿主（预览 / 纯 JVM）返回 null。 */
internal fun Context.wdFindActivity(): Activity? {
    var current: Context? = this
    while (current is ContextWrapper) {
        if (current is Activity) return current
        current = current.baseContext
    }
    return current as? Activity
}
