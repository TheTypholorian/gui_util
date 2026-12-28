package net.typho.gui_util.input

import net.typho.standard_util.gui.GuiPoint

fun interface MouseButtonObserver {
    fun onMouseButtonPressed(
        button: Int,
        action: Int,
        modifiers: Int,
        pos: GuiPoint
    )
}