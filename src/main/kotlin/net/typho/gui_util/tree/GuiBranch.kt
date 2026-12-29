package net.typho.gui_util.tree

import net.typho.gui_util.context.GuiContext
import net.typho.gui_util.util.ObservableList
import net.typho.standard_util.gui.GuiPoint
import net.typho.standard_util.gui.GuiRect

abstract class GuiBranch : GuiLeaf(), GuiPositioner {
    @JvmField
    val children = ObservableList<GuiLeaf>(
        {
            if (it.parent != null) {
                throw IllegalStateException("GuiLeaf $it must be removed from its parent before being added to another branch")
            }

            it.parent = this
            it.onAdded(this)

            if (it.dirty) {
                it.dirty = false
                markDirty()
            }
        },
        {
            it.parent = null
            it.onRemoved(this)
        }
    )

    open fun drawChildren(context: GuiContext) {
        children.forEach { child ->
            context.scissor.push(child.bounds)
            child.draw(context)
            context.scissor.pop()
        }
    }

    override fun draw(context: GuiContext) {
        drawChildren(context)
    }

    /**
     * Should be heavily cached, as it's called often.
     *
     * Relative to this.
     */
    override fun getLeafPosition(leaf: GuiLeaf, desired: GuiRect?): GuiRect? {
        return null
    }

    override fun onCharTyped(char: Char) {
        children.forEach {
            it.onCharTyped(char)
        }
    }

    override fun onKeyPressed(key: Int, scancode: Int, action: Int, modifiers: Int) {
        children.forEach {
            it.onKeyPressed(key, scancode, action, modifiers)
        }
    }

    override fun onCursorMoved(pos: GuiPoint) {
        children.forEach {
            it.onCursorMoved(pos - it.bounds.pos)
        }
    }

    override fun onMouseButtonPressed(button: Int, action: Int, modifiers: Int, pos: GuiPoint) {
        children.forEach {
            it.onMouseButtonPressed(button, action, modifiers, pos - it.bounds.pos)
        }
    }

    override fun onScroll(x: Double, y: Double, pos: GuiPoint) {
        children.forEach {
            it.onScroll(x, y, pos - it.bounds.pos)
        }
    }

    override fun close() {
        children.forEach { it.close() }
    }
}