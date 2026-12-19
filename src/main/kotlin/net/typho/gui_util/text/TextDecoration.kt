package net.typho.gui_util.text

import net.typho.gui_util.context.GuiContext
import net.typho.rendering_util.util.Color

interface TextDecoration<V> {
    fun renderBeforeText(
        context: GuiContext,
        data: V,
        font: Font,
        foreground: Color,
        glyph: Glyph,
        x: Float,
        y: Float
    )

    fun renderAfterText(
        context: GuiContext,
        data: V,
        font: Font,
        foreground: Color,
        glyph: Glyph,
        x: Float,
        y: Float
    )
}