package net.typho.gui_util.context

import net.typho.gui_util.GuiVertexFormats
import net.typho.gui_util.resources.FontLoader
import net.typho.gui_util.resources.ShaderLoader
import net.typho.gui_util.text.StyledTextSupplier
import net.typho.rendering_util.api.*
import net.typho.rendering_util.glfw.GlfwWindow
import net.typho.rendering_util.opengl.GlBufferTarget
import net.typho.rendering_util.opengl.GlBufferUsage
import net.typho.rendering_util.util.*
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
        ::GuiQuadShaderInterface,
        vertex = "assets/gui_util/shaders/quad.vsh",
        fragment = "assets/gui_util/shaders/quad.fsh"
    )))
    @JvmField
    val texturedQuadPipeline = parent.createPipeline(RenderSetup(shaders.get(
        GuiVertexFormats.texturedQuad,
        listOf("f_Color"),
        ::GuiTexturedQuadShaderInterface,
        vertex = "assets/gui_util/shaders/textured_quad.vsh",
        fragment = "assets/gui_util/shaders/textured_quad.fsh"
    )))
    @JvmField
    val singleChannelTexturedQuadPipeline = parent.createPipeline(RenderSetup(shaders.get(
        GuiVertexFormats.texturedQuad,
        listOf("f_Color"),
        ::GuiTexturedQuadShaderInterface,
        vertex = "assets/gui_util/shaders/textured_quad.vsh",
        fragment = "assets/gui_util/shaders/textured_quad.fsh",
        defines = ShaderDefines().define("SINGLE_CHANNEL")
    )))
    @JvmField
    val roundedQuadPipeline = parent.createPipeline(RenderSetup(shaders.get(
        GuiVertexFormats.roundedQuad,
        listOf("f_Color"),
        ::GuiRoundedQuadShaderInterface,
        vertex = "assets/gui_util/shaders/rounded_quad.vsh",
        fragment = "assets/gui_util/shaders/rounded_quad.fsh"
    )))
    @JvmField
    val circlePipeline = parent.createPipeline(RenderSetup(shaders.get(
        GuiVertexFormats.roundedQuad,
        listOf("f_Color"),
        ::GuiQuadShaderInterface,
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

    var currentDraw: BatchedDrawType? = null
        set(value) {
            if (field != value) {
                field?.flush()
                field = value
            }
        }
    @JvmField
    val quadBatchedDrawType = BatchedDrawType(GuiVertexFormats.quad) { type, quads ->
        parent.createPass(quadPipeline).use { pass ->
            pass.vertexArray = type.buffer.get()
            pass.`interface`.pixelInfo.set(framebufferSize, GuiPoint.zero)
            pass.drawIndexed(GpuPrimitiveType.TRIANGLES, quads * 6, GpuDataType.UNSIGNED_INT)
        }
    }
    @JvmField
    val texturedQuadDrawType = TexturedBatchedDrawType(GuiVertexFormats.texturedQuad) { type, quads ->
        parent.createPass(texturedQuadPipeline).use { pass ->
            pass.vertexArray = type.buffer.get()
            pass.`interface`.pixelInfo.set(framebufferSize, GuiPoint.zero)
            pass.`interface`.texture.set(type.texture!!)
            pass.drawIndexed(GpuPrimitiveType.TRIANGLES, quads * 6, GpuDataType.UNSIGNED_INT)
        }
    }
    @JvmField
    val singleChannelTexturedQuadDrawType = TexturedBatchedDrawType(GuiVertexFormats.texturedQuad) { type, quads ->
        parent.createPass(singleChannelTexturedQuadPipeline).use { pass ->
            pass.vertexArray = type.buffer.get()
            pass.`interface`.pixelInfo.set(framebufferSize, GuiPoint.zero)
            pass.`interface`.texture.set(type.texture!!)
            pass.drawIndexed(GpuPrimitiveType.TRIANGLES, quads * 6, GpuDataType.UNSIGNED_INT)
        }
    }

    override fun drawQuadGradient(
        x0: Float, y0: Float, color0: Color,
        x1: Float, y1: Float, color1: Color,
        x2: Float, y2: Float, color2: Color,
        x3: Float, y3: Float, color3: Color
    ) {
        val scissor = scissor.current()
        currentDraw = quadBatchedDrawType
        quadBatchedDrawType.writeQuad {
            putFloat(x0 + scissor.minX).putFloat(y0 + scissor.minY).putFloat(0f).putColor(color0)
            putFloat(x1 + scissor.minX).putFloat(y1 + scissor.minY).putFloat(0f).putColor(color1)
            putFloat(x2 + scissor.minX).putFloat(y2 + scissor.minY).putFloat(0f).putColor(color2)
            putFloat(x3 + scissor.minX).putFloat(y3 + scissor.minY).putFloat(0f).putColor(color3)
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
        currentDraw = texturedQuadDrawType
        texturedQuadDrawType.writeQuad {
            putFloat(x0 + scissor.minX).putFloat(y0 + scissor.minY).putFloat(0f).putColor(color0).putFloat(u0).putFloat(v0)
            putFloat(x1 + scissor.minX).putFloat(y1 + scissor.minY).putFloat(0f).putColor(color1).putFloat(u1).putFloat(v1)
            putFloat(x2 + scissor.minX).putFloat(y2 + scissor.minY).putFloat(0f).putColor(color2).putFloat(u2).putFloat(v2)
            putFloat(x3 + scissor.minX).putFloat(y3 + scissor.minY).putFloat(0f).putColor(color3).putFloat(u3).putFloat(v3)
        }
    }

    override fun drawSingleChannelTexturedQuadGradient(
        texture: GpuTexture2D,
        x0: Float, y0: Float, u0: Float, v0: Float, color0: Color,
        x1: Float, y1: Float, u1: Float, v1: Float, color1: Color,
        x2: Float, y2: Float, u2: Float, v2: Float, color2: Color,
        x3: Float, y3: Float, u3: Float, v3: Float, color3: Color
    ) {
        val scissor = scissor.current()
        currentDraw = singleChannelTexturedQuadDrawType
        singleChannelTexturedQuadDrawType.texture = texture
        singleChannelTexturedQuadDrawType.writeQuad {
            putFloat(x0 + scissor.minX).putFloat(y0 + scissor.minY).putFloat(0f).putColor(color0).putFloat(u0).putFloat(v0)
            putFloat(x1 + scissor.minX).putFloat(y1 + scissor.minY).putFloat(0f).putColor(color1).putFloat(u1).putFloat(v1)
            putFloat(x2 + scissor.minX).putFloat(y2 + scissor.minY).putFloat(0f).putColor(color2).putFloat(u2).putFloat(v2)
            putFloat(x3 + scissor.minX).putFloat(y3 + scissor.minY).putFloat(0f).putColor(color3).putFloat(u3).putFloat(v3)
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
            pass.`interface`.pixelInfo.set(framebufferSize, GuiPoint.zero)
            pass.`interface`.rectangleInfo.set(maxX - minX, maxY - minY, radiusX, radiusY)
            pass.drawIndexed(GpuPrimitiveType.TRIANGLES, 6, GpuDataType.UNSIGNED_INT)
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
            putFloat(x - radiusX + scissor.minX).putFloat(y - radiusY + scissor.minY).putFloat(0f).putColor(color).putFloat(-1f).putFloat(-1f)
            putFloat(x - radiusX + scissor.minX).putFloat(y + radiusY + scissor.minY).putFloat(0f).putColor(color).putFloat(-1f).putFloat(1f)
            putFloat(x + radiusX + scissor.minX).putFloat(y + radiusY + scissor.minY).putFloat(0f).putColor(color).putFloat(1f).putFloat(1f)
            putFloat(x + radiusX + scissor.minX).putFloat(y - radiusY + scissor.minY).putFloat(0f).putColor(color).putFloat(1f).putFloat(-1f)
        }
        parent.createPass(circlePipeline).use { pass ->
            pass.vertexArray = tempRoundedQuadBuffer.get()
            pass.`interface`.pixelInfo.set(framebufferSize, GuiPoint.zero)
            pass.drawIndexed(GpuPrimitiveType.TRIANGLES, 6, GpuDataType.UNSIGNED_INT)
        }
    }

    open inner class BatchedDrawType(
        @JvmField
        val format: GpuVertexFormat,
        @JvmField
        val draw: (type: BatchedDrawType, quads: Int) -> Unit
    ) : AutoCloseable {
        @JvmField
        val buffer = getTempBuffer(format)
        @JvmField
        val quadSize = format * 4
        var mapped: GpuBuffer.Mapped? = null
            protected set
        var written = 0
            protected set

        fun flush() {
            if (written > 0) {
                mapped?.close()
                mapped = null
                draw(this, written)
                written = 0
            }
        }

        fun writeQuad(data: ByteBuffer.() -> Unit) {
            // TODO persistent mapping
            val mapped = mapped ?: parent.mapBuffer(GlBufferTarget.ARRAY_BUFFER, buffer.vertexBuffer.slice()).also { mapped = it }
            mapped.data.position(written * quadSize)
            data(mapped.data)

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

    open inner class TexturedBatchedDrawType(
        format: GpuVertexFormat,
        draw: (type: TexturedBatchedDrawType, quads: Int) -> Unit
    ) : BatchedDrawType(format, { type, quads -> draw(type as TexturedBatchedDrawType, quads) }) {
        var texture: GpuTexture2D? = null
            set(value) {
                if (field != value) {
                    flush()
                    field = value
                }
            }
    }

    fun getFont() = fonts.get("assets/gui_util/fonts/JetBrainsMono", 22f)

    override fun drawText(text: StyledTextSupplier, position: ElementOffset) {
        val font = getFont()
        font.renderText(text, this, position.getOffset(Anchor.TOP_LEFT, font.getTextBounds(text)))
    }

    override fun clear(color: Color) {
        parent.clearColor(color)
    }

    override fun flush() {
        currentDraw = null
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