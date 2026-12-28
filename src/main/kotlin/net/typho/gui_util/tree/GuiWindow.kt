package net.typho.gui_util.tree

import net.typho.gui_util.context.GuiContextImpl
import net.typho.gui_util.resources.ResourceLoader
import net.typho.rendering_util.api.RenderContext
import net.typho.rendering_util.glfw.GlfwWindow
import net.typho.rendering_util.opengl.GlContextBuilder
import net.typho.standard_util.gui.GuiPoint
import net.typho.standard_util.gui.GuiRect
import net.typho.standard_util.gui.GuiSize
import org.lwjgl.opengl.GL11.glFinish
import org.lwjgl.opengl.GL11.glFlush

open class GuiWindow(
    @JvmField
    val window: GlfwWindow<out RenderContext>,
    resources: ResourceLoader
) : GuiRoot() {
    // TODO
    override var bounds: GuiRect
        get() = GuiRect.Size(window.framebufferSize)
        set(value) = throw UnsupportedOperationException()
    override val guiContext = GuiContextImpl.ToWindow(window, resources)
    override var theme: GuiTheme = DefaultGuiTheme
        set(value) {
            field = value
            markDirty()
        }
    override var cursorType by window::cursorType

    constructor(size: GuiSize, title: String, resources: ResourceLoader) : this(
        GlfwWindow.Builder(size, title)
            .depthBits(0) // TODO
            .buildOpenGL(GlContextBuilder().debug(true)),
        resources
    )

    init {
        window.setFramebufferSizeCallback { _, width, height ->
            window.context.viewport(0, 0, width, height)
            markDirty()
        }
        window.setKeyCallback { _, key, scancode, action, modifiers ->
            onKeyPressed(key, scancode, action, modifiers)
        }
        window.setCharCallback { _, char ->
            onCharTyped(char.toChar())
        }
        window.setMouseButtonCallback { _, button, action, modifiers ->
            onMouseButtonPressed(button, action, modifiers, GuiPoint.Impl(window.cursorPos))
        }
        window.setCursorPosCallback { _, x, y ->
            onCursorMoved(GuiPoint.Impl(x.toInt(), y.toInt()))
        }
    }

    override fun shouldClose() = window.shouldClose

    override fun update() {
        window.pollEvents()

        if (dirty) {
            dirty = false
            val start = System.currentTimeMillis()
            val scissorSize = guiContext.scissor.size

            guiContext.clear(theme.clearColor)
            draw(guiContext)
            guiContext.flush()

            val newScissorSize = guiContext.scissor.size

            if (scissorSize != newScissorSize) {
                throw IllegalStateException("Scissor not popped correctly, should be $scissorSize at end of frame but got $newScissorSize")
            }

            glFlush() // TODO
            glFinish()

            val time = System.currentTimeMillis() - start

            if (time >= 10) {
                println("$time ms frame")
            }

            window.swapBuffers()
            guiContext.fonts.tickCleanup()
        }
    }

    override fun close() {
        super.close()
        guiContext.close()
        window.close()
    }
}