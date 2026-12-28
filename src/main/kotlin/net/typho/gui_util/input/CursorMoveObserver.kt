package net.typho.gui_util.input

import net.typho.rendering_util.util.GuiPoint

fun interface CursorMoveObserver {
    fun onCursorMoved(pos: GuiPoint)
}