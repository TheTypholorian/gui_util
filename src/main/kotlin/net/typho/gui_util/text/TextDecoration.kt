package net.typho.gui_util.text

import net.typho.gui_util.GuiContext
import net.typho.rendering_util.util.Color

interface TextDecoration<V : Any> {
    fun renderBeforeText(
        context: GuiContext,
        data: V,
        font: FontFamilyAtlas.Font,
        foreground: Color,
        minX: Float,
        minY: Float,
        maxX: Float,
        maxY: Float
    )

    fun renderAfterText(
        context: GuiContext,
        data: V,
        font: FontFamilyAtlas.Font,
        foreground: Color,
        minX: Float,
        minY: Float,
        maxX: Float,
        maxY: Float
    )
}