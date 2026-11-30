package io.github.wlunc.wisdom.components.primitives.WDListSection

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import io.github.wlunc.wisdom.foundation.generated.WDSpacing
import io.github.wlunc.wisdom.foundation.generated.WDType
import io.github.wlunc.wisdom.foundation.layout.LocalLayoutMetrics
import io.github.wlunc.wisdom.foundation.layout.WDContentMaxWidth
import io.github.wlunc.wisdom.foundation.layout.wdTouchTarget
import io.github.wlunc.wisdom.foundation.theme.WDTheme
import io.github.wlunc.wisdom.foundation.accessibility.WDSemantics
import io.github.wlunc.wisdom.foundation.typography.toTextStyle

/** Row context: selection and last-row flags are injected by the caller. */
@Immutable
public data class WDListSectionRowContext(
    public val isSelected: Boolean,
    public val isLast: Boolean,
)

/** Header action value: both label and callback come from the caller. */
@Immutable
public data class WDListSectionAction(
    public val label: String,
    public val action: () -> Unit,
)

/**
 * Kotlin carrier for the contract's Item.ID element.
 * Callers model Identifiable.Item.ID with this value type; selection keeps the same element type.
 */
@Immutable
public data class WDListSectionItemID<out ID>(
    public val value: ID,
)

/** U6 section layer is stateless; row states remain delegated to WDListRow. */
internal object WDListSectionVisualState {
    internal const val ORDER: String = "disabled > loading > pressed > focused > hover > default"
    internal val delegated: String get() = ORDER
}

/** Contract slots header/items/footer, in contract order. */
internal object WDListSectionSlots {
    internal const val HEADER: String = "header"
    internal const val ITEMS: String = "items"
    internal const val FOOTER: String = "footer"
    internal const val ORDER: String = "$HEADER/$ITEMS/$FOOTER"
}

/** M3 section: empty groups hide entirely; the last row has no separator. */
@Composable
public fun <Item> WDListSection(
    items: List<Item>,
    selection: Set<WDListSectionItemID<Item>>,
    onSelectionChange: (Set<WDListSectionItemID<Item>>) -> Unit,
    header: String? = null,
    headerAction: WDListSectionAction? = null,
    row: @Composable (item: Item, context: WDListSectionRowContext) -> Unit,
    footer: (@Composable () -> Unit)? = null,
    modifier: Modifier = Modifier,
) {
    if (items.isEmpty()) return
    val sectionSlots = WDListSectionSlots.ORDER
    val stateOrder = WDListSectionVisualState.delegated
    // P3 横版：只读 metrics（paneWidth / content.maxWidth），单列限宽 640/720；
    // 分栏时 pane 宽 < 限宽 ⇒ 本包装不改变几何（列表按 pane 限宽，不套整版）。
    val metrics = LocalLayoutMetrics.current
    WDContentMaxWidth(metrics = metrics, modifier = modifier) {
        Column(
            modifier = Modifier.fillMaxWidth().semantics(mergeDescendants = true) { },
        ) {
            if (header != null) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = WDSpacing.s1).wdTouchTarget(),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    BasicText(
                        text = header,
                        style = WDType.overline.toTextStyle().copy(color = WDTheme.colors.textSecondary),
                        modifier = Modifier.weight(weight = 1f)
                            .semantics { contentDescription = WDSemantics.join(WDSpacing.s1.value.toString(), header) },
                    )
                    if (headerAction != null) {
                        BasicText(
                            text = headerAction.label,
                            style = WDType.footnote.toTextStyle().copy(
                                color = WDTheme.colors.textBrand,
                                textAlign = TextAlign.End,
                            ),
                            modifier = Modifier.padding(start = WDSpacing.s3)
                                .wdTouchTarget()
                                .clickable(role = Role.Button) { headerAction.action() }
                                .semantics(mergeDescendants = true) { contentDescription = headerAction.label },
                        )
                    }
                }
                Column(modifier = Modifier.padding(top = WDSpacing.s3).background(WDTheme.colors.bgGrouped)) {
                    items.forEachIndexed { index, item ->
                        val selected = selection.any { selectedId -> selectedId.value == item }
                        val context = WDListSectionRowContext(
                            isSelected = selected,
                            isLast = index == items.lastIndex,
                        )
                        row(item, context)
                    }
                }
            }
            if (footer != null) {
                Column(modifier = Modifier.padding(top = WDSpacing.s2)) { footer() }
            }
        }
    }
}
