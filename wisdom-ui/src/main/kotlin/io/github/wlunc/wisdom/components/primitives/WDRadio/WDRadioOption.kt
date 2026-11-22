package io.github.wlunc.wisdom.components.primitives.WDRadio

/** 单选项值形态：ID 为 String（iOS 冻结 §7 已由 Int 改 String）；detail 可选。 */
public data class WDRadioOption(
    public val id: String,
    public val label: String,
    public val detail: String? = null,
)
