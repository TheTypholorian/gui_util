package net.typho.gui_util

import net.typho.gui_util.resources.FontLoader
import net.typho.gui_util.resources.ShaderLoader
import net.typho.gui_util.text.TextBuffer
import net.typho.rendering_util.api.*
import net.typho.rendering_util.glfw.GlfwWindow
import net.typho.rendering_util.opengl.GlBufferTarget
import net.typho.rendering_util.opengl.GlBufferUsage
import net.typho.rendering_util.util.*

abstract class GuiContextImpl(
    @JvmField
    val parent: RenderContext,
    @JvmField
    val shaders: ShaderLoader = ShaderLoader(parent),
    @JvmField
    val fonts: FontLoader = FontLoader(parent)
) : GuiContext, AutoCloseable {
    abstract val framebufferSize: GuiDimension

    @JvmField
    val quadPipeline = parent.createPipeline(RenderSetup(shaders.get(
        GuiVertexFormats.quad,
        listOf("f_Color"),
        vertex = "assets/gui_util/shaders/quad.vsh",
        fragment = "assets/gui_util/shaders/quad.fsh"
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
    val quadBuffer = QuadVertexArray(parent, GuiVertexFormats.quad, GlBufferUsage.STREAM_DRAW, 1)

    override fun drawQuadGradient(
        x0: Float, y0: Float, color0: Color,
        x1: Float, y1: Float, color1: Color,
        x2: Float, y2: Float, color2: Color,
        x3: Float, y3: Float, color3: Color
    ) {
        val scissor = scissor.current()
        parent.uploadToBuffer(GlBufferTarget.ARRAY_BUFFER, quadBuffer.vertexBuffer.slice()) {
            putFloat(x0 + scissor.minX).putFloat(y0 + scissor.minY).putColor(color0)
            putFloat(x1 + scissor.minX).putFloat(y1 + scissor.minY).putColor(color1)
            putFloat(x2 + scissor.minX).putFloat(y2 + scissor.minY).putColor(color2)
            putFloat(x3 + scissor.minX).putFloat(y3 + scissor.minY).putColor(color3)
        }
        parent.createPass(quadPipeline).use { pass ->
            pass.vertexArray = quadBuffer.get()
            pass.setUniform("u_ScreenSize", framebufferSize)
            pass.setUniform("u_Offset", GuiPoint.zero)
            pass.drawIndexed(GpuPrimitiveType.TRIANGLES, quadBuffer.indexCount, GpuDataType.UNSIGNED_INT)
        }
    }

    fun getFont() = fonts.get("assets/gui_util/fonts/JetBrainsMono-Regular.ttf", 22f)

    override fun compileText(text: String): GuiContext.CompiledText {
        return CompiledTextImpl(text, getFont().createTextBuffer(text, Color.white))
    }

    override fun drawText(
        text: GuiContext.CompiledText,
        position: ElementOffset,
        colorMultiplier: Color
    ) {
        text as CompiledTextImpl
        val scissor = scissor.current()
        parent.createPass(textPipeline).use { pass ->
            pass.setUniform("u_ScreenSize", framebufferSize)
            pass.setUniform("u_Offset", position.getOffset(Anchor.TOP_LEFT, GuiRect.Size(text.width.toInt(), text.height.toInt())) + scissor.pos)
            pass.setUniform("u_ColorMultiplier", colorMultiplier)
            text.buffer.draw(pass)
        }
    }

    override fun clear(color: Color) {
        parent.clearColor(color)
    }

    override fun close() {
        quadBuffer.close()
        shaders.close()
        fonts.close()
    }

    inner class CompiledTextImpl(
        override val text: String,
        @JvmField
        var buffer: TextBuffer
    ) : GuiContext.CompiledText {
        override val width: Float
            get() = buffer.width
        override val height: Float
            get() = buffer.height

        override fun close() {
            buffer.close()
        }

        override fun recompile(text: String) = CompiledTextImpl(text, getFont().createTextBuffer(text, Color.white, buffer))
    }

    open class ToWindow(
        @JvmField
        protected val window: GlfwWindow<out RenderContext>
    ) : GuiContextImpl(window.context) {
        override val scissor: ScissorStack
            get() = window.scissor!!
        override val framebufferSize: GuiDimension
            get() = window.framebufferSize
    }
}