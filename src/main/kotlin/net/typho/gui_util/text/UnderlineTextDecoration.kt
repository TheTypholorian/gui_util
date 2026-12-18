package net.typho.gui_util.text

import net.typho.gui_util.context.GuiContext
import net.typho.rendering_util.util.Color
import org.lwjgl.stb.STBTTPackedchar

object UnderlineTextDecoration : TextDecoration<Unit> {
    override fun renderBeforeText(
        context: GuiContext,
        data: Unit,
        font: FontFamilyAtlas.Font,
        foreground: Color,
        glyph: STBTTPackedchar,
        x: Float,
        y: Float
    ) {
    }

    override fun renderAfterText(
        context: GuiContext,
        data: Unit,
        font: FontFamilyAtlas.Font,
        foreground: Color,
        glyph: STBTTPackedchar,
        x: Float,
        y: Float
    ) {
        // stb doesn't provide underline metrics so this is good enough
        val y = y + font.descent * font.scale
        context.drawBox(x, y + 3, x + glyph.xadvance(), y + 2, foreground)
    }
}