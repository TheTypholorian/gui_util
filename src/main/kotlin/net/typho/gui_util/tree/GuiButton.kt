package net.typho.gui_util.tree

import net.typho.gui_util.context.GuiContext
import net.typho.gui_util.text.StyledTextSupplier
import net.typho.rendering_util.util.GuiPoint
import org.lwjgl.glfw.GLFW.GLFW_PRESS
import org.lwjgl.glfw.GLFW.GLFW_RELEASE

abstract class GuiButton(
    @JvmField
    val text: StyledTextSupplier?
) : GuiLeaf() {
    var hovered = false
    	private set
    var pressed = false
    	private set

    abstract fun onClick(button: Int, pos: GuiPoint)

    override fun onCursorMoved(pos: GuiPoint) {
        if (pos in bounds.size) {
            if (!hovered) {
                markDirty()
            }

            hovered = true
        } else {
            if (hovered) {
                markDirty()
            }

            hovered = false
        }
    }

    override fun onMouseButtonPressed(button: Int, action: Int, modifiers: Int, pos: GuiPoint) {
        when (action) {
            GLFW_PRESS -> {
                if (pos in bounds.size) {
                    if (!pressed) {
                        pressed = true
                        markDirty()
                    }
                }
            }
            GLFW_RELEASE -> {
                if (pressed) {
                    onClick(button, pos)
                    pressed = false
                    markDirty()
                }
            }
        }
    }

    override fun draw(context: GuiContext) {
        root!!.theme.drawButton(context, this)
    }

    override fun close() {
    }
}