package net.typho.gui_util

import net.typho.gui_util.resources.FontLoader
import net.typho.gui_util.resources.ShaderLoader
import net.typho.gui_util.text.StyledTextSupplier
import net.typho.rendering_util.api.*
import net.typho.rendering_util.glfw.GlfwWindow
import net.typho.rendering_util.opengl.GlBufferTarget
import net.typho.rendering_util.opengl.GlBufferUsage
import net.typho.rendering_util.util.*
import org.joml.Vector2f
import java.nio.ByteBuffer

abstract class GuiContextImpl(
    @JvmField
    val parent: RenderContext,
    @JvmField
    val shaders: ShaderLoader = ShaderLoader(parent),
    @JvmField
    val fonts: FontLoader = FontLoader(parent, 128, null)
) : GuiContext, AutoCloseable {
    companion object {
        const val BATCH_SIZE = 1024
    }

    abstract val framebufferSize: GuiSize

    @JvmField
    val quadPipeline = parent.createPipeline(RenderSetup(shaders.get(
        GuiVertexFormats.quad,
        listOf("f_Color"),
        vertex = "assets/gui_util/shaders/quad.vsh",
        fragment = "assets/gui_util/shaders/quad.fsh"
    )))
    @JvmField
    val roundedQuadPipeline = parent.createPipeline(RenderSetup(shaders.get(
        GuiVertexFormats.roundedQuad,
        listOf("f_Color"),
        vertex = "assets/gui_util/shaders/rounded_quad.vsh",
        fragment = "assets/gui_util/shaders/rounded_quad.fsh"
    )))
    @JvmField
    val circlePipeline = parent.createPipeline(RenderSetup(shaders.get(
        GuiVertexFormats.roundedQuad,
        listOf("f_Color"),
        vertex = "assets/gui_util/shaders/rounded_quad.vsh",
        fragment = "assets/gui_util/shaders/circle.fsh"
    )))
    @JvmField
    val textPipeline = parent.createPipeline(RenderSetup(shaders.get(
        GuiVertexFormats.text,
        listOf("f_Color"),
        vertex = "assets/gui_util/shaders/text.vsh",
        fragment = "assets/gui_util/shaders/text.fsh"
    )))

    // TODO persistent map
    @JvmField
    val tempBuffers = mutableMapOf<GpuVertexFormat, QuadVertexArray>()

    fun getTempBuffer(format: GpuVertexFormat) = tempBuffers.computeIfAbsent(format) {
        QuadVertexArray(parent, it, GlBufferUsage.STREAM_DRAW, BATCH_SIZE)
    }

    @JvmField
    val tempQuadBuffer = getTempBuffer(GuiVertexFormats.quad)
    @JvmField
    val tempRoundedQuadBuffer = getTempBuffer(GuiVertexFormats.roundedQuad)

    override fun drawQuadGradient(
        x0: Float, y0: Float, color0: Color,
        x1: Float, y1: Float, color1: Color,
        x2: Float, y2: Float, color2: Color,
        x3: Float, y3: Float, color3: Color
    ) {
        val scissor = scissor.current()
        parent.uploadToBuffer(GlBufferTarget.ARRAY_BUFFER, tempQuadBuffer.vertexBuffer.slice()) {
            putFloat(x0 + scissor.minX).putFloat(y0 + scissor.minY).putFloat(0f).putColor(color0)
            putFloat(x1 + scissor.minX).putFloat(y1 + scissor.minY).putFloat(0f).putColor(color1)
            putFloat(x2 + scissor.minX).putFloat(y2 + scissor.minY).putFloat(0f).putColor(color2)
            putFloat(x3 + scissor.minX).putFloat(y3 + scissor.minY).putFloat(0f).putColor(color3)
        }
        parent.createPass(quadPipeline).use { pass ->
            pass.vertexArray = tempQuadBuffer.get()
            pass.setUniform("u_ScreenSize", framebufferSize)
            pass.setUniform("u_Offset", GuiPoint.zero)
            pass.drawIndexed(GpuPrimitiveType.TRIANGLES, tempQuadBuffer.indexCount, GpuDataType.UNSIGNED_INT)
        }
    }

    override fun drawRoundedBox(
        minX: Float,
        minY: Float,
        maxX: Float,
        maxY: Float,
        radiusX: Float,
        radiusY: Float,
        color: Color
    ) {
        val scissor = scissor.current()
        parent.uploadToBuffer(GlBufferTarget.ARRAY_BUFFER, tempRoundedQuadBuffer.vertexBuffer.slice()) {
            putFloat(minX + scissor.minX).putFloat(minY + scissor.minY).putFloat(0f).putColor(color).putFloat(0f).putFloat(0f)
            putFloat(minX + scissor.minX).putFloat(maxY + scissor.minY).putFloat(0f).putColor(color).putFloat(0f).putFloat(maxY - minY)
            putFloat(maxX + scissor.minX).putFloat(maxY + scissor.minY).putFloat(0f).putColor(color).putFloat(maxX - minX).putFloat(maxY - minY)
            putFloat(maxX + scissor.minX).putFloat(minY + scissor.minY).putFloat(0f).putColor(color).putFloat(maxX - minX).putFloat(0f)
        }
        parent.createPass(roundedQuadPipeline).use { pass ->
            pass.vertexArray = tempRoundedQuadBuffer.get()
            pass.setUniform("u_ScreenSize", framebufferSize)
            pass.setUniform("u_RectangleSize", Vector2f((maxX - minX) / 2, (maxY - minY) / 2))
            pass.setUniform("u_CornerRadius", Vector2f(radiusX, radiusY))
            pass.drawIndexed(GpuPrimitiveType.TRIANGLES, tempRoundedQuadBuffer.indexCount, GpuDataType.UNSIGNED_INT)
        }
    }

    override fun drawCircle(
        x: Float,
        y: Float,
        radiusX: Float,
        radiusY: Float,
        color: Color
    ) {
        val scissor = scissor.current()
        parent.uploadToBuffer(GlBufferTarget.ARRAY_BUFFER, tempRoundedQuadBuffer.vertexBuffer.slice()) {
            putFloat(x - radiusX + scissor.minX).putFloat(y - radiusY + scissor.minY).putFloat(0f).putColor(color).putFloat(-radiusX).putFloat(-radiusY)
            putFloat(x - radiusX + scissor.minX).putFloat(y + radiusY + scissor.minY).putFloat(0f).putColor(color).putFloat(-radiusX).putFloat(radiusY)
            putFloat(x + radiusX + scissor.minX).putFloat(y + radiusY + scissor.minY).putFloat(0f).putColor(color).putFloat(radiusX).putFloat(radiusY)
            putFloat(x + radiusX + scissor.minX).putFloat(y - radiusY + scissor.minY).putFloat(0f).putColor(color).putFloat(radiusX).putFloat(-radiusY)
        }
        parent.createPass(circlePipeline).use { pass ->
            pass.vertexArray = tempRoundedQuadBuffer.get()
            pass.setUniform("u_ScreenSize", framebufferSize)
            pass.setUniform("u_Radius", Vector2f(radiusX, radiusY))
            pass.drawIndexed(GpuPrimitiveType.TRIANGLES, tempRoundedQuadBuffer.indexCount, GpuDataType.UNSIGNED_INT)
        }
    }

    open inner class BatchedDrawImpl(
        @JvmField
        val format: GpuVertexFormat,
        @JvmField
        val renderer: GuiContext.BatchedDrawRenderer
    ) : GuiContext.BatchedDraw {
        @JvmField
        val buffer = getTempBuffer(format)
        var mapped: GpuBuffer.Mapped? = null
            protected set
        var written = 0
            protected set

        // TODO persistent mapping
        fun map() = mapped ?: parent.mapBuffer(GlBufferTarget.ARRAY_BUFFER, buffer.vertexBuffer.slice()).also { mapped = it }

        override fun flush() {
            if (written > 0) {
                mapped?.close()
                mapped = null
                renderer.render(parent, buffer.get(), written)
                written = 0
            }
        }

        override fun writeQuad(data: ByteBuffer.() -> Unit) {
            val buffer = map()
            val position = buffer.data.position()
            data(buffer.data)
            val bytesWritten = buffer.data.position() - position

            if (bytesWritten != this.buffer.format.stride * 4) {
                throw IllegalStateException("One quad of format ${this.buffer.format} should be ${this.buffer.format.stride * 4} bytes, got $bytesWritten")
            }

            written++

            if (written == BATCH_SIZE) {
                flush()
            }
        }

        override fun close() {
            flush()
            mapped?.close()
            mapped = null
        }
    }

    override fun drawBatched(format: GpuVertexFormat, renderer: GuiContext.BatchedDrawRenderer) = BatchedDrawImpl(format, renderer)

    fun getFont() = fonts.get("assets/gui_util/fonts/JetBrainsMono", 22f)

    override fun drawText(text: StyledTextSupplier, position: ElementOffset) {
        val font = getFont()

        // TODO better way to set uniforms
        parent.createPass(textPipeline).use { pass ->
            pass.setUniform("u_ScreenSize", framebufferSize)
            pass.setUniform("u_Texture", font.texture)
        }

        font.renderText(text, this, textPipeline, position.getOffset(Anchor.TOP_LEFT, font.getTextBounds(text)))
    }

    override fun clear(color: Color) {
        parent.clearColor(color)
    }

    override fun close() {
        tempBuffers.values.forEach { it.close() }
        shaders.close()
        fonts.close()
    }

    open class ToWindow(
        @JvmField
        protected val window: GlfwWindow<out RenderContext>
    ) : GuiContextImpl(window.context) {
        override val scissor: ScissorStack
            get() = window.scissor!!
        override val framebufferSize: GuiSize
            get() = window.framebufferSize
    }
}