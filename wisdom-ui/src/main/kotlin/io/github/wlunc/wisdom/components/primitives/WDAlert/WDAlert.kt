package io.github.wlunc.wisdom.components.primitives.WDAlert

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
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
import io.github.wlunc.wisdom.foundation.generated.WDRadius
import io.github.wlunc.wisdom.foundation.generated.WDSize
import io.github.wlunc.wisdom.foundation.generated.WDSpacing
import io.github.wlunc.wisdom.foundation.generated.WDType
import io.github.wlunc.wisdom.foundation.layout.LocalLayoutMetrics
import io.github.wlunc.wisdom.foundation.layout.isMeasured
import io.github.wlunc.wisdom.foundation.layout.wdTouchTarget
import io.github.wlunc.wisdom.foundation.theme.WDTheme
import io.github.wlunc.wisdom.foundation.typography.toTextStyle

/** WDAlert 主入口（签名 = M4 冻结文档 §2.3；C-15 #25 受控值 presented）。 */
@Composable
public fun WDAlert(
    presented: Boolean,
    onDismissRequest: () -> Unit,
    title: String,
    message: String? = null,
    actions: List<WDAlertAction> = emptyList(),
    onDismiss: (() -> Unit)? = null,
    modifier: Modifier = Modifier,
    content: (@Composable () -> Unit)? = null,
) {
    if (!presented) return
    // P3 横版：Alert 居中定宽（F 键 alert.maxWidth = 270），不随容器拉伸；
    // 未注入适配层时保持旧 1.1 上限（sheet.max-width），像素不变。
    val metrics = LocalLayoutMetrics.current
    val alertWidthModifier = if (metrics.isMeasured) {
        Modifier.width(metrics.alertMaxWidth)
    } else {
        Modifier.widthIn(max = WDSize.sheetMaxWidth)
    }
    Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(WDTheme.colors.fillField)
                .clickable(role = Role.Button, onClick = onDismissRequest)
                .clearAndSetSemantics {},
        )
        Column(
            modifier = alertWidthModifier
                .clip(RoundedCornerShape(WDRadius.xl))
                .background(WDTheme.colors.surfaceCardSolid)
                .padding(WDSpacing.s6),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            BasicText(title, style = WDType.title3.toTextStyle().copy(color = WDTheme.colors.textPrimary))
            if (message != null) {
                Spacer(modifier = Modifier.height(WDSpacing.s3))
                BasicText(message, style = WDType.body.toTextStyle().copy(color = WDTheme.colors.textSecondary))
            }
            if (content != null) {
                Spacer(modifier = Modifier.height(WDSpacing.s4))
                Box(modifier = Modifier.fillMaxWidth()) { content() }
            }
            if (actions.isNotEmpty()) {
                Spacer(modifier = Modifier.height(WDSpacing.s5))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                    actions.forEach { action ->
                        val color = when (action.role) {
                            WDAlertActionRole.Default -> WDTheme.colors.textBrand
                            WDAlertActionRole.Cancel -> WDTheme.colors.textSecondary
                            WDAlertActionRole.Destructive -> WDTheme.colors.statusDanger
                        }
                        Box(
                            modifier = Modifier
                                .wdTouchTarget()
                                .clickable(role = Role.Button) { action.onClick() }
                                .padding(horizontal = WDSpacing.s3),
                            contentAlignment = Alignment.Center,
                        ) {
                            BasicText(action.label, style = WDType.callout.toTextStyle().copy(color = color))
                        }
                    }
                }
            }
        }
    }
}
