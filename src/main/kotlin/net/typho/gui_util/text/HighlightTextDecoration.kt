package net.typho.gui_util.text

import net.typho.gui_util.context.GuiContext
import net.typho.rendering_util.util.Color
import org.lwjgl.stb.STBTTPackedchar

object HighlightTextDecoration : TextDecoration<Color> {
    override fun renderBeforeText(
        context: GuiContext,
        data: Color,
        font: FontFamilyAtlas.Font,
        foreground: Color,
        glyph: STBTTPackedchar,
        x: Float,
        y: Float
    ) {
        context.drawBox(x, y + font.descent * font.scale, x + glyph.xadvance(), y + font.ascent * font.scale, data)
    }

    override fun renderAfterText(
        context: GuiContext,
        data: Color,
        font: FontFamilyAtlas.Font,
        foreground: Color,
        glyph: STBTTPackedchar,
        x: Float,
        y: Float
    ) {
    }
}