package io.github.wlunc.wisdom.demo.catalog

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.style.TextOverflow
import io.github.wlunc.wisdom.components.primitives.WDDivider.WDDivider
import io.github.wlunc.wisdom.foundation.generated.WDRadius
import io.github.wlunc.wisdom.foundation.generated.WDSize
import io.github.wlunc.wisdom.foundation.generated.WDSpacing
import io.github.wlunc.wisdom.foundation.generated.WDType
import io.github.wlunc.wisdom.foundation.theme.WDTheme
import io.github.wlunc.wisdom.foundation.typography.toTextStyle

/** 变体 / 状态通用容器：每组是一张带标题的分区卡。 */
@Composable
public fun DemoVariants(
    groups: List<DemoVariantGroup>,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(WDSpacing.s5)) {
        groups.forEach { group ->
            DemoSection(group.title, group.subtitle) {
                Column(verticalArrangement = Arrangement.spacedBy(WDSpacing.s4)) {
                    group.items.forEach { item ->
                        Column(verticalArrangement = Arrangement.spacedBy(WDSpacing.s1)) {
                            Text(item.title, style = WDType.subheadline.toTextStyle(), color = WDTheme.colors.textPrimary)
                            item.content()
                        }
                    }
                }
            }
        }
    }
}

/** 状态一览容器：禁用、选中、加载、错误等并排或分行展示。 */
@Composable
public fun DemoStates(
    title: String = "状态一览",
    subtitle: String? = "禁用态统一 40% 不透明度；选中态不只靠颜色。",
    states: List<DemoStateSample>,
    modifier: Modifier = Modifier,
) {
    if (states.isEmpty()) return
    DemoSection(title, subtitle, modifier) {
        Column(verticalArrangement = Arrangement.spacedBy(WDSpacing.s4)) {
            states.forEachIndexed { index, state ->
                if (index > 0) WDDivider()
                Column(verticalArrangement = Arrangement.spacedBy(WDSpacing.s2)) {
                    Text(state.title, style = WDType.subheadline.toTextStyle(), color = WDTheme.colors.textPrimary)
                    if (!state.description.isNullOrBlank()) {
                        Text(
                            state.description,
                            style = WDType.caption1.toTextStyle(),
                            color = WDTheme.colors.textSecondary,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                    state.content()
                }
            }
        }
    }
}

public data class DemoVariantGroup(
    public val title: String,
    public val subtitle: String? = null,
    public val items: List<DemoVariantSample>,
)

public data class DemoVariantSample(
    public val title: String,
    public val content: @Composable () -> Unit,
)

public data class DemoStateSample(
    public val title: String,
    public val description: String? = null,
    public val content: @Composable () -> Unit,
)