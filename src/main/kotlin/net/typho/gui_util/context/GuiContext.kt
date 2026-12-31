package net.typho.gui_util.context

import net.typho.gui_util.text.FontFamily
import net.typho.gui_util.text.StyledTextSupplier
import net.typho.rendering_util.api.GpuTexture2D
import net.typho.rendering_util.api.ScissorStack
import net.typho.standard_util.gui.Color
import net.typho.standard_util.gui.ElementOffset
import net.typho.standard_util.gui.GuiPoint
import net.typho.standard_util.gui.GuiRect

/**
 * Coordinate origin is top left, units are pixels.
 */
interface GuiContext {
    val scissor: ScissorStack
    val transform: TransformStack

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

    fun drawBox(
        rect: GuiRect,
        color: Color
    ) = drawBox(
        rect.minX.toFloat(), rect.minY.toFloat(),
        rect.maxX.toFloat(), rect.maxY.toFloat(),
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

    fun drawBoxGradient(
        rect: GuiRect,
        color0: Color,
        color1: Color,
        color2: Color,
        color3: Color
    ) = drawBoxGradient(
        rect.minX.toFloat(), rect.minY.toFloat(),
        rect.maxX.toFloat(), rect.maxY.toFloat(),
        color0,
        color1,
        color2,
        color3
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

    fun drawTexturedBox(
        texture: GpuTexture2D,
        minX: Float, minY: Float,
        maxX: Float, maxY: Float,
        minU: Float, minV: Float,
        maxU: Float, maxV: Float,
        color: Color
    ) = drawTexturedBoxGradient(
        texture,
        minX, minY,
        maxX, maxY,
        minU, minV,
        maxU, maxV,
        color,
        color,
        color,
        color
    )

    fun drawTexturedBox(
        texture: GpuTexture2D,
        rect: GuiRect,
        minU: Float, minV: Float,
        maxU: Float, maxV: Float,
        color: Color
    ) = drawTexturedBox(
        texture,
        rect.minX.toFloat(), rect.minY.toFloat(),
        rect.maxX.toFloat(), rect.maxY.toFloat(),
        minU, minV,
        maxU, maxV,
        color
    )

    fun drawTexturedBoxGradient(
        texture: GpuTexture2D,
        minX: Float, minY: Float,
        maxX: Float, maxY: Float,
        minU: Float, minV: Float,
        maxU: Float, maxV: Float,
        color0: Color,
        color1: Color,
        color2: Color,
        color3: Color
    ) = drawTexturedQuadGradient(
        texture,
        minX, minY, minU, minV, color0,
        minX, maxY, minU, maxV, color1,
        maxX, maxY, maxU, maxV, color2,
        maxX, minY, maxU, minV, color3
    )

    fun drawTexturedBoxGradient(
        texture: GpuTexture2D,
        rect: GuiRect,
        minU: Float, minV: Float,
        maxU: Float, maxV: Float,
        color0: Color,
        color1: Color,
        color2: Color,
        color3: Color
    ) = drawTexturedBoxGradient(
        texture,
        rect.minX.toFloat(), rect.minY.toFloat(),
        rect.maxX.toFloat(), rect.maxY.toFloat(),
        minU, minV,
        maxU, maxV,
        color0,
        color1,
        color2,
        color3
    )

    fun drawTexturedQuad(
        texture: GpuTexture2D,
        x0: Float, y0: Float, u0: Float, v0: Float,
        x1: Float, y1: Float, u1: Float, v1: Float,
        x2: Float, y2: Float, u2: Float, v2: Float,
        x3: Float, y3: Float, u3: Float, v3: Float,
        color: Color
    ) = drawTexturedQuadGradient(
        texture,
        x0, y0, u0, v0, color,
        x1, y1, u1, v1, color,
        x2, y2, u2, v2, color,
        x3, y3, u3, v3, color
    )

    /**
     * Draws as two triangles (0, 1, 2 and 2, 3, 0), so a non-parallelogram with a gradient will look weird and be dependent on vertex order.
     */
    fun drawTexturedQuadGradient(
        texture: GpuTexture2D,
        x0: Float, y0: Float, u0: Float, v0: Float, color0: Color,
        x1: Float, y1: Float, u1: Float, v1: Float, color1: Color,
        x2: Float, y2: Float, u2: Float, v2: Float, color2: Color,
        x3: Float, y3: Float, u3: Float, v3: Float, color3: Color
    )

    fun drawSingleChannelTexturedBox(
        texture: GpuTexture2D,
        minX: Float, minY: Float,
        maxX: Float, maxY: Float,
        minU: Float, minV: Float,
        maxU: Float, maxV: Float,
        color: Color
    ) = drawSingleChannelTexturedBoxGradient(
        texture,
        minX, minY,
        maxX, maxY,
        minU, minV,
        maxU, maxV,
        color,
        color,
        color,
        color
    )

    fun drawSingleChannelTexturedBox(
        texture: GpuTexture2D,
        rect: GuiRect,
        minU: Float, minV: Float,
        maxU: Float, maxV: Float,
        color: Color
    ) = drawSingleChannelTexturedBox(
        texture,
        rect.minX.toFloat(), rect.minY.toFloat(),
        rect.maxX.toFloat(), rect.maxY.toFloat(),
        minU, minV,
        maxU, maxV,
        color
    )

    fun drawSingleChannelTexturedBoxGradient(
        texture: GpuTexture2D,
        minX: Float, minY: Float,
        maxX: Float, maxY: Float,
        minU: Float, minV: Float,
        maxU: Float, maxV: Float,
        color0: Color,
        color1: Color,
        color2: Color,
        color3: Color
    ) = drawSingleChannelTexturedQuadGradient(
        texture,
        minX, minY, minU, minV, color0,
        minX, maxY, minU, maxV, color1,
        maxX, maxY, maxU, maxV, color2,
        maxX, minY, maxU, minV, color3
    )

    fun drawSingleChannelTexturedBoxGradient(
        texture: GpuTexture2D,
        rect: GuiRect,
        minU: Float, minV: Float,
        maxU: Float, maxV: Float,
        color0: Color,
        color1: Color,
        color2: Color,
        color3: Color
    ) = drawSingleChannelTexturedBoxGradient(
        texture,
        rect.minX.toFloat(), rect.minY.toFloat(),
        rect.maxX.toFloat(), rect.maxY.toFloat(),
        minU, minV,
        maxU, maxV,
        color0,
        color1,
        color2,
        color3
    )

    fun drawSingleChannelTexturedQuad(
        texture: GpuTexture2D,
        x0: Float, y0: Float, u0: Float, v0: Float,
        x1: Float, y1: Float, u1: Float, v1: Float,
        x2: Float, y2: Float, u2: Float, v2: Float,
        x3: Float, y3: Float, u3: Float, v3: Float,
        color: Color
    ) = drawSingleChannelTexturedQuadGradient(
        texture,
        x0, y0, u0, v0, color,
        x1, y1, u1, v1, color,
        x2, y2, u2, v2, color,
        x3, y3, u3, v3, color
    )

    /**
     * Draws as two triangles (0, 1, 2 and 2, 3, 0), so a non-parallelogram with a gradient will look weird and be dependent on vertex order.
     */
    fun drawSingleChannelTexturedQuadGradient(
        texture: GpuTexture2D,
        x0: Float, y0: Float, u0: Float, v0: Float, color0: Color,
        x1: Float, y1: Float, u1: Float, v1: Float, color1: Color,
        x2: Float, y2: Float, u2: Float, v2: Float, color2: Color,
        x3: Float, y3: Float, u3: Float, v3: Float, color3: Color
    )

    fun drawRoundedBox(
        minX: Float, minY: Float,
        maxX: Float, maxY: Float,
        radiusX: Float, radiusY: Float,
        color: Color
    )

    fun drawRoundedBox(
        rect: GuiRect,
        radiusX: Float, radiusY: Float,
        color: Color
    ) = drawRoundedBox(
        rect.minX.toFloat(), rect.minY.toFloat(),
        rect.maxX.toFloat(), rect.maxY.toFloat(),
        radiusX, radiusY,
        color
    )

    fun drawCircle(
        x: Float, y: Float,
        radiusX: Float, radiusY: Float,
        color: Color
    )

    fun getFont(family: String, fontSize: Float): FontFamily

    fun drawText(text: CharSequence, color: Color, family: FontFamily, position: GuiPoint) = drawText(
        { it.accept(text) },
        color,
        family,
        position
    )

    fun drawText(text: StyledTextSupplier, color: Color, family: FontFamily, position: GuiPoint)

    fun clear(color: Color)

    fun flush()
}