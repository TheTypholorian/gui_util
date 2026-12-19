package net.typho.gui_util.tree

import net.typho.gui_util.context.GuiContext
import net.typho.gui_util.context.GuiContextImpl
import net.typho.gui_util.resources.ResourceLoader
import net.typho.rendering_util.api.RenderContext
import net.typho.rendering_util.glfw.GlfwWindow
import net.typho.rendering_util.opengl.GlContextBuilder
import net.typho.rendering_util.util.Color
import net.typho.rendering_util.util.GuiRect
import net.typho.rendering_util.util.GuiSize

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
            guiContext.flush()
            window.swapBuffers()
            guiContext.fonts.tickCleanup()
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