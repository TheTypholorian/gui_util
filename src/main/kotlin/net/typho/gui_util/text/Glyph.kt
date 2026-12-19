package net.typho.gui_util.text

data class Glyph(
    @JvmField
    val minX: Float,
    @JvmField
    val minY: Float,
    @JvmField
    val maxX: Float,
    @JvmField
    val maxY: Float,
    @JvmField
    val minU: Float,
    @JvmField
    val minV: Float,
    @JvmField
    val maxU: Float,
    @JvmField
    val maxV: Float,
    @JvmField
    val xAdvance: Float
)
