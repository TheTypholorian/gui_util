package net.typho.gui_util.tree

import net.typho.gui_util.context.GuiContext
import net.typho.gui_util.input.*
import net.typho.standard_util.gui.GuiPoint
import net.typho.standard_util.gui.GuiRect

abstract class GuiLeaf : AutoCloseable, CharTypeObserver, CursorMoveObserver, KeyPressObserver, MouseButtonObserver, ScrollObserver {
    var parent: GuiBranch? = null
    	internal set
    private val bounds0 = GuiRect.MinMax()
    /**
     * Relative to parent
     */
    open var bounds: GuiRect
        get() = parent?.getLeafPosition(this, bounds0) ?: bounds0
        set(value) {
            bounds0.set(value)
            onBoundsChanged() // TODO
        }
    // TODO cache?
    open val root: GuiRoot?
        get() = parent?.root ?: parent as? GuiRoot
    internal open var dirty = false

    open fun onAdded(parent: GuiBranch) = Unit

    open fun onRemoved(parent: GuiBranch) = Unit

    open fun onBoundsChanged() = Unit

    // TODO content scaling
    /**
     * Coordinates are relative to (and restricted to) this leaf.
     */
    abstract fun draw(context: GuiContext)

    fun markDirty() {
        val root = root

        if (root == null) {
            dirty = true
        } else {
            root.markDirty()
        }
    }

    override fun onCharTyped(char: Char) = Unit

    /**
     * Coordinates are relative to this leaf, but input will be received for any cursor movement across the entire window.
     */
    override fun onCursorMoved(pos: GuiPoint) = Unit

    // TODO focus
    override fun onKeyPressed(
        key: Int,
        scancode: Int,
        action: Int,
        modifiers: Int
    ) = Unit

    /**
     * Coordinates are relative to this leaf, but input will be received for any cursor input across the entire window.
     */
    override fun onMouseButtonPressed(
        button: Int,
        action: Int,
        modifiers: Int,
        pos: GuiPoint
    ) = Unit

    /**
     * Coordinates are relative to this leaf, but input will be received for any scrolling across the entire window.
     */
    override fun onScroll(
        x: Double,
        y: Double,
        pos: GuiPoint
    )  = Unit

    override fun close() {
    }
}