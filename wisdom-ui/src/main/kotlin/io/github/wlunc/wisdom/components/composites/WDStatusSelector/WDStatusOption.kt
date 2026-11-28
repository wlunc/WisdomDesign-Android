package io.github.wlunc.wisdom.components.composites.WDStatusSelector

import io.github.wlunc.wisdom.foundation.generated.WDIconName

/** 状态选择器的一项（38）。 */
public data class WDStatusOption(
    public val id: String,
    public val label: String,
    public val icon: WDIconName,
    public val tone: WDStatusTone,
)
