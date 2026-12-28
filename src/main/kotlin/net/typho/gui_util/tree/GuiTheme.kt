package net.typho.gui_util.tree

import net.typho.gui_util.context.GuiContext
import net.typho.gui_util.text.FontFamily
import net.typho.standard_util.gui.Color

interface GuiTheme {
    val textColor: Color
    val textSelectionColor: Color
    val clearColor: Color

    fun getFont(context: GuiContext): FontFamily

    fun drawButton(
        context: GuiContext,
        button: GuiButton
    )
}