package io.github.wlunc.wisdom.demo.previews.input

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import io.github.wlunc.wisdom.demo.catalog.DemoSettingKeys
import io.github.wlunc.wisdom.demo.catalog.DemoSettings
import io.github.wlunc.wisdom.components.primitives.WDButton
import io.github.wlunc.wisdom.components.primitives.WDButtonSize
import io.github.wlunc.wisdom.components.primitives.WDButtonVariant
import io.github.wlunc.wisdom.components.primitives.WDCheckbox.WDCheckbox
import io.github.wlunc.wisdom.components.primitives.WDRadio.WDRadio
import io.github.wlunc.wisdom.components.primitives.WDRadio.WDRadioOption
import io.github.wlunc.wisdom.components.primitives.WDSearchField.WDSearchField
import io.github.wlunc.wisdom.components.primitives.WDSlider.WDSlider
import io.github.wlunc.wisdom.components.primitives.WDStepper.WDStepper
import io.github.wlunc.wisdom.components.primitives.WDStepper.WDStepperSize
import io.github.wlunc.wisdom.components.primitives.WDSwitch.WDSwitch
import io.github.wlunc.wisdom.components.primitives.WDSwitch.WDSwitchSize
import io.github.wlunc.wisdom.components.primitives.WDTextField.WDTextField
import io.github.wlunc.wisdom.components.primitives.WDTextField.WDTextFieldVariant
import io.github.wlunc.wisdom.foundation.generated.WDSpacing
import io.github.wlunc.wisdom.foundation.generated.WDType
import io.github.wlunc.wisdom.foundation.theme.WDTheme
import io.github.wlunc.wisdom.foundation.typography.toTextStyle

@Composable
private fun DemoCaption(text: String, modifier: Modifier = Modifier) {
    BasicText(
        text = text,
        style = WDType.caption1.toTextStyle().copy(color = WDTheme.colors.textTertiary),
        modifier = modifier,
    )
}

/** 读枚举档：缺失 key → 库默认档 ordinal；越界 → clamp 到 values().lastIndex。 */
private fun demoOrdinal(settings: DemoSettings, key: String, fallback: Int, lastIndex: Int): Int =
    settings.enums[key]?.coerceIn(0, lastIndex.coerceAtLeast(0)) ?: fallback

@Composable
public fun DemoTextFieldPreview(modifier: Modifier = Modifier, settings: DemoSettings = DemoSettings()) {
    val variants = WDTextFieldVariant.entries
    val variant = variants[demoOrdinal(settings, DemoSettingKeys.TextFieldVariant, WDTextFieldVariant.Inset.ordinal, variants.lastIndex)]
    var text by remember { mutableStateOf("") }
    var readOnly by remember { mutableStateOf(false) }
    var errorMode by remember { mutableStateOf(false) }
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(WDSpacing.s3)) {
        WDTextField(
            text = text,
            onValueChange = { text = it },
            label = "任务名称",
            variant = variant,
            placeholder = "例如：整理储物间",
            supportingText = if (variant == WDTextFieldVariant.Glass) "玻璃材质在实底容器上显示" else null,
            errorText = if (errorMode) "名称不能为空" else null,
            readOnly = readOnly,
            singleLine = true,
            characterLimit = 40,
        )
        Row(horizontalArrangement = Arrangement.spacedBy(WDSpacing.s2)) {
            WDButton(text = if (readOnly) "切为可编辑" else "切为只读", onClick = { readOnly = !readOnly }, size = WDButtonSize.Sm)
            WDButton(text = if (errorMode) "清除错误" else "模拟错误", onClick = { errorMode = !errorMode }, size = WDButtonSize.Sm, variant = WDButtonVariant.Tonal)
        }
        DemoCaption(text = "内容：" + text)
    }
}

@Composable
public fun DemoSwitchControlPreview(modifier: Modifier = Modifier, settings: DemoSettings = DemoSettings()) {
    var on by remember { mutableStateOf(true) }
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(WDSpacing.s3)) {
        WDSwitch(on = on, onCheckedChange = { on = it }, label = "共享给家人", description = "开启后家庭成员可见")
        WDSwitch(
            on = true,
            onCheckedChange = {},
            label = "禁用态",
            modifier = Modifier,
            description = null,
            size = WDSwitchSize.Standard,
            enabled = false,
        )
        DemoCaption(text = "当前：" + if (on) "开" else "关")
    }
}

@Composable
public fun DemoCheckboxPreview(modifier: Modifier = Modifier, settings: DemoSettings = DemoSettings()) {
    var checked by remember { mutableStateOf(false) }
    var indeterminate by remember { mutableStateOf(false) }
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(WDSpacing.s3)) {
        WDCheckbox(checked = checked, onCheckedChange = { checked = it; indeterminate = false }, label = "每日提醒")
        WDCheckbox(
            checked = true,
            onCheckedChange = {},
            label = "半选状态",
            modifier = Modifier,
            indeterminate = true,
            size = io.github.wlunc.wisdom.components.primitives.WDCheckbox.WDCheckboxSize.Standard,
            accessibilityLabel = null,
        )
        WDButton(text = "切换半选", onClick = { indeterminate = !indeterminate }, size = WDButtonSize.Sm)
        DemoCaption(text = "选中：" + checked)
    }
}

@Composable
public fun DemoSearchFieldPreview(modifier: Modifier = Modifier, settings: DemoSettings = DemoSettings()) {
    var text by remember { mutableStateOf("储物间") }
    val withCancel = settings.flag(DemoSettingKeys.SearchFieldCancel)
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(WDSpacing.s3)) {
        WDSearchField(
            text = text,
            onTextChange = { text = it },
            placeholder = "搜索任务或成员",
            clearAccessibilityLabel = "清除搜索内容",
            cancelLabel = if (withCancel) "取消" else null,
            onCancel = if (withCancel) ({ text = "" }) else null,
        )
        DemoCaption(text = "搜索：" + text)
    }
}

@Composable
public fun DemoRadioPreview(modifier: Modifier = Modifier, settings: DemoSettings = DemoSettings()) {
    var selection by remember { mutableStateOf<String?>("self") }
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(WDSpacing.s3)) {
        WDRadio(
            selection = selection,
            onSelectionChange = { selection = it },
            label = "可见范围",
            options = listOf(
                WDRadioOption("self", "仅自己可见", "只有你能看到"),
                WDRadioOption("family", "共享给全家"),
                WDRadioOption("public", "公开"),
            ),
        )
        DemoCaption(text = "当前：" + (selection ?: "未选"))
    }
}

@Composable
public fun DemoSliderPreview(modifier: Modifier = Modifier, settings: DemoSettings = DemoSettings()) {
    val stepped = settings.flag(DemoSettingKeys.SliderStep)
    var continuous by remember { mutableStateOf(0.62f) }
    var discrete by remember { mutableStateOf(2f) }
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(WDSpacing.s4)) {
        if (stepped) {
            WDSlider(value = discrete, onValueChange = { discrete = it }, label = "提醒提前量", bounds = 0f..4f, step = 1f)
            DemoCaption(text = "档位：" + discrete.toInt())
        } else {
            WDSlider(value = continuous, onValueChange = { continuous = it }, label = "完成度")
            DemoCaption(text = "完成度：" + Math.round(continuous * 100) + "%")
        }
    }
}

@Composable
public fun DemoStepperPreview(modifier: Modifier = Modifier, settings: DemoSettings = DemoSettings()) {
    val sizes = WDStepperSize.entries
    val size = sizes[demoOrdinal(settings, DemoSettingKeys.StepperSize, WDStepperSize.Standard.ordinal, sizes.lastIndex)]
    var value by remember { mutableStateOf(3) }
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(WDSpacing.s3)) {
        WDStepper(value = value, onValueChange = { value = it }, label = "数量", bounds = 0..10, size = size, unit = "件")
        DemoCaption(text = "当前：" + value)
    }
}
