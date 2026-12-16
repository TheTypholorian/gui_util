package net.typho.gui_util.text

import net.typho.gui_util.GuiContext
import net.typho.rendering_util.util.Color

object HighlightTextDecoration : TextDecoration<Color> {
    override fun renderBeforeText(
        context: GuiContext,
        data: Color,
        font: FontFamilyAtlas.Font,
        foreground: Color,
        minX: Float,
        minY: Float,
        maxX: Float,
        maxY: Float
    ) {
        context.drawBox(minX, minY, maxX, maxY, data)
    }

    override fun renderAfterText(
        context: GuiContext,
        data: Color,
        font: FontFamilyAtlas.Font,
        foreground: Color,
        minX: Float,
        minY: Float,
        maxX: Float,
        maxY: Float
    ) {
    }
}