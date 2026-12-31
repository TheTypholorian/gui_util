package net.typho.gui_util.context

import net.typho.gui_util.GuiVertexFormats
import net.typho.gui_util.resources.FontLoader
import net.typho.gui_util.resources.ResourceLoader
import net.typho.gui_util.resources.ShaderLoader
import net.typho.gui_util.text.*
import net.typho.rendering_util.api.*
import net.typho.rendering_util.glfw.GlfwWindow
import net.typho.rendering_util.opengl.GlBufferTarget
import net.typho.rendering_util.opengl.GlBufferUsage
import net.typho.rendering_util.util.QuadVertexArray
import net.typho.rendering_util.util.ShaderDefines
import net.typho.standard_util.buffer.putColor
import net.typho.standard_util.gui.*
import java.nio.ByteBuffer

abstract class GuiContextImpl(
    @JvmField
    val parent: RenderContext,
    resources: ResourceLoader,
    @JvmField
    val shaders: ShaderLoader = ShaderLoader(parent, resources),
    @JvmField
    val fonts: FontLoader = FontLoader(parent, resources, 128, null)
) : GuiContext, AutoCloseable {
    companion object {
        const val BATCH_SIZE = 1024
    }

    abstract val framebufferSize: GuiSize
    override val transform = object : TransformStack() {
        override fun push(): TransformStack {
            currentDraw?.flush()
            return super.push()
        }

        override fun pop(): TransformStack {
            currentDraw?.flush()
            return super.pop()
        }
    }

    @JvmField
    val quadPipeline = parent.createPipeline(RenderSetup(shaders.get(
        GuiVertexFormats.quad,
        listOf("f_Color"),
        ::GuiQuadShaderInterface,
        vertex = "shaders/quad.vsh",
        fragment = "shaders/quad.fsh"
    )))
    @JvmField
    val texturedQuadPipeline = parent.createPipeline(RenderSetup(shaders.get(
        GuiVertexFormats.texturedQuad,
        listOf("f_Color"),
        ::GuiTexturedQuadShaderInterface,
        vertex = "shaders/textured_quad.vsh",
        fragment = "shaders/textured_quad.fsh"
    )))
    @JvmField
    val singleChannelTexturedQuadPipeline = parent.createPipeline(RenderSetup(shaders.get(
        GuiVertexFormats.texturedQuad,
        listOf("f_Color"),
        ::GuiTexturedQuadShaderInterface,
        vertex = "shaders/textured_quad.vsh",
        fragment = "shaders/textured_quad.fsh",
        defines = ShaderDefines().define("SINGLE_CHANNEL")
    )))
    @JvmField
    val roundedQuadPipeline = parent.createPipeline(RenderSetup(shaders.get(
        GuiVertexFormats.roundedQuad,
        listOf("f_Color"),
        ::GuiRoundedQuadShaderInterface,
        vertex = "shaders/rounded_quad.vsh",
        fragment = "shaders/rounded_quad.fsh"
    )))
    @JvmField
    val circlePipeline = parent.createPipeline(RenderSetup(shaders.get(
        GuiVertexFormats.roundedQuad,
        listOf("f_Color"),
        ::GuiQuadShaderInterface,
        vertex = "shaders/rounded_quad.vsh",
        fragment = "shaders/circle.fsh"
    )))

    // TODO persistent map
    @JvmField
    val tempBuffers = mutableMapOf<GpuVertexFormat, QuadVertexArray>()

    fun getTempBuffer(format: GpuVertexFormat) = tempBuffers.computeIfAbsent(format) {
        QuadVertexArray(parent, it, GlBufferUsage.STREAM_DRAW, BATCH_SIZE)
    }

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
            pass.`interface`.pixelInfo.set(framebufferSize, transform)
            pass.drawIndexed(GpuPrimitiveType.TRIANGLES, quads * 6, GpuDataType.UNSIGNED_INT)
        }
    }
    @JvmField
    val texturedQuadDrawType = TexturedBatchedDrawType(GuiVertexFormats.texturedQuad) { type, quads ->
        parent.createPass(texturedQuadPipeline).use { pass ->
            pass.vertexArray = type.buffer.get()
            pass.`interface`.pixelInfo.set(framebufferSize, transform)
            pass.`interface`.texture.set(type.texture!!)
            pass.drawIndexed(GpuPrimitiveType.TRIANGLES, quads * 6, GpuDataType.UNSIGNED_INT)
        }
    }
    @JvmField
    val singleChannelTexturedQuadDrawType = TexturedBatchedDrawType(GuiVertexFormats.texturedQuad) { type, quads ->
        parent.createPass(singleChannelTexturedQuadPipeline).use { pass ->
            pass.vertexArray = type.buffer.get()
            pass.`interface`.pixelInfo.set(framebufferSize, transform)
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
        val offset = scissor.last()?.pos ?: GuiPoint.zero
        currentDraw = quadBatchedDrawType
        quadBatchedDrawType.writeQuad {
            putFloat(x0 + offset.x).putFloat(y0 + offset.y).putFloat(0f).putColor(color0)
            putFloat(x1 + offset.x).putFloat(y1 + offset.y).putFloat(0f).putColor(color1)
            putFloat(x2 + offset.x).putFloat(y2 + offset.y).putFloat(0f).putColor(color2)
            putFloat(x3 + offset.x).putFloat(y3 + offset.y).putFloat(0f).putColor(color3)
        }
    }

    override fun drawTexturedQuadGradient(
        texture: GpuTexture2D,
        x0: Float, y0: Float, u0: Float, v0: Float, color0: Color,
        x1: Float, y1: Float, u1: Float, v1: Float, color1: Color,
        x2: Float, y2: Float, u2: Float, v2: Float, color2: Color,
        x3: Float, y3: Float, u3: Float, v3: Float, color3: Color
    ) {
        val offset = scissor.last()?.pos ?: GuiPoint.zero
        currentDraw = texturedQuadDrawType
        texturedQuadDrawType.writeQuad {
            putFloat(x0 + offset.x).putFloat(y0 + offset.y).putFloat(0f).putColor(color0).putFloat(u0).putFloat(v0)
            putFloat(x1 + offset.x).putFloat(y1 + offset.y).putFloat(0f).putColor(color1).putFloat(u1).putFloat(v1)
            putFloat(x2 + offset.x).putFloat(y2 + offset.y).putFloat(0f).putColor(color2).putFloat(u2).putFloat(v2)
            putFloat(x3 + offset.x).putFloat(y3 + offset.y).putFloat(0f).putColor(color3).putFloat(u3).putFloat(v3)
        }
    }

    override fun drawSingleChannelTexturedQuadGradient(
        texture: GpuTexture2D,
        x0: Float, y0: Float, u0: Float, v0: Float, color0: Color,
        x1: Float, y1: Float, u1: Float, v1: Float, color1: Color,
        x2: Float, y2: Float, u2: Float, v2: Float, color2: Color,
        x3: Float, y3: Float, u3: Float, v3: Float, color3: Color
    ) {
        val offset = scissor.last()?.pos ?: GuiPoint.zero
        currentDraw = singleChannelTexturedQuadDrawType
        singleChannelTexturedQuadDrawType.texture = texture
        singleChannelTexturedQuadDrawType.writeQuad {
            putFloat(x0 + offset.x).putFloat(y0 + offset.y).putFloat(0f).putColor(color0).putFloat(u0).putFloat(v0)
            putFloat(x1 + offset.x).putFloat(y1 + offset.y).putFloat(0f).putColor(color1).putFloat(u1).putFloat(v1)
            putFloat(x2 + offset.x).putFloat(y2 + offset.y).putFloat(0f).putColor(color2).putFloat(u2).putFloat(v2)
            putFloat(x3 + offset.x).putFloat(y3 + offset.y).putFloat(0f).putColor(color3).putFloat(u3).putFloat(v3)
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
        val offset = scissor.last()?.pos ?: GuiPoint.zero
        parent.uploadToBuffer(GlBufferTarget.ARRAY_BUFFER, tempRoundedQuadBuffer.vertexBuffer.slice()) {
            putFloat(minX + offset.x).putFloat(minY + offset.y).putFloat(0f).putColor(color).putFloat(0f).putFloat(0f)
            putFloat(minX + offset.x).putFloat(maxY + offset.y).putFloat(0f).putColor(color).putFloat(0f).putFloat(maxY - minY)
            putFloat(maxX + offset.x).putFloat(maxY + offset.y).putFloat(0f).putColor(color).putFloat(maxX - minX).putFloat(maxY - minY)
            putFloat(maxX + offset.x).putFloat(minY + offset.y).putFloat(0f).putColor(color).putFloat(maxX - minX).putFloat(0f)
        }
        parent.createPass(roundedQuadPipeline).use { pass ->
            pass.vertexArray = tempRoundedQuadBuffer.get()
            pass.`interface`.pixelInfo.set(framebufferSize, transform)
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
        val offset = scissor.last()?.pos ?: GuiPoint.zero
        parent.uploadToBuffer(GlBufferTarget.ARRAY_BUFFER, tempRoundedQuadBuffer.vertexBuffer.slice()) {
            putFloat(x - radiusX + offset.x).putFloat(y - radiusY + offset.y).putFloat(0f).putColor(color).putFloat(-1f).putFloat(-1f)
            putFloat(x - radiusX + offset.x).putFloat(y + radiusY + offset.y).putFloat(0f).putColor(color).putFloat(-1f).putFloat(1f)
            putFloat(x + radiusX + offset.x).putFloat(y + radiusY + offset.y).putFloat(0f).putColor(color).putFloat(1f).putFloat(1f)
            putFloat(x + radiusX + offset.x).putFloat(y - radiusY + offset.y).putFloat(0f).putColor(color).putFloat(1f).putFloat(-1f)
        }
        parent.createPass(circlePipeline).use { pass ->
            pass.vertexArray = tempRoundedQuadBuffer.get()
            pass.`interface`.pixelInfo.set(framebufferSize, transform)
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

            //if (written == BATCH_SIZE) {
                flush()
            //}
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

    override fun getFont(family: String, fontSize: Float): FontFamily = fonts.get(family, fontSize)

    override fun drawText(text: StyledTextSupplier, color: Color, family: FontFamily, position: GuiPoint) {
        var font = family.getFont(FontStyles.REGULAR)
        var foreground = color
        val scissor = scissor.current()

        val decorations = mutableMapOf<TextDecoration<*>, StyledTextVisitor.DecorationAndValue<*>>()
        var x = position.x.toFloat()
        var y = position.y.toFloat()

        text.render(object : StyledTextVisitor {
            override fun accept(text: CharSequence) {
                val x0 = x
                val y0 = y

                val visible = y0 + font.lineHeight > 0 && y0 < scissor.height

                if (visible) {
                    decorations.values.forEach {
                        it.renderBeforeText(this@GuiContextImpl, font, foreground, x0, y0)?.let { visitor ->
                            var x = x0
                            var y = y0

                            text.forEach { char ->
                                when (char) {
                                    '\n' -> {
                                        x = position.x.toFloat()
                                        y += font.lineHeight
                                        visitor.newLine(x, y)
                                    }
                                    '\t' -> {
                                        val x1 = font.alignTab(x)
                                        visitor.render(char, x, x1)
                                        x = x1
                                    }
                                    else -> {
                                        val glyph = font[char] ?: throw IllegalArgumentException("Unsupported char '$char'")
                                        val x1 = x + glyph.xAdvance
                                        visitor.render(char, x, x1)
                                        x = x1
                                    }
                                }
                            }

                            visitor.finish()
                        }
                    }
                }

                text.forEach { char ->
                    when (char) {
                        '\n' -> {
                            x = position.x.toFloat()
                            y += font.lineHeight
                        }
                        '\t' -> {
                            x = font.alignTab(x)
                        }
                        else -> {
                            val glyph = font[char] ?: throw IllegalArgumentException("Unsupported char '$char'")

                            if (visible) {
                                val minX = x + glyph.minX
                                val minY = y + glyph.minY + font.ascent
                                val maxX = x + glyph.maxX
                                val maxY = y + glyph.maxY + font.ascent

                                drawSingleChannelTexturedBox(
                                    font.texture,
                                    minX, minY,
                                    maxX, maxY,
                                    glyph.minU, glyph.minV,
                                    glyph.maxU, glyph.maxV,
                                    foreground
                                )
                            }

                            x += glyph.xAdvance
                        }
                    }
                }

                if (visible) {
                    decorations.values.forEach {
                        it.renderAfterText(this@GuiContextImpl, font, foreground, x0, y0)?.let { visitor ->
                            var x = x0
                            var y = y0

                            text.forEach { char ->
                                when (char) {
                                    '\n' -> {
                                        x = position.x.toFloat()
                                        y += font.lineHeight
                                        visitor.newLine(x, y)
                                    }
                                    '\t' -> {
                                        val x1 = font.alignTab(x)
                                        visitor.render(char, x, x1)
                                        x = x1
                                    }
                                    else -> {
                                        val glyph = font[char] ?: throw IllegalArgumentException("Unsupported char '$char'")
                                        val x1 = x + glyph.xAdvance
                                        visitor.render(char, x, x1)
                                        x = x1
                                    }
                                }
                            }

                            visitor.finish()
                        }
                    }
                }
            }

            override fun setStyle(value: String) {
                font = family.getFont(value)
            }

            override fun setColor(value: Color?) {
                foreground = value ?: color
            }

            override fun <V> enableDecoration(type: TextDecoration<V>, value: V) {
                decorations[type] = StyledTextVisitor.DecorationAndValue(type, value)
            }

            override fun disableDecoration(type: TextDecoration<*>) {
                decorations.remove(type)
            }
        })
    }

    override fun clear(color: Color) {
        parent.clear(color)
    }

    override fun flush() {
        currentDraw?.flush()
    }

    override fun close() {
        tempBuffers.values.forEach { it.close() }
        shaders.close()
        fonts.close()
    }

    open class ToWindow(
        @JvmField
        protected val window: GlfwWindow<out RenderContext>,
        resources: ResourceLoader
    ) : GuiContextImpl(window.context, resources) {
        override val scissor: ScissorStack = object : ScissorStack {
            val parent = window.scissor!!
            override val size: Int
                get() = parent.size

            override fun push(rect: GuiRect) {
                flush()
                parent.push(rect)
            }

            override fun pop() {
                flush()
                parent.pop()
            }

            override fun last() = parent.last()

            override fun current() = parent.current()
        }
        override val framebufferSize: GuiSize
            get() = window.framebufferSize
    }
}