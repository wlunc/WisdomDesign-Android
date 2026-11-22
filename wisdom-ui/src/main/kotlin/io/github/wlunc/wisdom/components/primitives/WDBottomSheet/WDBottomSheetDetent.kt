package io.github.wlunc.wisdom.components.primitives.WDBottomSheet

/**
 * 弹层停靠档（契约 WDBottomSheetDetent；几何值冻结 = AGENTS §6 #12）。
 * Half=0.5 / Large=0.92，不进公开签名。
 */
public enum class WDBottomSheetDetent(public val fraction: Float) {
    Half(0.5f),
    Large(0.92f),
}

/**
 * 停靠档集合（契约 WDBottomSheetDetents：all / fixed(detent)）。
 * Kotlin 用 data object + data class 表达；case 名归一化后与契约逐字一致。
 */
public sealed interface WDBottomSheetDetents {
    public data object All : WDBottomSheetDetents
    public data class Fixed(public val detent: WDBottomSheetDetent) : WDBottomSheetDetents

    public val available: Set<WDBottomSheetDetent>
        get() = when (this) {
            All -> WDBottomSheetDetent.entries.toSet()
            is Fixed -> setOf(detent)
        }

    public fun contains(detent: WDBottomSheetDetent): Boolean = detent in available
}
