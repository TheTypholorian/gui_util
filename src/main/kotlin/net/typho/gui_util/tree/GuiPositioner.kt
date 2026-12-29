package net.typho.gui_util.tree

import net.typho.standard_util.gui.GuiRect

interface GuiPositioner {
    fun getLeafPosition(leaf: GuiLeaf, desired: GuiRect?): GuiRect?
}