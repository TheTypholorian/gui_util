package net.typho.gui_util.tree

import net.typho.gui_util.context.GuiContext
import net.typho.gui_util.util.ObservableList
import net.typho.rendering_util.util.GuiRect

abstract class GuiBranch : GuiLeaf(), GuiPositioner {
    @JvmField
    val children = ObservableList<GuiLeaf>(
        {
            if (it.parent != null) {
                throw IllegalStateException("GuiLeaf $it must be removed from its parent before being added to another branch")
            }

            it.parent = this
            it.onAdded(this)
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
    override fun getLeafPosition(leaf: GuiLeaf): GuiRect? {
        return null
    }

    override fun onKeyPressed(key: Int, scancode: Int, action: Int, modifiers: Int) {
        children.forEach { it.onKeyPressed(key, scancode, action, modifiers) }
    }

    override fun onCharTyped(character: Char) {
        children.forEach { it.onCharTyped(character) }
    }

    override fun onMouseButtonPressed(button: Int, action: Int, modifiers: Int) {
        children.forEach { it.onMouseButtonPressed(button, action, modifiers) }
    }

    override fun onCursorMoved(x: Int, y: Int) {
        children.forEach {
            val bounds = it.bounds
            it.onCursorMoved(x - bounds.minX, y - bounds.minY)
        }
    }

    override fun close() {
        children.forEach { it.close() }
    }
}