package net.typho.gui_util.tree

import net.typho.gui_util.text.FontStyles
import net.typho.standard_util.gui.GuiPoint
import net.typho.standard_util.gui.GuiRect

// TODO
open class GuiScrollBranch : GuiBranch() {
    var x = 0
        set(value) {
            if (field != value) {
                field = value
                markDirty()
            }
        }
    var y = 0
        set(value) {
            if (field != value) {
                field = value
                markDirty()
            }
        }

    override fun onScroll(x: Double, y: Double, pos: GuiPoint) {
        this.x += x.toInt()
        this.y += (y.toInt() * root!!.theme.getFont(root!!.guiContext).getFont(FontStyles.REGULAR).lineHeight).toInt()
    }

    override fun getLeafPosition(leaf: GuiLeaf, desired: GuiRect?): GuiRect? {
        desired ?: return null
        return desired.plus(x, y)
    }
}