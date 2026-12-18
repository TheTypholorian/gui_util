package net.typho.gui_util.context

import net.typho.rendering_util.api.GpuShader
import net.typho.rendering_util.api.RenderContext
import net.typho.rendering_util.api.ShaderInterface

open class GuiQuadShaderInterface(
    context: RenderContext,
    shader: GpuShader<*>
) : ShaderInterface {
    @JvmField
    val pixelInfo = shader.attachUniform("PixelInfo", GuiPixelInfoBuffer(context))

    override fun close() {
        pixelInfo.close()
    }
}