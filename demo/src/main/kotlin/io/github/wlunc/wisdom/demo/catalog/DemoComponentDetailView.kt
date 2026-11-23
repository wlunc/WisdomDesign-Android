package io.github.wlunc.wisdom.demo.catalog

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.draw.clip
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.semantics
import io.github.wlunc.wisdom.components.primitives.WDIcon
import io.github.wlunc.wisdom.foundation.generated.WDIconName
import io.github.wlunc.wisdom.foundation.generated.WDRadius
import io.github.wlunc.wisdom.foundation.generated.WDSize
import io.github.wlunc.wisdom.foundation.generated.WDSpacing
import io.github.wlunc.wisdom.foundation.generated.WDType
import io.github.wlunc.wisdom.foundation.theme.WDTheme
import io.github.wlunc.wisdom.foundation.tokens.brush
import io.github.wlunc.wisdom.foundation.typography.toTextStyle

/** 组件详情页：实时预览 + 配置 chips + 变体 / 状态 + 实现细节 + 枚举设置。 */
@Composable
public fun DemoComponentDetailView(
    component: DemoComponentEntry,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = WDTheme.colors
    val gradients = WDTheme.gradients
    val settings = remember { mutableStateOf(DemoSettings()) }
    val showSettings = remember { mutableStateOf(false) }
    val current = settings.value

    LazyColumn(
        modifier = modifier.fillMaxWidth().background(colors.bgCanvas),
        verticalArrangement = Arrangement.spacedBy(WDSpacing.s5),
    ) {
        item(key = "header") {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = WDSpacing.s5)
                    .clip(RoundedCornerShape(WDRadius.xl))
                    .background(gradients.surface.brush())
                    .border(BorderStroke(WDSpacing.s2 / 2, colors.borderHairline), RoundedCornerShape(WDRadius.xl))
                    .padding(WDSpacing.s5),
                verticalArrangement = Arrangement.spacedBy(WDSpacing.s4),
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(WDSpacing.s4)) {
                    Box(
                        modifier = Modifier.size(WDSize.avatarXxl).clip(RoundedCornerShape(WDRadius.lg)).background(gradients.fill.brush()),
                        contentAlignment = Alignment.Center,
                    ) {
                        WDIcon(icon = component.icon, size = WDSize.iconLg, tint = colors.textOnDark)
                    }
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(WDSpacing.s1)) {
                        Text(component.id.rawValue, style = WDType.title2.toTextStyle(), color = colors.textPrimary)
                        Text(component.category.title + " · " + component.category.rawValue, style = WDType.caption1.toTextStyle(), color = colors.textSecondary)
                    }
                }
                Text(component.blurb, style = WDType.body.toTextStyle(), color = colors.textSecondary)
                Row(horizontalArrangement = Arrangement.spacedBy(WDSpacing.s2)) {
                    DemoInfoPill(component.category.title)
                    DemoInfoPill(if (component.hasEnumSettings) "可切换枚举" else "无枚举")
                }
                Row(horizontalArrangement = Arrangement.spacedBy(WDSpacing.s2)) {
                    DemoDetailButton("返回", "detail-back-button", onBack)
                    if (component.hasEnumSettings) DemoDetailButton("设置", "component-settings-button") { showSettings.value = true }
                }
            }
        }
        item(key = "live") {
            DemoSection(
                "实时预览",
                if (component.hasEnumSettings) "点击「设置」切换枚举；关闭设置后，这里显示新配置。" else "直接与组件交互，观察状态变化。",
                modifier = Modifier.padding(horizontal = WDSpacing.s5),
            ) {
                val chips = current.summaryFor(component.id)
                if (chips.isNotEmpty()) DemoConfigChips(chips)
                DemoPreviewCanvas { DemoComponentPreview(id = component.id, settings = current) }
            }
        }
        item(key = "variants") {
            val groups = demoVariantGroups(component.id, current)
            if (groups.isNotEmpty()) DemoVariants(groups, modifier = Modifier.padding(horizontal = WDSpacing.s5))
        }
        item(key = "states") {
            val states = demoStates(component.id)
            if (states.isNotEmpty()) DemoStates(states = states, modifier = Modifier.padding(horizontal = WDSpacing.s5))
        }
        item(key = "highlights") {
            DemoSection("实现细节", "来自当前冻结签名与设计口径。", modifier = Modifier.padding(horizontal = WDSpacing.s5)) {
                Column(verticalArrangement = Arrangement.spacedBy(WDSpacing.s3)) {
                    component.highlights.forEach { text ->
                        Row(horizontalArrangement = Arrangement.spacedBy(WDSpacing.s3), verticalAlignment = Alignment.Top) {
                            DemoBullet()
                            Text(text, style = WDType.subheadline.toTextStyle(), color = WDTheme.colors.textSecondary, modifier = Modifier.weight(1f))
                        }
                    }
                    if (component.hasEnumSettings) {
                        Text(
                            "提示：这里的设置只改变 demo 的展示参数，不会修改库里的默认值。",
                            style = WDType.caption1.toTextStyle(),
                            color = WDTheme.colors.textTertiary,
                        )
                    }
                }
            }
        }
        item(key = "bottom-space") { Box(modifier = Modifier.padding(bottom = WDSpacing.s8)) }
    }

    if (showSettings.value && component.hasEnumSettings) {
        DemoSettingsPanel(
            component = component,
            settings = current,
            onSettingsChange = { settings.value = it },
            onDismiss = { showSettings.value = false },
        )
    }
}

@Composable
private fun DemoDetailButton(text: String, tag: String, onClick: () -> Unit) {
    val colors = WDTheme.colors
    Text(
        text = text,
        style = WDType.subheadline.toTextStyle(),
        color = colors.textBrand,
        modifier = Modifier
            .clip(RoundedCornerShape(WDRadius.sm))
            .background(colors.surfaceTint)
            .padding(horizontal = WDSpacing.s4, vertical = WDSpacing.s2)
            .testTag(tag)
            .semantics { role = Role.Button },
    )
}