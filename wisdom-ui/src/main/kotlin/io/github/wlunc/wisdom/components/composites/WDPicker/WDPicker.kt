package io.github.wlunc.wisdom.components.composites.WDPicker

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import io.github.wlunc.wisdom.foundation.accessibility.rememberWDHaptics
import io.github.wlunc.wisdom.foundation.generated.WDIconName
import io.github.wlunc.wisdom.foundation.generated.WDRadius
import io.github.wlunc.wisdom.foundation.generated.WDSize
import io.github.wlunc.wisdom.foundation.generated.WDSpacing
import io.github.wlunc.wisdom.foundation.generated.WDType
import io.github.wlunc.wisdom.foundation.icons.WDIconSize
import io.github.wlunc.wisdom.foundation.icons.rememberWDIconResolve
import io.github.wlunc.wisdom.foundation.layout.wdTouchTarget
import io.github.wlunc.wisdom.foundation.theme.WDTheme
import io.github.wlunc.wisdom.foundation.typography.toTextStyle

/** 选择器形态：契约 3 case 全量（menu / wheel / inline）。 */
public enum class WDPickerStyle { Menu, Wheel, Inline }

/** 选项数据：group 为可选分组标题（L-B）。 */
public data class WDPickerOption(
    public val id: String,
    public val label: String,
    public val group: String? = null,
)

/** 可 JVM 单测的触发/回调约束。 */
internal object WDPickerGeometry {
    internal fun displayLabel(selection: String?, options: List<WDPickerOption>, placeholder: String?): String? =
        options.firstOrNull { it.id == selection }?.label ?: placeholder

    internal fun uniqueIds(options: List<WDPickerOption>): Boolean =
        options.map { it.id }.toSet().size == options.size

    internal fun shouldCallback(next: String?, current: String?): Boolean = next != current
}

/** 选择器（冻结签名 §2.8）。menu 为自绘浮层；wheel 为底层选择列表；inline 为平铺。 */
@Composable
public fun WDPicker(
    selection: String?,
    onSelectionChange: (String?) -> Unit,
    label: String,
    options: List<WDPickerOption>,
    modifier: Modifier = Modifier,
    placeholder: String? = null,
    style: WDPickerStyle = WDPickerStyle.Menu,
) {
    if (options.isEmpty()) return
    check(WDPickerGeometry.uniqueIds(options)) { "WDPicker option ids must be unique" }
    val colors = WDTheme.colors
    val haptics = rememberWDHaptics()
    val disclosure = rememberWDIconResolve(WDIconName.Disclose, WDIconSize.Sm)
    var expanded by remember { mutableStateOf(false) }
    val current = WDPickerGeometry.displayLabel(selection, options, placeholder)
    val choose: (String?) -> Unit = { next ->
        haptics.press()
        if (WDPickerGeometry.shouldCallback(next, selection)) onSelectionChange(next)
        expanded = false
    }

    when (style) {
        WDPickerStyle.Inline -> Column(
            modifier = modifier.fillMaxWidth().semantics(mergeDescendants = true) {},
            verticalArrangement = Arrangement.spacedBy(WDSpacing.s1),
        ) {
            BasicText(text = label, style = WDType.footnote.toTextStyle().copy(color = colors.textSecondary))
            options.forEach { option -> OptionRow(option, option.id == selection, choose) }
        }
        else -> {
            Column(modifier = modifier.fillMaxWidth()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(WDSize.fieldHeight)
                        .wdTouchTarget()
                        .clip(RoundedCornerShape(WDRadius.md))
                        .background(colors.fillField)
                        .border(WDSpacing.s1, colors.borderHairlineStrong, RoundedCornerShape(WDRadius.md))
                        .clickable(role = Role.Button) { expanded = !expanded }
                        .semantics { contentDescription = label },
                    contentAlignment = Alignment.CenterStart,
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(horizontal = WDSpacing.s4),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(WDSpacing.s2),
                    ) {
                        Box(modifier = Modifier.weight(1f)) {
                            if (current != null) {
                                BasicText(
                                    text = current,
                                    style = WDType.body.toTextStyle().copy(color = colors.textPrimary),
                                )
                            }
                        }
                        val vector = disclosure.vector
                        if (vector != null) {
                            Image(
                                imageVector = vector,
                                contentDescription = null,
                                modifier = Modifier.size(disclosure.placeholderSize),
                            )
                        } else {
                            Box(Modifier.size(disclosure.placeholderSize))
                        }
                    }
                }
                if (expanded) {
                    val listModifier = if (style == WDPickerStyle.Wheel) {
                        Modifier.fillMaxWidth().height((WDSpacing.s10 + WDSpacing.s9 + WDSpacing.s8 + WDSpacing.s7).value.dp)
                    } else Modifier.fillMaxWidth()
                    LazyColumn(modifier = listModifier.background(colors.surfaceCardSolid)) {
                        items(options, key = { it.id }) { option -> OptionRow(option, option.id == selection, choose) }
                    }
                }
            }
        }
    }
}

@Composable
private fun OptionRow(option: WDPickerOption, selected: Boolean, choose: (String?) -> Unit) {
    val colors = WDTheme.colors
    Column {
        if (option.group != null) {
            BasicText(
                text = option.group,
                style = WDType.footnote.toTextStyle().copy(color = colors.textSecondary),
                modifier = Modifier.padding(horizontal = WDSpacing.s4, vertical = WDSpacing.s1),
            )
        }
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height((WDSize.touchTargetMin.value * 2).dp)
                .wdTouchTarget()
                .clickable(role = Role.Button) { choose(option.id) }
                .semantics { this.selected = selected }
                .padding(horizontal = WDSpacing.s4),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            BasicText(
                text = option.label,
                style = WDType.body.toTextStyle().copy(
                    color = if (selected) colors.textBrand else colors.textPrimary,
                ),
            )
        }
    }
}
