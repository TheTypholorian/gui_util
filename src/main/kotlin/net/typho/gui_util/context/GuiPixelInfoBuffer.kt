package net.typho.gui_util.context

import net.typho.rendering_util.api.GpuUniformBuffer
import net.typho.rendering_util.api.RenderContext
import net.typho.rendering_util.api.UniformType
import net.typho.rendering_util.opengl.GlBufferUsage
import net.typho.standard_util.gui.GuiSize
import org.joml.Matrix4fc

class GuiPixelInfoBuffer(
    context: RenderContext
) : GpuUniformBuffer(
    context,
    GlBufferUsage.DYNAMIC_DRAW,
    UniformType.Matrix4,
    UniformType.Int2,
) {
    fun set(
        size: GuiSize,
        transform: Matrix4fc
    ) {
        setMutableMatrix(0, transform)
        set(1, size.toVector2i())
    }
}