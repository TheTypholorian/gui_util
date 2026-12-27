package net.typho.gui_util.tree

import net.typho.gui_util.context.GuiContext

abstract class GuiRoot : GuiBranch() {
    abstract val guiContext: GuiContext
    abstract val theme: GuiTheme
    override val root: GuiRoot
        get() = this
    var dirty = true
    	protected set

    override fun onAdded(parent: GuiBranch) {
        throw UnsupportedOperationException("Cannot add root $this to branch $parent")
    }

    override fun markDirty() {
        dirty = true
    }

    abstract fun shouldClose(): Boolean

    abstract fun update()
}