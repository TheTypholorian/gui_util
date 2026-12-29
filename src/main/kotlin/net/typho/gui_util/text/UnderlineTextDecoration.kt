package net.typho.gui_util.text

import net.typho.gui_util.context.GuiContext
import net.typho.standard_util.gui.Color

object UnderlineTextDecoration : TextDecoration<Color?> {
    override fun renderAfterText(
        context: GuiContext,
        data: Color?,
        font: Font,
        foreground: Color,
        x: Float,
        y: Float
    ) = object : TextDecorationRenderVisitor {
        var minX = x
        var maxX = x
        var y = y

        override fun newLine(x: Float, y: Float) {
            finish()
            this.minX = x
            this.maxX = x
            this.y = y
        }

        override fun render(char: Char, minX: Float, maxX: Float) {
            this.maxX = maxX
        }

        override fun finish() {
            if (maxX > minX) {
                val y = y + font.ascent
                context.drawBox(
                    minX,
                    y - font.underlineOffset + font.underlineHeight.coerceAtLeast(1f),
                    maxX,
                    y - font.underlineOffset,
                    data ?: foreground
                )
            }
        }
    }
}