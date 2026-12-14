package net.typho.gui_util.tree

import java.awt.Rectangle

interface GuiPositioner {
    fun getLeafPosition(leaf: GuiLeaf): Rectangle?
}