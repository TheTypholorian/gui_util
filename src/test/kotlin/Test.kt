
import net.typho.gui_util.resources.ResourceLoader
import net.typho.gui_util.text.StyledTextStorage
import net.typho.gui_util.tree.GuiButton
import net.typho.gui_util.tree.GuiScrollBranch
import net.typho.gui_util.tree.GuiTextEditor
import net.typho.gui_util.tree.GuiWindow
import net.typho.rendering_util.glfw.GlfwInit
import net.typho.standard_util.gui.GuiPoint
import net.typho.standard_util.gui.GuiRect
import net.typho.standard_util.gui.GuiSize
import org.lwjgl.glfw.GLFW.glfwSwapInterval
import org.lwjgl.opengl.GL11.*

fun String.normalizeLineSeparators(): String {
    if (!contains('\r')) {
        return this
    }

    return lineSequence().joinToString(separator = "\n")
}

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
    window.children.add(
        GuiScrollBranch().also {
            it.bounds = GuiRect.PosSize(50, 200, 10000, 10000)

            it.children.add(GuiTextEditor(
                window.theme.getFont(window.guiContext), // TODO,
                "Testing tabs?\nX\ttest"
                //Path("src/main/kotlin/net/typho/gui_util/text/editor/StringTextEditorStorage.kt")
                //    .readText()
                //    .normalizeLineSeparators() // TODO
            ))
        }
    )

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