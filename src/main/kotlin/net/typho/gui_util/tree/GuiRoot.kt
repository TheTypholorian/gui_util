package net.typho.gui_util.tree

import net.typho.gui_util.context.GuiContext

abstract class GuiRoot : GuiBranch() {
    abstract val guiContext: GuiContext
    abstract val theme: GuiTheme
    public override var dirty = true
    abstract var cursorType: Long // TODO

    override fun onAdded(parent: GuiBranch) {
        throw UnsupportedOperationException("Cannot add root $this to branch $parent")
    }

    abstract fun shouldClose(): Boolean

    abstract fun update()
}