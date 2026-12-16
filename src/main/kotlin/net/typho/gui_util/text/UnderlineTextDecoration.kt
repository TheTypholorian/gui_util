package net.typho.gui_util.text

import net.typho.gui_util.GuiContext
import net.typho.rendering_util.util.Color

object UnderlineTextDecoration : TextDecoration<Unit> {
    override fun renderBeforeText(
        context: GuiContext,
        data: Unit,
        font: FontFamilyAtlas.Font,
        foreground: Color,
        minX: Float,
        minY: Float,
        maxX: Float,
        maxY: Float
    ) {
    }

    override fun renderAfterText(
        context: GuiContext,
        data: Unit,
        font: FontFamilyAtlas.Font,
        foreground: Color,
        minX: Float,
        minY: Float,
        maxX: Float,
        maxY: Float
    ) {
        // stb doesn't provide underline metrics so this is good enough
        val y = minY - font.descent * font.scale - 3
        context.drawBox(minX + 1, y, maxX - 1, y + 1, foreground)
    }
}