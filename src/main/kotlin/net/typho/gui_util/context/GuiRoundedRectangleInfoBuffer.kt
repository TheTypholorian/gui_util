package net.typho.gui_util.context

import net.typho.rendering_util.api.GpuUniformBuffer
import net.typho.rendering_util.api.RenderContext
import net.typho.rendering_util.api.UniformType
import net.typho.rendering_util.opengl.GlBufferUsage
import org.joml.Vector2f

class GuiRoundedRectangleInfoBuffer(
    context: RenderContext
) : GpuUniformBuffer(
    context,
    GlBufferUsage.DYNAMIC_DRAW,
    UniformType.Float2,
    UniformType.Float2
) {
    fun set(
        width: Float,
        height: Float,
        radiusX: Float,
        radiusY: Float
    ) {
        set(0, Vector2f(width / 2, height / 2))
        set(1, Vector2f(radiusX, radiusY))
    }
}