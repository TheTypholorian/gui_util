import net.typho.gui_util.tree.GuiButton
import net.typho.gui_util.tree.GuiWindow
import net.typho.rendering_util.util.Color
import net.typho.rendering_util.util.GuiDimension
import net.typho.rendering_util.util.GuiRect
import org.lwjgl.glfw.GLFW.glfwTerminate
import org.lwjgl.opengl.GL11.*

fun main() {
    val window = GuiWindow(GuiDimension.Impl(1280, 800), "Title bar test")
    window.children.add(GuiButton("Hello World!\nNewlines?", Color.gray, Color.cyan, Color.white).also { it.bounds = GuiRect.PosSize(50, 50, 150, 50) })

    // TODO
    glEnable(GL_BLEND)
    glBlendFunc(GL_SRC_ALPHA, GL_ONE_MINUS_SRC_ALPHA)

    while (!window.shouldClose()) {
        window.update()
    }

    window.close()
    glfwTerminate()
}