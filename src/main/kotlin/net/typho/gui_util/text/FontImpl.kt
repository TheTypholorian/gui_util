package net.typho.gui_util.text

import net.typho.rendering_util.api.GpuTexture2D

class FontImpl(
    @JvmField
    val range: CharRange,
    @JvmField
    val glyphs: List<Glyph>,
    override val texture: GpuTexture2D,
    override val ascent: Float,
    override val descent: Float,
    override val lineGap: Float,
    override val underlineOffset: Float,
    override val underlineHeight: Float
) : Font {
    override val tabWidth = get(' ')!!.xAdvance * 4f
    override val lineHeight = ascent - descent + lineGap

    override operator fun get(char: Char): Glyph? {
        val index = char.code - range.first.code

        return if (index < 0 || index >= glyphs.size) {
            if (0.toChar() in range) {
                glyphs[-range.first.code]
            } else {
                null
            }
        } else {
            glyphs[index]
        }
    }
}