package io.github.wlunc.wisdom.components.primitives.WDBottomSheet

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import io.github.wlunc.wisdom.foundation.generated.WDRadius
import io.github.wlunc.wisdom.foundation.generated.WDSpacing
import io.github.wlunc.wisdom.foundation.generated.WDType
import io.github.wlunc.wisdom.foundation.layout.LocalLayoutMetrics
import io.github.wlunc.wisdom.foundation.layout.wdSystemGestureExclusion
import io.github.wlunc.wisdom.foundation.layout.wdTouchTarget
import io.github.wlunc.wisdom.foundation.theme.WDTheme
import io.github.wlunc.wisdom.foundation.typography.toTextStyle

/** WDBottomSheet 主入口（签名 = M4 冻结文档 §2.4；C-15 #26 受控值 presented）。 */
@Composable
public fun WDBottomSheet(
    presented: Boolean,
    onDismissRequest: () -> Unit,
    content: @Composable () -> Unit,
    modifier: Modifier = Modifier,
    detents: WDBottomSheetDetents = WDBottomSheetDetents.All,
    initialDetent: WDBottomSheetDetent = WDBottomSheetDetent.Half,
    interactiveDismissDisabled: Boolean = false,
    title: String? = null,
    closeButtonAccessibilityLabel: String,
    onCloseButtonTap: (() -> Unit)? = null,
    onDismiss: (() -> Unit)? = null,
    footer: (@Composable () -> Unit)? = null,
) {
    if (!presented) return
    // P3 横版：只读 metrics（widthClass / sheet.maxWidth），组件不再按屏幕宽自行判断。
    val metrics = LocalLayoutMetrics.current
    val panelWidth = WDBottomSheetMetrics.panelWidth(metrics.containerWidth, metrics)
    val sheetWidthModifier = if (panelWidth != null) {
        Modifier.width(panelWidth)
    } else {
        // 未注入适配层：保持旧 1.1 行为（通栏 + 上限 480），像素不变。
        Modifier.fillMaxWidth().widthIn(max = WDBottomSheetGeometry.maxWidth)
    }
    val sheetShape = RoundedCornerShape(
        topStart = WDBottomSheetGeometry.cornerRadius,
        topEnd = WDBottomSheetGeometry.cornerRadius,
        bottomStart = WDRadius.xs,
        bottomEnd = WDRadius.xs,
    )
    val resolvedDetent = WDBottomSheetGeometry.resolveInitial(detents, initialDetent)
    val scrimDismiss = @Composable {
        Modifier.fillMaxSize().clickable(
            enabled = !interactiveDismissDisabled,
            role = Role.Button,
            onClick = {
                onDismissRequest()
                onDismiss?.invoke()
            },
        )
    }
    Box(
        modifier = modifier.fillMaxSize().semantics(mergeDescendants = true) {},
        contentAlignment = Alignment.BottomCenter,
    ) {
        Box(modifier = scrimDismiss().background(WDTheme.colors.fillField).clearAndSetSemantics {})
        Column(
            modifier = sheetWidthModifier
                .clip(sheetShape)
                .background(WDTheme.colors.surfaceCardSolid)
                .padding(horizontal = WDSpacing.s5)
                .padding(bottom = WDSpacing.s5),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Spacer(modifier = Modifier.height(WDBottomSheetGeometry.handleTopOffset))
            Box(
                modifier = Modifier
                    .width(WDBottomSheetGeometry.handleWidth)
                    .height(WDBottomSheetGeometry.handleHeight)
                    .clip(RoundedCornerShape(WDRadius.full))
                    .background(WDTheme.colors.borderHairlineStrong)
                    .wdSystemGestureExclusion()
                    .clearAndSetSemantics {},
            )
            if (title != null || onCloseButtonTap != null) {
                Box(modifier = Modifier.fillMaxWidth().padding(top = WDSpacing.s5)) {
                    if (title != null) {
                        BasicText(
                            text = title,
                            style = WDType.headline.toTextStyle().copy(color = WDTheme.colors.textPrimary),
                            modifier = Modifier.align(Alignment.CenterStart),
                        )
                    }
                    if (onCloseButtonTap != null) {
                        BasicText(
                            text = closeButtonAccessibilityLabel,
                            style = WDType.footnote.toTextStyle().copy(color = WDTheme.colors.textBrand),
                            modifier = Modifier
                                .align(Alignment.CenterEnd)
                                .wdTouchTarget()
                                .clickable(role = Role.Button) { onCloseButtonTap() }
                                .semantics { contentDescription = closeButtonAccessibilityLabel },
                        )
                    }
                }
            }
            Box(modifier = Modifier.fillMaxWidth()) { content() }
            if (footer != null) {
                Spacer(modifier = Modifier.height(WDSpacing.s5))
                Box(modifier = Modifier.fillMaxWidth()) { footer() }
            }
        }
    }
}
