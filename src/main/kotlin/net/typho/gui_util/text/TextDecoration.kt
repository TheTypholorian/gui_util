package net.typho.gui_util.text

import net.typho.gui_util.context.GuiContext
import net.typho.rendering_util.util.Color

interface TextDecoration<V> {
    fun renderBeforeText(
        context: GuiContext,
        data: V,
        font: Font,
        foreground: Color,
        x: Float,
        y: Float
    ): TextDecorationRenderVisitor? = null

    fun renderAfterText(
        context: GuiContext,
        data: V,
        font: Font,
        foreground: Color,
        x: Float,
        y: Float
    ): TextDecorationRenderVisitor? = null
}