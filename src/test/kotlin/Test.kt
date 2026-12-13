import net.typho.gui_util.GuiContextImpl
import net.typho.rendering_util.glfw.GlfwWindow
import net.typho.rendering_util.opengl.GlContextBuilder
import net.typho.rendering_util.util.Color
import org.joml.Vector2i
import org.lwjgl.glfw.GLFW.glfwTerminate
import org.lwjgl.opengl.GL11.GL_BLEND
import org.lwjgl.opengl.GL11.GL_ONE_MINUS_SRC_ALPHA
import org.lwjgl.opengl.GL11.GL_SRC_ALPHA
import org.lwjgl.opengl.GL11.glBlendFunc
import org.lwjgl.opengl.GL11.glEnable
import java.awt.Dimension

fun main() {
    val window = GlfwWindow.Builder(Dimension(1280, 800), "Title bar test")
        .buildOpenGL(GlContextBuilder().debug(true))
    val guiContext = GuiContextImpl.ToWindow(window)

    window.setFramebufferSizeCallback { window1, width, height ->
        window.context.viewport(0, 0, width, height)
    }

    val textBuffer = guiContext.compileText("Hello World!\nNewlines yippee")

    glEnable(GL_BLEND)
    glBlendFunc(GL_SRC_ALPHA, GL_ONE_MINUS_SRC_ALPHA)

    while (!window.shouldClose) {
        window.context.clearColor(Color.darkGray)

        guiContext.drawText(textBuffer, Vector2i(10, 100), Color.red)
        guiContext.drawBoxGradient(
            30f, 200f,
            150f, 290f,
            Color.red,
            Color.yellow,
            Color.green,
            Color.blue
        )

        window.pollEvents()
        window.context.swapBuffers()
    }

    // TODO
    textBuffer.close()
    guiContext.close()
    window.close()
    glfwTerminate()
}