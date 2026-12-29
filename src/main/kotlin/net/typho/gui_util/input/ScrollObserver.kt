package net.typho.gui_util.input

import net.typho.standard_util.gui.GuiPoint

fun interface ScrollObserver {
    fun onScroll(
        x: Double,
        y: Double,
        pos: GuiPoint
    )
}