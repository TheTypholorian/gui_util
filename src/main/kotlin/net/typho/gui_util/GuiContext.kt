package net.typho.gui_util

import net.typho.gui_util.text.StyledTextSupplier
import net.typho.rendering_util.api.ScissorStack
import net.typho.rendering_util.util.Color
import net.typho.rendering_util.util.ElementOffset

/**
 * Coordinate origin is top left, units are pixels.
 */
interface GuiContext {
    val scissor: ScissorStack

    fun drawBox(
        minX: Float, minY: Float,
        maxX: Float, maxY: Float,
        color: Color
    ) = drawBoxGradient(
        minX, minY,
        maxX, maxY,
        color,
        color,
        color,
        color
    )

    fun drawBoxGradient(
        minX: Float, minY: Float,
        maxX: Float, maxY: Float,
        color0: Color,
        color1: Color,
        color2: Color,
        color3: Color
    ) = drawQuadGradient(
        minX, minY, color0,
        minX, maxY, color1,
        maxX, maxY, color2,
        maxX, minY, color3
    )

    fun drawQuad(
        x0: Float, y0: Float,
        x1: Float, y1: Float,
        x2: Float, y2: Float,
        x3: Float, y3: Float,
        color: Color
    ) = drawQuadGradient(
        x0, y0, color,
        x1, y1, color,
        x2, y2, color,
        x3, y3, color
    )

    /**
     * Draws as two triangles (0, 1, 2 and 2, 3, 0), so a non-parallelogram with a gradient will look weird and be dependent on vertex order.
     */
    fun drawQuadGradient(
        x0: Float, y0: Float, color0: Color,
        x1: Float, y1: Float, color1: Color,
        x2: Float, y2: Float, color2: Color,
        x3: Float, y3: Float, color3: Color
    )

    fun compileText(text: String): CompiledText

    fun drawText(text: String, position: ElementOffset, colorMultiplier: Color = Color.black) = drawText(StyledTextSupplier.Unstyled(text), position, colorMultiplier)

    fun drawText(text: StyledTextSupplier, position: ElementOffset, colorMultiplier: Color = Color.black)

    fun clear(color: Color)

    interface CompiledText : AutoCloseable {
        val text: String
        val width: Float
        val height: Float

        fun recompile(text: String): CompiledText
    }

    class TextCache(
        text: String
    ) : AutoCloseable {
        private var lastContext: GuiContext? = null
        private var value: CompiledText? = null
        var text = text
            set(value) {
                field = value
                this.value = this.value?.recompile(value)
            }

        @Suppress("UNCHECKED_CAST")
        fun <T : CompiledText> getCachedValue(context: GuiContext, create: () -> T): T {
            if (lastContext != context) {
                lastContext = context
                value?.close()
                return create().also { value = it }
            }

            return value as T
        }

        override fun close() {
            lastContext = null
            value?.close()
            value = null
        }
    }
}