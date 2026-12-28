package net.typho.gui_util.tree

import net.typho.gui_util.context.GuiContext
import net.typho.gui_util.text.FontFamily
import net.typho.rendering_util.util.Color

interface GuiTheme {
    val textColor: Color
    val clearColor: Color

    fun getFont(context: GuiContext): FontFamily

    fun drawButton(
        context: GuiContext,
        button: GuiButton
    )
}