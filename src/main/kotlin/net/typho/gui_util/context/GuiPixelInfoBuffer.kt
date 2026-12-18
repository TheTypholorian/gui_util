package net.typho.gui_util.context

import net.typho.rendering_util.api.GpuUniformBuffer
import net.typho.rendering_util.api.RenderContext
import net.typho.rendering_util.api.UniformType
import net.typho.rendering_util.opengl.GlBufferUsage
import net.typho.rendering_util.util.GuiPoint
import net.typho.rendering_util.util.GuiSize

class GuiPixelInfoBuffer(
    context: RenderContext
) : GpuUniformBuffer(
    context,
    GlBufferUsage.DYNAMIC_DRAW,
    UniformType.Int2,
    UniformType.Int2
) {
    fun set(
        size: GuiSize,
        offset: GuiPoint
    ) {
        set(0, size.toVector2i())
        set(1, offset.toVector2i())
    }
}