package io.github.wlunc.wisdom.components.primitives.WDAvatarStack

import io.github.wlunc.wisdom.components.primitives.WDAvatar.WDAvatarValue

/** 头像栈条目：id 稳定标识；avatar 复用 WDAvatarValue 值形态（照片/文字/图标回退链）。 */
public data class WDAvatarStackItem(
    public val id: String,
    public val avatar: WDAvatarValue,
)
