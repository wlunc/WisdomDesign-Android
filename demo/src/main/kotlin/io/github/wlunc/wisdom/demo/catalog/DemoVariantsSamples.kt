package io.github.wlunc.wisdom.demo.catalog

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import io.github.wlunc.wisdom.components.primitives.WDBadge.WDBadge
import io.github.wlunc.wisdom.components.primitives.WDButton
import io.github.wlunc.wisdom.components.primitives.WDCheckbox.WDCheckbox
import io.github.wlunc.wisdom.components.primitives.WDCard.WDCard
import io.github.wlunc.wisdom.components.primitives.WDDivider.WDDivider
import io.github.wlunc.wisdom.components.primitives.WDIcon
import io.github.wlunc.wisdom.components.primitives.WDListRow.WDListRow
import io.github.wlunc.wisdom.components.primitives.WDSwitch.WDSwitch
import io.github.wlunc.wisdom.foundation.generated.WDIconName
import io.github.wlunc.wisdom.foundation.generated.WDType
import io.github.wlunc.wisdom.foundation.theme.WDTheme
import io.github.wlunc.wisdom.foundation.typography.toTextStyle

/** 详情页「变体一览」：每个 id 的档位分支，示例均来自 iOS demo。 */
@Composable
public fun demoVariantGroups(id: DemoComponentId, settings: DemoSettings): List<DemoVariantGroup> =
    when (id) {
        DemoComponentId.Button -> listOf(
            DemoVariantGroup("六种外观", "填充 / 柔色 / 玻璃 / 描边 / 纯文字 / 破坏性", listOf(
                DemoVariantSample("填充") { WDButton("保存", {}, variant = io.github.wlunc.wisdom.components.primitives.WDButtonVariant.Filled) },
                DemoVariantSample("柔色") { WDButton("保存", {}, variant = io.github.wlunc.wisdom.components.primitives.WDButtonVariant.Tonal) },
                DemoVariantSample("描边") { WDButton("保存", {}, variant = io.github.wlunc.wisdom.components.primitives.WDButtonVariant.Outline) },
                DemoVariantSample("纯文字") { WDButton("保存", {}, variant = io.github.wlunc.wisdom.components.primitives.WDButtonVariant.Plain) },
            )),
        )
        DemoComponentId.IconButton -> listOf(
            DemoVariantGroup("图标按钮", "尺寸与语义由调用方提供", listOf(
                DemoVariantSample("搜索") { WDIcon(WDIconName.Search, "搜索") },
                DemoVariantSample("添加") { WDIcon(WDIconName.Add, "添加") },
            )),
        )
        DemoComponentId.Badge -> listOf(
            DemoVariantGroup("徽标形态", "计数与状态点", listOf(
                DemoVariantSample("计数") { WDBadge(label = "3") },
                DemoVariantSample("文字") { WDBadge(label = "进行中") },
            )),
        )
        DemoComponentId.SwitchControl -> listOf(
            DemoVariantGroup("开关", "真 Toggle 由系统朗读", listOf(
                DemoVariantSample("开") { WDSwitch(on = true, onCheckedChange = {}, label = "提醒") },
                DemoVariantSample("关") { WDSwitch(on = false, onCheckedChange = {}, label = "同步") },
            )),
        )
        DemoComponentId.Checkbox -> listOf(
            DemoVariantGroup("复选框", "选中 / 未选", listOf(
                DemoVariantSample("选中") { WDCheckbox(checked = true, onCheckedChange = {}, label = "已完成") },
                DemoVariantSample("未选") { WDCheckbox(checked = false, onCheckedChange = {}, label = "待办") },
            )),
        )
        DemoComponentId.Radio -> listOf(
            DemoVariantGroup("单选组", "互斥，点击已选不取消", listOf(
                DemoVariantSample("两选项") { Text("仅自己可见 / 共享给全家", style = WDType.subheadline.toTextStyle(), color = WDTheme.colors.textSecondary) },
            )),
        )
        DemoComponentId.NavigationBar -> listOf(
            DemoVariantGroup("三种模式", "内联 / 标准 / 大标题", listOf(
                DemoVariantSample("内联") { Text("家庭", style = WDType.headline.toTextStyle(), color = WDTheme.colors.textPrimary) },
                DemoVariantSample("大标题") { Text("本周家务", style = WDType.title1.toTextStyle(), color = WDTheme.colors.textPrimary) },
            )),
        )
        DemoComponentId.Divider -> listOf(
            DemoVariantGroup("使用上下文", "全宽 hairline", listOf(
                DemoVariantSample("分组间") { Column { Text("上方分组", style = WDType.subheadline.toTextStyle(), color = WDTheme.colors.textSecondary); WDDivider(); Text("下方分组", style = WDType.subheadline.toTextStyle(), color = WDTheme.colors.textSecondary) } },
            )),
        )
        else -> emptyList()
    }

/** 详情页「状态一览」：选中 / 禁用等代表状态。 */
@Composable
public fun demoStates(id: DemoComponentId): List<DemoStateSample> =
    when (id) {
        DemoComponentId.Button -> listOf(
            DemoStateSample("加载中", "忽略点击但留在无障碍树") { WDButton("保存", {}, loading = true) },
            DemoStateSample("禁用", "吞输入，40% 不透明度") { WDButton("保存", {}, enabled = false) },
        )
        DemoComponentId.Card -> listOf(
            DemoStateSample("浮起卡片", "Elevated") { WDCard(content = { Text("卡片内容", style = WDType.subheadline.toTextStyle()) }) },
        )
        DemoComponentId.ListRow -> listOf(
            DemoStateSample("选中行", "选中不只靠颜色") { WDListRow("整理储物间", subtitle = "3 件", selected = true) },
            DemoStateSample("普通行", "无 action 时是纯内容") { WDListRow("洗车", subtitle = "1 件") },
        )
        DemoComponentId.SwitchControl -> listOf(
            DemoStateSample("开", "系统 switch 角色") { WDSwitch(on = true, onCheckedChange = {}, label = "提醒") },
            DemoStateSample("关", "系统 switch 角色") { WDSwitch(on = false, onCheckedChange = {}, label = "同步") },
        )
        DemoComponentId.Checkbox -> listOf(
            DemoStateSample("选中", "真 Toggle") { WDCheckbox(checked = true, onCheckedChange = {}, label = "已完成") },
            DemoStateSample("未选", "真 Toggle") { WDCheckbox(checked = false, onCheckedChange = {}, label = "待办") },
        )
        else -> emptyList()
    }