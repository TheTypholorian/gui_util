package net.typho.gui_util.text

import net.typho.rendering_util.api.GpuTexture2D
import kotlin.math.floor

interface Font {
    val texture: GpuTexture2D

    val ascent: Float
    val descent: Float
    val lineGap: Float
    val underlineOffset: Float
    val underlineHeight: Float
    val lineHeight: Float
    val tabWidth: Float

    fun alignTab(x: Float) = (floor(x / tabWidth) + 1f) * tabWidth

    operator fun get(char: Char): Glyph?
}