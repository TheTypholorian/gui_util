package net.typho.gui_util.tree

import net.typho.gui_util.GuiContext
import net.typho.gui_util.GuiContextImpl
import net.typho.rendering_util.api.RenderContext
import net.typho.rendering_util.glfw.GlfwWindow
import net.typho.rendering_util.opengl.GlContextBuilder
import net.typho.rendering_util.util.Color
import net.typho.rendering_util.util.GuiDimension
import net.typho.rendering_util.util.GuiRect

open class GuiWindow(
    @JvmField
    val window: GlfwWindow<out RenderContext>
) : GuiRoot() {
    // TODO
    override var bounds: GuiRect
        get() = GuiRect.Size(window.framebufferSize)
        set(value) = throw UnsupportedOperationException()
    override val guiContext = GuiContextImpl.ToWindow(window)

    constructor(size: GuiDimension, title: String) : this(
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
            onCursorMoved(x.toInt(), window.framebufferSize.height - y.toInt())
        }
    }

    override fun shouldClose() = window.shouldClose

    override fun update() {
        window.pollEvents()

        if (dirty) {
            dirty = false
            draw(guiContext)
            guiContext.fonts.tickCleanup()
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