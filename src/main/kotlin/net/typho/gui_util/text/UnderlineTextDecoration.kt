package net.typho.gui_util.text

import net.typho.gui_util.context.GuiContext
import net.typho.rendering_util.util.Color

object UnderlineTextDecoration : TextDecoration<Color?> {
    override fun renderBeforeText(
        context: GuiContext,
        data: Color?,
        font: Font,
        foreground: Color,
        glyph: Glyph,
        x: Float,
        y: Float
    ) {
    }

    override fun renderAfterText(
        context: GuiContext,
        data: Color?,
        font: Font,
        foreground: Color,
        glyph: Glyph,
        x: Float,
        y: Float
    ) {
        context.drawBox(
            x,
            y + font.underlineOffset,
            x + glyph.xAdvance,
            y + font.underlineOffset + font.underlineHeight,
            data ?: foreground
        )
    }
}