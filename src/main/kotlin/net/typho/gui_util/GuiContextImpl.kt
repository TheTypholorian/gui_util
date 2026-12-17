package net.typho.gui_util

import net.typho.gui_util.resources.FontLoader
import net.typho.gui_util.resources.ShaderLoader
import net.typho.gui_util.text.StyledTextSupplier
import net.typho.rendering_util.api.*
import net.typho.rendering_util.glfw.GlfwWindow
import net.typho.rendering_util.opengl.GlBufferTarget
import net.typho.rendering_util.opengl.GlBufferUsage
import net.typho.rendering_util.util.*
import org.joml.Matrix4f
import org.joml.Matrix4fc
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
    protected abstract val transform: Matrix4fc

    class PixelInfoBuffer(
        context: RenderContext
    ) : GpuUniformBuffer(
        context,
        GlBufferUsage.DYNAMIC_DRAW,
        UniformType.Matrix4,
        UniformType.Int2,
        UniformType.Int2
    ) {
        fun set(
            transform: Matrix4fc,
            size: GuiSize,
            offset: GuiPoint
        ) {
            set(0, transform)
            set(1, size.toVector2i())
            set(2, offset.toVector2i())
        }
    }

    class RoundedRectangleInfoBuffer(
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
            set(0, Vector2f(width, height))
            set(1, Vector2f(radiusX, radiusY))
        }
    }

    class CircleInfoBuffer(
        context: RenderContext
    ) : GpuUniformBuffer(
        context,
        GlBufferUsage.DYNAMIC_DRAW,
        UniformType.Float2
    ) {
        fun set(
            radiusX: Float,
            radiusY: Float
        ) {
            set(0, Vector2f(radiusX, radiusY))
        }
    }

    open class QuadShaderInterface(
        context: RenderContext,
        shader: GpuShader<*>
    ) : ShaderInterface {
        @JvmField
        val pixelInfo = shader.attachUniform("u_PixelInfo", PixelInfoBuffer(context))
    }

    open class RoundedQuadShaderInterface(
        context: RenderContext,
        shader: GpuShader<*>
    ) : QuadShaderInterface(context, shader) {
        @JvmField
        val rectangleInfo = shader.attachUniform("u_RectangleInfo", RoundedRectangleInfoBuffer(context))
    }

    open class CircleShaderInterface(
        context: RenderContext,
        shader: GpuShader<*>
    ) : QuadShaderInterface(context, shader) {
        @JvmField
        val circleInfo = shader.attachUniform("u_CircleInfo", CircleInfoBuffer(context))
    }

    @JvmField
    val quadPipeline = parent.createPipeline(RenderSetup(shaders.get(
        GuiVertexFormats.quad,
        listOf("f_Color"),
        ::QuadShaderInterface,
        vertex = "assets/gui_util/shaders/quad.vsh",
        fragment = "assets/gui_util/shaders/quad.fsh"
    )))
    @JvmField
    val texturedQuadPipeline = parent.createPipeline(RenderSetup(shaders.get(
        GuiVertexFormats.texturedQuad,
        listOf("f_Color"),
        ::QuadShaderInterface,
        vertex = "assets/gui_util/shaders/textured_quad.vsh",
        fragment = "assets/gui_util/shaders/textured_quad.fsh"
    )))
    @JvmField
    val roundedQuadPipeline = parent.createPipeline(RenderSetup(shaders.get(
        GuiVertexFormats.roundedQuad,
        listOf("f_Color"),
        ::RoundedQuadShaderInterface,
        vertex = "assets/gui_util/shaders/rounded_quad.vsh",
        fragment = "assets/gui_util/shaders/rounded_quad.fsh"
    )))
    @JvmField
    val circlePipeline = parent.createPipeline(RenderSetup(shaders.get(
        GuiVertexFormats.roundedQuad,
        listOf("f_Color"),
        ::CircleShaderInterface,
        vertex = "assets/gui_util/shaders/rounded_quad.vsh",
        fragment = "assets/gui_util/shaders/circle.fsh"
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
    val tempTexturedQuadBuffer = getTempBuffer(GuiVertexFormats.texturedQuad)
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
            pass.`interface`.pixelInfo.set(transform, framebufferSize, GuiPoint.zero)
            pass.drawIndexed(GpuPrimitiveType.TRIANGLES, tempQuadBuffer.indexCount, GpuDataType.UNSIGNED_INT)
        }
    }

    override fun drawTexturedQuadGradient(
        texture: GpuTexture2D,
        x0: Float, y0: Float, u0: Float, v0: Float, color0: Color,
        x1: Float, y1: Float, u1: Float, v1: Float, color1: Color,
        x2: Float, y2: Float, u2: Float, v2: Float, color2: Color,
        x3: Float, y3: Float, u3: Float, v3: Float, color3: Color
    ) {
        val scissor = scissor.current()
        parent.uploadToBuffer(GlBufferTarget.ARRAY_BUFFER, tempTexturedQuadBuffer.vertexBuffer.slice()) {
            putFloat(x0 + scissor.minX).putFloat(y0 + scissor.minY).putFloat(0f).putFloat(u0).putFloat(v0).putColor(color0)
            putFloat(x1 + scissor.minX).putFloat(y1 + scissor.minY).putFloat(0f).putFloat(u1).putFloat(v1).putColor(color1)
            putFloat(x2 + scissor.minX).putFloat(y2 + scissor.minY).putFloat(0f).putFloat(u2).putFloat(v2).putColor(color2)
            putFloat(x3 + scissor.minX).putFloat(y3 + scissor.minY).putFloat(0f).putFloat(u3).putFloat(v3).putColor(color3)
        }
        parent.createPass(texturedQuadPipeline).use { pass ->
            pass.vertexArray = tempTexturedQuadBuffer.get()
            pass.`interface`.pixelInfo.set(transform, framebufferSize, GuiPoint.zero)
            pass.drawIndexed(GpuPrimitiveType.TRIANGLES, tempTexturedQuadBuffer.indexCount, GpuDataType.UNSIGNED_INT)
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
            pass.`interface`.pixelInfo.set(transform, framebufferSize, GuiPoint.zero)
            pass.`interface`.rectangleInfo.set(maxX - minX, maxY - minY, radiusX, radiusY)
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
            pass.`interface`.pixelInfo.set(transform, framebufferSize, GuiPoint.zero)
            pass.`interface`.circleInfo.set(radiusX, radiusY)
            pass.drawIndexed(GpuPrimitiveType.TRIANGLES, tempRoundedQuadBuffer.indexCount, GpuDataType.UNSIGNED_INT)
        }
    }

    abstract inner class BatchedDraw(
        @JvmField
        val format: GpuVertexFormat
    ) : AutoCloseable {
        @JvmField
        val buffer = getTempBuffer(format)
        var mapped: GpuBuffer.Mapped? = null
            protected set
        var written = 0
            protected set

        protected abstract fun draw(context: RenderContext, vertexArray: GpuVertexArray, quads: Int)

        // TODO persistent mapping
        fun map() = mapped ?: parent.mapBuffer(GlBufferTarget.ARRAY_BUFFER, buffer.vertexBuffer.slice()).also { mapped = it }

        fun flush() {
            if (written > 0) {
                mapped?.close()
                mapped = null
                draw(parent, buffer.get(), written)
                written = 0
            }
        }

        fun writeQuad(data: ByteBuffer.() -> Unit) {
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

    fun getFont() = fonts.get("assets/gui_util/fonts/JetBrainsMono", 22f)

    override fun drawText(text: StyledTextSupplier, position: ElementOffset) {
        val font = getFont()
        val offset = position.getOffset(Anchor.TOP_LEFT, font.getTextBounds(text))
        font.renderText(text, this, offset)
    }

    override fun clear(color: Color) {
        parent.clearColor(color)
    }

    override fun flush() {
        TODO("Not yet implemented")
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
        override val transform = Matrix4f()
    }
}