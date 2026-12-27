package net.typho.gui_util.tree

import net.typho.gui_util.context.GuiContext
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
        context.drawRoundedBox(0f, 0f, bounds.width.toFloat(), bounds.height.toFloat(), 10f, 10f, if (hovered) hoveredColor else color)
        context.drawRoundedBox(4f, 4f, bounds.width.toFloat() - 4f, bounds.height.toFloat() - 4f, 10f, 10f, color)
        text?.let { context.drawText(it, context.getFont("fonts/JetBrainsMono", 22f), Anchor.MIDDLE of bounds.size moves Anchor.MIDDLE) }
    }

    override fun close() {
    }
}