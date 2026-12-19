import net.typho.gui_util.resources.ResourceLoader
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
    val window = GuiWindow(GuiSize.Impl(1280, 800), "Title bar test", ResourceLoader.FromClassLoader(Thread.currentThread().contextClassLoader))
    window.children.add(GuiButton(
        { visitor ->
            visitor.setColor(Color.black)
            visitor.visit("Hello World!\n")
            visitor.visit("Testing newlines...\n")
            visitor.visit("X\tTesting tabs...\n")

            visitor.setStyle(FontStyles.BOLD)
            visitor.visit("Testing bold...\n")

            visitor.setStyle(FontStyles.BOLD_ITALIC)
            visitor.visit("Testing bold and italic...\n")

            visitor.setStyle(FontStyles.ITALIC)
            visitor.visit("Testing just italic...\n")
            visitor.setStyle(FontStyles.REGULAR)

            visitor.setColor(Color.orange)
            visitor.visit("Testing foreground color...\n")
            visitor.setColor(Color.white)

            visitor.enableDecoration(HighlightTextDecoration, Color.blue)
            visitor.visit("Testing background color...\n")
            visitor.disableDecoration(HighlightTextDecoration)

            visitor.enableDecoration(UnderlineTextDecoration)
            visitor.visit("Testing underline...\n")
            visitor.disableDecoration(UnderlineTextDecoration)

            visitor.enableDecoration(UnderlineTextDecoration, Color.magenta)
            visitor.visit("Testing colored underline...\n")
            visitor.disableDecoration(UnderlineTextDecoration)

            visitor.visit("T")
            visitor.setStyle(FontStyles.BOLD)
            visitor.visit("e")
            visitor.setStyle(FontStyles.ITALIC)
            visitor.visit("s")
            visitor.setStyle(FontStyles.BOLD_ITALIC)
            visitor.visit("t")
            visitor.setColor(Color.orange)
            visitor.visit("i")
            visitor.enableDecoration(HighlightTextDecoration, Color.blue)
            visitor.visit("n")
            visitor.enableDecoration(UnderlineTextDecoration)
            visitor.visit("g")

            visitor.visit(" all at once")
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