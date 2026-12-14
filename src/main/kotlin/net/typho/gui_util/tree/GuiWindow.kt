package net.typho.gui_util.tree

import net.typho.gui_util.GuiContext
import net.typho.gui_util.GuiContextImpl
import net.typho.rendering_util.api.RenderContext
import net.typho.rendering_util.glfw.GlfwWindow
import net.typho.rendering_util.opengl.GlContextBuilder
import net.typho.rendering_util.util.Color
import java.awt.Dimension
import java.awt.Rectangle

open class GuiWindow(
    @JvmField
    val window: GlfwWindow<out RenderContext>
) : GuiRoot() {
    // TODO
    override var bounds: Rectangle
        get() = Rectangle(window.framebufferSize)
        set(value) = throw UnsupportedOperationException()
    override val guiContext = GuiContextImpl.ToWindow(window)

    constructor(size: Dimension, title: String) : this(
        GlfwWindow.Builder(size, title)
            .depthBits(0)
            .buildOpenGL(GlContextBuilder().debug(true))
    )

    init {
        window.setFramebufferSizeCallback { _, width, height ->
            window.context.viewport(0, 0, width, height)
            markDirty()
        }
        window.setKeyCallback { _, key, scancode, action, modifiers ->
            onKeyPressed(key, scancode, action, modifiers)
        }
        window.setCharCallback { _, character ->
            onCharTyped(character.toChar())
        }
        window.setMouseButtonCallback { _, button, action, modifiers ->
            onMouseButtonPressed(button, action, modifiers)
        }
        window.setCursorPosCallback { _, x, y ->
            onCursorMoved(x, window.framebufferSize.height - y)
        }
    }

    override fun shouldClose() = window.shouldClose

    override fun update() {
        window.pollEvents()

        if (dirty) {
            dirty = false
            draw(guiContext)
            window.swapBuffers()
        }
    }

    override fun draw(context: GuiContext) {
        context.clear(Color.black)
        super.draw(context)
    }

    override fun close() {
        super.close()
        guiContext.close()
        window.close()
    }
}