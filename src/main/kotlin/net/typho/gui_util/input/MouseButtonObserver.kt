package net.typho.gui_util.input

import net.typho.rendering_util.util.GuiPoint

fun interface MouseButtonObserver {
    fun onMouseButtonPressed(
        button: Int,
        action: Int,
        modifiers: Int,
        pos: GuiPoint
    )
}