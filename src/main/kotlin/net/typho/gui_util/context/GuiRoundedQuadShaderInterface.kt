package net.typho.gui_util.context

import net.typho.rendering_util.api.GpuShader
import net.typho.rendering_util.api.RenderContext

open class GuiRoundedQuadShaderInterface(
    context: RenderContext,
    shader: GpuShader<*>
) : GuiQuadShaderInterface(context, shader) {
    @JvmField
    val rectangleInfo = shader.attachUniform("RectangleInfo", GuiRoundedRectangleInfoBuffer(context))

    override fun close() {
        super.close()
        rectangleInfo.close()
    }
}