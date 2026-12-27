package net.typho.gui_util.tree

import net.typho.gui_util.context.GuiContext
import net.typho.rendering_util.util.Color

interface GuiTheme {
    val clearColor: Color

    fun drawButton(
        context: GuiContext,
        button: GuiButton
    )
}