import net.typho.gui_util.resources.ResourceLoader
import net.typho.gui_util.text.StyledTextStorage
import net.typho.gui_util.tree.GuiButton
import net.typho.gui_util.tree.GuiTextEditor
import net.typho.gui_util.tree.GuiWindow
import net.typho.rendering_util.glfw.GlfwInit
import net.typho.rendering_util.util.GuiPoint
import net.typho.rendering_util.util.GuiRect
import net.typho.rendering_util.util.GuiSize
import org.lwjgl.glfw.GLFW.glfwSwapInterval
import org.lwjgl.opengl.GL11.*

fun main() {
    val window = GuiWindow(GuiSize.Impl(1280, 800), "gui_util testing", ResourceLoader.FromClassLoader(Thread.currentThread().contextClassLoader))
    window.children.add(object : GuiButton(
        StyledTextStorage().accept("Button")
    ) {
        init {
            bounds = GuiRect.PosSize(50, 50, 80, 40)
        }

        override fun onClick(button: Int, pos: GuiPoint) {
            println("Clicked $button")
        }
    })
    window.children.add(object : GuiTextEditor(
        window.theme.getFont(window.guiContext), // TODO,
        "Hello World!\na aa aaa aaaa aaaaa aaaaaa"
    ) {
        init {
            bounds = GuiRect.PosSize(50, 200, 500, 300)
            //controller.lineWrapping = true
        }
    })

    // TODO
    glEnable(GL_BLEND)
    glBlendFunc(GL_SRC_ALPHA, GL_ONE_MINUS_SRC_ALPHA)
    glfwSwapInterval(1)

    while (!window.shouldClose()) {
        window.update()
    }

    window.close()
    GlfwInit.close()
}