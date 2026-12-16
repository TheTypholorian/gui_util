import net.typho.gui_util.text.FontStyles
import net.typho.gui_util.text.HighlightTextDecoration
import net.typho.gui_util.text.UnderlineTextDecoration
import net.typho.gui_util.tree.GuiButton
import net.typho.gui_util.tree.GuiWindow
import net.typho.rendering_util.util.Color
import net.typho.rendering_util.util.GuiRect
import net.typho.rendering_util.util.GuiSize
import org.lwjgl.glfw.GLFW.glfwTerminate
import org.lwjgl.opengl.GL11.*

fun main() {
    val window = GuiWindow(GuiSize.Impl(1280, 800), "Title bar test")
    window.children.add(GuiButton(
        { visitor ->
            visitor.setColor(Color.black)
            visitor.accept("Hello World!\n")
            visitor.accept("Testing newlines...\n")
            visitor.accept("X\tTesting tabs...\n")

            visitor.setStyle(FontStyles.BOLD)
            visitor.accept("Testing bold...\n")

            visitor.setStyle(FontStyles.BOLD_ITALIC)
            visitor.accept("Testing bold and italic...\n")

            visitor.setStyle(FontStyles.ITALIC)
            visitor.accept("Testing just italic...\n")
            visitor.setStyle(FontStyles.REGULAR)

            visitor.setColor(Color.yellow)
            visitor.accept("Testing foreground color...\n")
            visitor.setColor(Color.white)

            visitor.setDecoration(HighlightTextDecoration, Color.blue)
            visitor.accept("Testing background color...\n")
            visitor.disableDecoration(HighlightTextDecoration)

            visitor.enableDecoration(UnderlineTextDecoration)
            visitor.accept("Testing underline...\n")
            visitor.disableDecoration(UnderlineTextDecoration)

            visitor.accept("T")
            visitor.setStyle(FontStyles.BOLD)
            visitor.accept("e")
            visitor.setStyle(FontStyles.BOLD_ITALIC)
            visitor.accept("s")
            visitor.setStyle(FontStyles.ITALIC)
            visitor.accept("t")
            visitor.setColor(Color.yellow)
            visitor.accept("i")
            visitor.setDecoration(HighlightTextDecoration, Color.blue)
            visitor.accept("n")
            visitor.enableDecoration(UnderlineTextDecoration)
            visitor.accept("g")

            visitor.accept(" all at once\n")
        },
        Color.gray,
        Color.cyan
    ).also { it.bounds = GuiRect.PosSize(50, 50, 300, 500) })

    // TODO
    glEnable(GL_BLEND)
    glBlendFunc(GL_SRC_ALPHA, GL_ONE_MINUS_SRC_ALPHA)

    while (!window.shouldClose()) {
        window.update()
    }

    window.close()
    glfwTerminate()
}