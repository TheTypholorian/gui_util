import net.typho.gui_util.tree.GuiButton
import net.typho.gui_util.tree.GuiWindow
import net.typho.rendering_util.util.Color
import org.lwjgl.glfw.GLFW.glfwTerminate
import org.lwjgl.opengl.GL11.*
import java.awt.Dimension
import java.awt.Rectangle

fun main() {
    val window = GuiWindow(Dimension(1280, 800), "Title bar test")
    window.children.add(GuiButton("Hello World!\nNewlines?", Color.gray, Color.cyan, Color.red).also { it.bounds = Rectangle(50, 50, 150, 20) })

    // TODO
    glEnable(GL_BLEND)
    glBlendFunc(GL_SRC_ALPHA, GL_ONE_MINUS_SRC_ALPHA)

    while (!window.shouldClose()) {
        window.update()
    }

    window.close()
    glfwTerminate()
}