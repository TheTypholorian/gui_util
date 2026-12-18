package net.typho.gui_util.text

import net.typho.gui_util.context.GuiContext
import net.typho.rendering_util.util.Color
import org.lwjgl.stb.STBTTPackedchar

interface TextDecoration<V : Any> {
    fun renderBeforeText(
        context: GuiContext,
        data: V,
        font: FontFamilyAtlas.Font,
        foreground: Color,
        glyph: STBTTPackedchar,
        x: Float,
        y: Float
    )

    fun renderAfterText(
        context: GuiContext,
        data: V,
        font: FontFamilyAtlas.Font,
        foreground: Color,
        glyph: STBTTPackedchar,
        x: Float,
        y: Float
    )
}