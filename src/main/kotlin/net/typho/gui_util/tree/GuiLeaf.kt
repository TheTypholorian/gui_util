package net.typho.gui_util.tree

import net.typho.gui_util.context.GuiContext
import net.typho.rendering_util.util.GuiPoint
import net.typho.rendering_util.util.GuiRect

abstract class GuiLeaf : AutoCloseable {
    var parent: GuiBranch? = null
    	internal set
    private val bounds0 = GuiRect.MinMax()
    /**
     * Relative to parent
     */
    open var bounds: GuiRect
        get() = parent?.getLeafPosition(this) ?: bounds0
        set(value) {
            bounds0.set(value)
        }
    // TODO cache?
    open val root: GuiRoot
        get() = parent?.root ?: parent as? GuiRoot ?: throw IllegalStateException("Gui leaf $this must extend or be a child of a GuiRoot")

    open fun onAdded(parent: GuiBranch) = Unit

    open fun onRemoved(parent: GuiBranch) = Unit

    // TODO content scaling
    /**
     * Coordinates are relative to (and restricted to) this leaf.
     */
    abstract fun draw(context: GuiContext)

    open fun markDirty() = root.markDirty()

    // TODO focus
    open fun onKeyPressed(
        key: Int,
        scancode: Int,
        action: Int,
        modifiers: Int
    ) = Unit

    open fun onCharTyped(character: Char) = Unit

    /**
     * Coordinates are relative to this leaf, but input will be received for any cursor input across the entire window.
     */
    open fun onMouseButtonPressed(
        button: Int,
        action: Int,
        modifiers: Int,
        pos: GuiPoint
    ) = Unit

    /**
     * Coordinates are relative to this leaf, but input will be received for any cursor movement across the entire window.
     */
    open fun onCursorMoved(pos: GuiPoint) = Unit

    override fun close() {
    }
}