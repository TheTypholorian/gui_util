package net.typho.gui_util.text

import net.typho.gui_util.context.GuiContext
import net.typho.rendering_util.util.Color
import org.lwjgl.stb.STBTTPackedchar

object UnderlineTextDecoration : TextDecoration<Color?> {
    override fun renderBeforeText(
        context: GuiContext,
        data: Color?,
        font: FontFamilyAtlas.Font,
        foreground: Color,
        glyph: STBTTPackedchar,
        x: Float,
        y: Float
    ) {
    }

    override fun renderAfterText(
        context: GuiContext,
        data: Color?,
        font: FontFamilyAtlas.Font,
        foreground: Color,
        glyph: STBTTPackedchar,
        x: Float,
        y: Float
    ) {
        val y = y + font.underlineOffset * font.scale
        context.drawBox(x, y, x + glyph.xadvance(), y + font.underlineHeight * font.scale, data ?: foreground)
    }
}