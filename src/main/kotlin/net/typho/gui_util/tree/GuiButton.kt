package net.typho.gui_util.tree

import net.typho.gui_util.GuiContext
import net.typho.gui_util.text.StyledTextSupplier
import net.typho.rendering_util.util.Anchor
import net.typho.rendering_util.util.Color

open class GuiButton(
    @JvmField
    val text: StyledTextSupplier?,
    @JvmField
    val color: Color,
    @JvmField
    val hoveredColor: Color
) : GuiLeaf() {
    var hovered = false
    	private set

    override fun onCursorMoved(x: Int, y: Int) {
        if (bounds.size.contains(x, y)) {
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
        context.clear(Color.green)
        context.drawRoundedBox(0f, 0f, bounds.width.toFloat(), bounds.height.toFloat(), 20f, 20f, if (hovered) hoveredColor else color)
        context.drawCircle(30f, 30f, 15f, 8f, Color.magenta)
        text?.let { context.drawText(it, Anchor.MIDDLE of bounds.size moves Anchor.MIDDLE) }
    }

    override fun close() {
    }
}