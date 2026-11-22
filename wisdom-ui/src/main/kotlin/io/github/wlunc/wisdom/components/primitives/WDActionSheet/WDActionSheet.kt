package io.github.wlunc.wisdom.components.primitives.WDActionSheet

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import io.github.wlunc.wisdom.foundation.generated.WDRadius
import io.github.wlunc.wisdom.foundation.generated.WDSize
import io.github.wlunc.wisdom.foundation.generated.WDSpacing
import io.github.wlunc.wisdom.foundation.generated.WDType
import io.github.wlunc.wisdom.foundation.icons.LocalWDIcons
import io.github.wlunc.wisdom.foundation.layout.wdTouchTarget
import io.github.wlunc.wisdom.foundation.theme.WDTheme
import io.github.wlunc.wisdom.foundation.typography.toTextStyle

/** WDActionSheet 主入口（签名 = M4 冻结文档 §2.5；C-15 #27 受控值 presented）。 */
@Composable
public fun WDActionSheet(
    presented: Boolean,
    onDismissRequest: () -> Unit,
    items: List<WDActionSheetItem>,
    onSelect: (WDActionSheetItem.ID) -> Unit,
    modifier: Modifier = Modifier,
    title: String? = null,
    message: String? = null,
    onCancel: (() -> Unit)? = null,
) {
    if (!presented) return
    val sheetShape = RoundedCornerShape(WDRadius.xl)
    Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.BottomCenter) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(WDTheme.colors.fillField)
                .clickable(role = Role.Button, onClick = onDismissRequest)
                .clearAndSetSemantics {},
        )
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = WDSize.sheetMaxWidth)
                .clip(sheetShape)
                .background(WDTheme.colors.surfaceCardSolid)
                .padding(vertical = WDSpacing.s5),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            if (title != null) {
                BasicText(title, style = WDType.headline.toTextStyle().copy(color = WDTheme.colors.textPrimary))
            }
            if (message != null) {
                Spacer(modifier = Modifier.height(WDSpacing.s3))
                BasicText(message, style = WDType.footnote.toTextStyle().copy(color = WDTheme.colors.textSecondary))
            }
            Spacer(modifier = Modifier.height(WDSpacing.s4))
            items.forEach { item ->
                val color = when (item.role) {
                    WDActionSheetItemRole.Default -> WDTheme.colors.textPrimary
                    WDActionSheetItemRole.Destructive -> WDTheme.colors.statusDanger
                    WDActionSheetItemRole.Cancel -> WDTheme.colors.textSecondary
                }
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .wdTouchTarget()
                        .clickable(role = Role.Button) { onSelect(item.id) }
                        .padding(horizontal = WDSpacing.s5),
                    contentAlignment = Alignment.Center,
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        if (item.icon != null) {
                            val vector = LocalWDIcons.current[item.icon]
                            if (vector != null) {
                                Image(
                                    imageVector = vector,
                                    contentDescription = null,
                                    colorFilter = ColorFilter.tint(color),
                                )
                            } else {
                                Box(
                                    Modifier.defaultMinSize(
                                        minWidth = WDSize.iconMd,
                                        minHeight = WDSize.iconMd,
                                    ).clearAndSetSemantics {},
                                )
                            }
                        }
                        BasicText(item.label, style = WDType.body.toTextStyle().copy(color = color))
                    }
                }
            }
        }
    }
}
