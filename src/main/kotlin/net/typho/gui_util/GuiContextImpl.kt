package net.typho.gui_util

import net.typho.gui_util.resources.FontLoader
import net.typho.gui_util.resources.ShaderLoader
import net.typho.gui_util.text.TextBuffer
import net.typho.rendering_util.api.GpuDataType
import net.typho.rendering_util.api.GpuPrimitiveType
import net.typho.rendering_util.api.RenderContext
import net.typho.rendering_util.api.RenderSetup
import net.typho.rendering_util.glfw.GlfwWindow
import net.typho.rendering_util.opengl.GlBufferTarget
import net.typho.rendering_util.opengl.GlBufferUsage
import net.typho.rendering_util.util.Color
import net.typho.rendering_util.util.QuadVertexArray
import net.typho.rendering_util.util.putPackedInt
import org.joml.Vector2ic
import java.awt.Dimension

abstract class GuiContextImpl(
    @JvmField
    val parent: RenderContext,
    @JvmField
    val shaders: ShaderLoader = ShaderLoader(parent),
    @JvmField
    val fonts: FontLoader = FontLoader(parent)
) : GuiContext, AutoCloseable {
    abstract val framebufferSize: Dimension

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
        parent.uploadToBuffer(GlBufferTarget.ARRAY_BUFFER, quadBuffer.vertexBuffer.slice()) {
            putFloat(x0).putFloat(y0).putPackedInt(color0.packedRGBA)
            putFloat(x1).putFloat(y1).putPackedInt(color1.packedRGBA)
            putFloat(x2).putFloat(y2).putPackedInt(color2.packedRGBA)
            putFloat(x3).putFloat(y3).putPackedInt(color3.packedRGBA)
        }
        parent.createPass(quadPipeline).use { pass ->
            pass.vertexArray = quadBuffer.get()
            pass.setUniform("u_ScreenSize", framebufferSize)
            pass.drawIndexed(GpuPrimitiveType.TRIANGLES, quadBuffer.indexCount, GpuDataType.UNSIGNED_INT)
        }
    }

    override fun compileText(text: String): GuiContext.CompiledText {
        // TODO specify font
        val defaultFont = fonts.get("assets/gui_util/fonts/JetBrainsMono-Regular.ttf", 22f)
        return CompiledTextImpl(text, defaultFont.createTextBuffer(text, Color.white))
    }

    override fun drawText(
        text: GuiContext.CompiledText,
        topLeft: Vector2ic,
        colorMultiplier: Color
    ) {
        text as CompiledTextImpl
        parent.createPass(textPipeline).use { pass ->
            pass.setUniform("u_ScreenSize", framebufferSize)
            pass.setUniform("u_Offset", topLeft)
            pass.setUniform("u_ColorMultiplier", colorMultiplier)
            text.buffer.draw(pass)
        }
    }

    override fun close() {
        quadBuffer.close()
        shaders.close()
        fonts.close()
    }

    data class CompiledTextImpl(
        override val text: String,
        @JvmField
        val buffer: TextBuffer
    ) : GuiContext.CompiledText {
        override fun close() {
            buffer.close()
        }
    }

    open class ToWindow(
        @JvmField
        protected val window: GlfwWindow<out RenderContext>
    ) : GuiContextImpl(window.context) {
        override val framebufferSize: Dimension
            get() = window.framebufferSize
    }
}