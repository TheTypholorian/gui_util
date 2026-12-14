package net.typho.gui_util.tree

import net.typho.gui_util.GuiContext
import net.typho.rendering_util.util.Color
import org.joml.Vector2i
import kotlin.random.Random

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

    override fun onCursorMoved(x: Double, y: Double) {
        if (bounds.contains(x, y)) {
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

        markDirty()
        text.text = Random.nextInt(33, 127).toChar().toString()

        super.onCursorMoved(x, y)
    }

    override fun draw(context: GuiContext) {
        context.clear(if (hovered) hoveredColor else color)
        context.drawText(text, Vector2i(0, bounds.height), textColor)
    }

    override fun close() {
        text.close()
    }
}