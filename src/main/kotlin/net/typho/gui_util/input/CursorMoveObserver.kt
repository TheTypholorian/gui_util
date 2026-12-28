package net.typho.gui_util.input

import net.typho.standard_util.gui.GuiPoint

fun interface CursorMoveObserver {
    fun onCursorMoved(pos: GuiPoint)
}