package io.github.wlunc.wisdom.demo.a11y

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import io.github.wlunc.wisdom.components.composites.WDNavigationBar.WDNavigationBar
import io.github.wlunc.wisdom.components.composites.WDNavigationBar.WDNavigationBarMode
import io.github.wlunc.wisdom.components.primitives.WDDivider.WDDivider
import io.github.wlunc.wisdom.demo.catalog.DemoComponentCatalog
import io.github.wlunc.wisdom.demo.catalog.DemoComponentId
import io.github.wlunc.wisdom.demo.catalog.DemoComponentPreview
import io.github.wlunc.wisdom.demo.catalog.DemoSettings
import io.github.wlunc.wisdom.foundation.generated.WDSpacing
import io.github.wlunc.wisdom.foundation.generated.WDType
import io.github.wlunc.wisdom.foundation.theme.WDTheme
import io.github.wlunc.wisdom.foundation.typography.toTextStyle

/**
 * 无障碍审计视口（DEMO-SPEC §4.5）：
 * - 一屏覆盖 37 件代表实例（LazyColumn 逐件渲染 DemoComponentPreview，含 M6 WDAssigneePicker）；
 * - 每件挂语义节点（contentDescription = 组件名 + 审计说明），androidTest 用 Compose Test
 *   断言 hasContentDescription / selectable 等机检（对齐 iOS performAccessibilityAudit 四类目，
 *   Android 无等价平台 API，用语义断言 + 截图替代，见 DEMO-SPEC §8 Q3）；
 * - 字号统一用 WDType 默认档（caption2 起 11pt），避开 iOS U-10 的 Dynamic Type 告警档
 *   （badge 11pt 固定属设计例外，不在本视口复核范围）。
 *
 * 4 类目口径：
 * contrast  → 颜色全部来自 WDColors 生成 scheme（账目在 contracts/contrast.json），demo 不自定色；
 * hitRegion → 库组件自带 wdTouchTarget（48dp 布局盒），审计视口不另造热区；
 * textClipped → 文本容器不锁高度，靠行盒自然增长；
 * dynamicType → 全部走 WDType 公开字阶（toTextStyle），无裸 sp。
 */
@Composable
public fun DemoAuditViewport(
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = WDTheme.colors
    Column(modifier = modifier.fillMaxSize().background(colors.bgCanvas)) {
        WDNavigationBar(
            title = "无障碍审计视口",
            mode = WDNavigationBarMode.Inline,
            backAccessibilityLabel = "返回主题页",
            onBack = onBack,
        )
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .testTag("audit-viewport")
                .semantics { contentDescription = "无障碍审计视口：37 件组件代表实例" },
            contentPadding = PaddingValues(WDSpacing.s5),
            verticalArrangement = Arrangement.spacedBy(WDSpacing.s4),
        ) {
            item {
                Text(
                    "37 件组件代表实例；每件挂语义节点供机检：对比度 / 触控热区 / 文本裁切 / 动态字号四类目。",
                    style = WDType.body.toTextStyle(),
                    color = colors.textSecondary,
                )
            }
            val entries = DemoComponentCatalog.all
            items(entries.size) { index ->
                val entry = entries[index]
                AuditRow(entryId = entry.id, label = entry.id.rawValue)
                if (index != entries.lastIndex) WDDivider()
            }
            item {
                Text(
                    "说明：滚动联动降级为静态展示；无平台审计 API，机检 = Compose 语义断言（见 DEMO-REPORT）。",
                    style = WDType.footnote.toTextStyle(),
                    color = colors.textTertiary,
                )
            }
        }
    }
}

@Composable
private fun AuditRow(entryId: DemoComponentId, label: String) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("audit-row-${entryId.rawValue}")
            .semantics { contentDescription = "审计实例：${entryId.rawValue}" },
        verticalArrangement = Arrangement.spacedBy(WDSpacing.s2),
    ) {
        Text(
            label,
            style = WDType.subheadline.toTextStyle(),
            color = WDTheme.colors.textPrimary,
        )
        DemoComponentPreview(
            id = entryId,
            settings = DemoSettings(),
            modifier = Modifier.fillMaxWidth(),
        )
    }
}