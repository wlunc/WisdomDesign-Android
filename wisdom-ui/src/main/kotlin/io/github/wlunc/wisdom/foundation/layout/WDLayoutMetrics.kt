package io.github.wlunc.wisdom.foundation.layout

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.ProvidableCompositionLocal
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.isSpecified
import io.github.wlunc.wisdom.foundation.generated.WDContentMaxWidth
import io.github.wlunc.wisdom.foundation.generated.WDPaneListWidth
import io.github.wlunc.wisdom.foundation.generated.WDSize

/**
 * 容器宽档位（U 令牌 `breakpoint.*`，09-layout §5.5.5）：
 * Compact < 428、Regular 428–743、Expanded ≥ 744，全部按容器实测宽计算。
 * 组件不得再用屏幕宽 / 设备型号 / `WindowSizeClass` 做二次判断。
 */
public enum class WDWidthClass { Compact, Regular, Expanded }

/** 容器方向（设计期元数据；运行时以 [WDLayoutMetrics.orientation] 为唯一值）。 */
public enum class WDOrientation { Portrait, Landscape }

/**
 * 导航标题形态（09-layout §5.5.1）：横屏或 widthClass ≥ regular 时适配层写 [Inline]；
 * [CallerDefault] 表示不强制，沿用调用方 `WDNavigationBarMode`。
 */
public enum class WDNavigationTitleMode { CallerDefault, Inline }

/** Tab 栏形态（09-layout §5.5.1）：MVP 恒为底部等宽，不产出侧轨（侧轨【未验证】）。 */
public enum class WDTabBarLayout { BottomEqualWidth }

/**
 * 只读布局度量（openspec change add-landscape-layout-support / design D6）。
 *
 * 写入方 = 适配层 [WDProvideLayoutMetrics]（订阅 `LocalConfiguration`、`WindowInfoTracker` 与容器实测宽）；
 * 读取方 = 组件与 [WDListDetailContainer]。组件 MUST 只读，不得新增默认参数、不得再读窗口 size class。
 *
 * 字段口径与 iOS `WDLayoutMetrics` 对齐；未注入适配层时的默认值 = 竖屏 Compact
 * （[Default]，旧 1.1 页面像素与行为不变）。
 *
 * **P2 边界**：`safeAreaHorizontal/safeAreaBottom` 在 Android 侧恒为 0 —— 系统栏安全区读取受
 * G10（只有 6 个弹层/栏组件可碰 insets）约束，属 2.7/3.2 的登记项，标【未验证】。
 */
@Immutable
public class WDLayoutMetrics internal constructor(
    public val widthClass: WDWidthClass,
    public val orientation: WDOrientation,
    /** 容器实测宽（唯一断点真源）；未注入时 = 0（见 [isMeasured]）。 */
    public val containerWidth: Dp,
    /** 内容最大宽：compact/regular = 640、expanded = 720（令牌 `content.maxWidth.*`）。 */
    public val contentMaxWidth: Dp,
    /** list pane 宽：令牌 `pane.listWidth.default` = 320，夹在 min 320…max 360。 */
    public val paneWidth: Dp,
    public val navTitleMode: WDNavigationTitleMode,
    public val tabBarLayout: WDTabBarLayout,
    /** 弹层居中卡片上限 = U 令牌 `size.sheet.max-width` 480。 */
    public val sheetMaxWidth: Dp,
    /** Alert 居中定宽：F 键 `alert.maxWidth` = 270。 */
    public val alertMaxWidth: Dp,
    /** 横向安全区；Android P2 恒 0（见类注释，【未验证】）。 */
    public val safeAreaHorizontal: Dp,
    /** 底部安全区；Android P2 恒 0（见类注释，【未验证】）。 */
    public val safeAreaBottom: Dp,
) {
    override fun equals(other: Any?): Boolean = other is WDLayoutMetrics &&
        other.widthClass == widthClass &&
        other.orientation == orientation &&
        other.containerWidth == containerWidth &&
        other.contentMaxWidth == contentMaxWidth &&
        other.paneWidth == paneWidth &&
        other.navTitleMode == navTitleMode &&
        other.tabBarLayout == tabBarLayout &&
        other.sheetMaxWidth == sheetMaxWidth &&
        other.alertMaxWidth == alertMaxWidth &&
        other.safeAreaHorizontal == safeAreaHorizontal &&
        other.safeAreaBottom == safeAreaBottom

    override fun hashCode(): Int {
        var result = widthClass.hashCode()
        result = 31 * result + orientation.hashCode()
        result = 31 * result + containerWidth.hashCode()
        result = 31 * result + contentMaxWidth.hashCode()
        result = 31 * result + paneWidth.hashCode()
        result = 31 * result + navTitleMode.hashCode()
        result = 31 * result + tabBarLayout.hashCode()
        result = 31 * result + sheetMaxWidth.hashCode()
        result = 31 * result + alertMaxWidth.hashCode()
        result = 31 * result + safeAreaHorizontal.hashCode()
        result = 31 * result + safeAreaBottom.hashCode()
        return result
    }

    override fun toString(): String =
        "WDLayoutMetrics(widthClass=$widthClass, orientation=$orientation, containerWidth=$containerWidth, " +
            "contentMaxWidth=$contentMaxWidth, paneWidth=$paneWidth, navTitleMode=$navTitleMode, " +
            "tabBarLayout=$tabBarLayout, sheetMaxWidth=$sheetMaxWidth, alertMaxWidth=$alertMaxWidth, " +
            "safeAreaHorizontal=$safeAreaHorizontal, safeAreaBottom=$safeAreaBottom)"

    public companion object {
        /** 未注入适配层时的默认值 = 竖屏 Compact；1.1 页面行为与像素不变。 */
        public val Default: WDLayoutMetrics = WDLayoutMetrics(
            widthClass = WDWidthClass.Compact,
            orientation = WDOrientation.Portrait,
            containerWidth = Dp(0f),
            contentMaxWidth = WDContentMaxWidth.compact,
            paneWidth = WDPaneListWidth.defaultWidth,
            navTitleMode = WDNavigationTitleMode.CallerDefault,
            tabBarLayout = WDTabBarLayout.BottomEqualWidth,
            sheetMaxWidth = WDSize.sheetMaxWidth,
            alertMaxWidth = WDLandscapeTokens.ALERT_MAX_WIDTH.dp,
            safeAreaHorizontal = Dp(0f),
            safeAreaBottom = Dp(0f),
        )
    }
}

/**
 * 当前只读布局度量；默认 = [WDLayoutMetrics.Default]（竖屏 Compact）。
 * 组件只读本 Local，不得写、不得据此再调 `WindowSizeClass`。
 */
public val LocalLayoutMetrics: ProvidableCompositionLocal<WDLayoutMetrics> =
    staticCompositionLocalOf { WDLayoutMetrics.Default }

/**
 * 是否由适配层实测注入（默认值 `containerWidth == 0` = 未注入；与 iOS `isMeasured` 同口径）。
 *
 * 组件用它保护旧路径：未注入 ⇒ 不套横版新布局，旧 1.1 页面像素逐字节不变（design D10）。
 */
internal val WDLayoutMetrics.isMeasured: Boolean
    get() = containerWidth.isSpecified && containerWidth.value > 0f
