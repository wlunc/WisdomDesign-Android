package io.github.wlunc.wisdom.components.composites.WDFormRow

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.error as semanticsError
import androidx.compose.ui.semantics.semantics
import io.github.wlunc.wisdom.foundation.generated.WDSize
import io.github.wlunc.wisdom.foundation.generated.WDSpacing
import io.github.wlunc.wisdom.foundation.generated.WDType
import io.github.wlunc.wisdom.foundation.layout.LocalLayoutMetrics
import io.github.wlunc.wisdom.foundation.layout.WDContentMaxWidth
import io.github.wlunc.wisdom.foundation.theme.WDTheme
import io.github.wlunc.wisdom.foundation.typography.toTextStyle

public enum class WDFormRowLayout { Horizontal, Vertical }

internal object WDFormRowGeometry {
    internal fun helperText(helper: String?, error: String?): String? = error ?: helper
    internal fun isRequired(requiredLabel: String?): Boolean = requiredLabel != null
}

@Composable
public fun WDFormRow(
    label: String,
    modifier: Modifier = Modifier,
    layout: WDFormRowLayout = WDFormRowLayout.Horizontal,
    helper: String? = null,
    error: String? = null,
    requiredLabel: String? = null,
    control: @Composable () -> Unit,
) {
    // P3 横版：只读 metrics（content.maxWidth），表单仍单列、居中限宽 640/720。
    val metrics = LocalLayoutMetrics.current
    val colors = WDTheme.colors
    val supporting = WDFormRowGeometry.helperText(helper, error)
    val labelled = if (requiredLabel != null) label + " " + requiredLabel else label
    val content = @Composable {
        BasicText(
            text = labelled,
            style = WDType.subheadline.toTextStyle().copy(color = colors.textPrimary),
            modifier = Modifier.padding(end = WDSpacing.s3),
        )
    }
    val body = @Composable {
        when (layout) {
            WDFormRowLayout.Horizontal -> Row(
                modifier = Modifier.fillMaxWidth().padding(vertical = WDSpacing.s1),
                horizontalArrangement = Arrangement.spacedBy(WDSpacing.s3),
                verticalAlignment = androidx.compose.ui.Alignment.CenterVertically,
            ) { content(); Box(modifier = Modifier.weight(1f)) { control() } }
            WDFormRowLayout.Vertical -> Column(
                modifier = Modifier.fillMaxWidth().padding(vertical = WDSpacing.s1),
                verticalArrangement = Arrangement.spacedBy(WDSpacing.s1),
            ) { content(); control() }
        }
    }
    WDContentMaxWidth(metrics = metrics, modifier = modifier) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = (WDSize.touchTargetMin - WDSize.rowHeightCompact) / 2)
                .semantics(mergeDescendants = true) {
                    contentDescription = labelled
                    if (error != null) semanticsError(error)
                },
            verticalArrangement = Arrangement.spacedBy(WDSpacing.s1),
        ) {
            body()
            if (supporting != null) {
                BasicText(
                    text = supporting,
                    style = WDType.footnote.toTextStyle().copy(
                        color = if (error != null) colors.statusDanger else colors.textSecondary,
                    ),
                )
            }
        }
    }
}