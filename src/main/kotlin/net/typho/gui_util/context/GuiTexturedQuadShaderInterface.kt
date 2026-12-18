package net.typho.gui_util.context

import net.typho.rendering_util.api.GpuShader
import net.typho.rendering_util.api.RenderContext

open class GuiTexturedQuadShaderInterface(
    context: RenderContext,
    shader: GpuShader<*>
) : GuiQuadShaderInterface(context, shader) {
    @JvmField
    val texture = shader.attachTexture("u_Texture")
}