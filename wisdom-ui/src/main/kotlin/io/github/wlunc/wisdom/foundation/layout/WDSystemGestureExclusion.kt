package io.github.wlunc.wisdom.foundation.layout

import androidx.compose.ui.Modifier
import androidx.compose.foundation.systemGestureExclusion as foundationSystemGestureExclusion

/**
 * G12 / AR-72：库内唯一系统手势避让入口。
 * 只允许 drag handle 调用；禁止屏蔽 back 手势。
 */
public fun Modifier.wdSystemGestureExclusion(): Modifier = this.foundationSystemGestureExclusion()
