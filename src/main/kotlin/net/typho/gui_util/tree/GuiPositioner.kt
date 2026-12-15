package net.typho.gui_util.tree

import net.typho.rendering_util.util.GuiRect

interface GuiPositioner {
    fun getLeafPosition(leaf: GuiLeaf): GuiRect?
}