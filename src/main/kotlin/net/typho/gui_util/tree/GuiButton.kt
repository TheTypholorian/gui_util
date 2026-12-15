package net.typho.gui_util.tree

import net.typho.gui_util.GuiContext
import net.typho.rendering_util.util.Anchor
import net.typho.rendering_util.util.Color

open class GuiButton(
    text: String?,
    @JvmField
    val color: Color,
    @JvmField
    val hoveredColor: Color,
    @JvmField
    val textColor: Color
) : GuiLeaf() {
    @JvmField
    val text = GuiContext.TextCache(text ?: "")
    var hovered = false
    	private set

    override fun onCursorMoved(x: Int, y: Int) {
        if (bounds.dimensions.contains(x, y)) {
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

        super.onCursorMoved(x, y)
    }

    override fun draw(context: GuiContext) {
        context.clear(if (hovered) hoveredColor else color)
        context.drawText(text, Anchor.MIDDLE of bounds.dimensions moves Anchor.MIDDLE, textColor)
    }

    override fun close() {
        text.close()
    }
}