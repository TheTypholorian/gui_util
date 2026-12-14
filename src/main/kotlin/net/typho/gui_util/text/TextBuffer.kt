package net.typho.gui_util.text

import net.typho.rendering_util.api.GpuDataType
import net.typho.rendering_util.api.GpuPrimitiveType
import net.typho.rendering_util.api.RenderPass
import net.typho.rendering_util.util.QuadVertexArray

class TextBuffer(
    @JvmField
    val atlas: FontAtlas,
    @JvmField
    val vertexArray: QuadVertexArray,
    @JvmField
    val width: Float,
    @JvmField
    val height: Float
) : AutoCloseable {
    override fun close() {
        vertexArray.close()
    }

    fun draw(pass: RenderPass) {
        pass.vertexArray = vertexArray.get()
        pass.setUniform("u_Texture", atlas.texture)
        pass.drawIndexed(GpuPrimitiveType.TRIANGLES, vertexArray.indexCount, GpuDataType.UNSIGNED_INT)
    }
}