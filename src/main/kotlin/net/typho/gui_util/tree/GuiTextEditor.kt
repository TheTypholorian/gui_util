package net.typho.gui_util.tree

import net.typho.gui_util.context.GuiContext
import net.typho.gui_util.text.FontFamily
import net.typho.gui_util.text.FontStyles
import net.typho.gui_util.text.editor.StringTextEditorStorage
import net.typho.gui_util.text.editor.TextEditorController
import net.typho.rendering_util.glfw.GlfwCursors
import net.typho.rendering_util.util.Anchor
import net.typho.rendering_util.util.GuiPoint

open class GuiTextEditor(
    @JvmField
    val fontFamily: FontFamily,
    text: String
) : GuiLeaf() {
    var hovered = false
        protected set(value) {
            if (field != value) {
                field = value
                root!!.cursorType = if (value) GlfwCursors.textCaret else GlfwCursors.default
            }
        }
    @JvmField
    val controller = TextEditorController(
        StringTextEditorStorage(fontFamily.getFont(FontStyles.REGULAR), text),
        bounds.size,
        ::markDirty
    )

    override fun onCharTyped(char: Char) {
        controller.onCharTyped(char)
    }

    override fun onCursorMoved(pos: GuiPoint) {
        hovered = pos in bounds.size
    }

    override fun onKeyPressed(key: Int, scancode: Int, action: Int, modifiers: Int) {
        controller.onKeyPressed(key, scancode, action, modifiers)
    }

    override fun onMouseButtonPressed(
        button: Int,
        action: Int,
        modifiers: Int,
        pos: GuiPoint
    ) {
        if (pos in bounds.size) {
            controller.onMouseButtonPressed(button, action, modifiers, pos)
        }
    }

    override fun onBoundsChanged() {
        controller.bounds = bounds.size
    }

    override fun draw(context: GuiContext) {
        val storage = controller.storage

        // TODO only display visible
        for (line in storage.lines) {
            context.drawText(
                storage.text.subSequence(line.rangeExclusive), // TODO
                root!!.theme.textColor,
                fontFamily,
                Anchor.TOP_LEFT of line.bounds moves Anchor.TOP_LEFT // TODO
            )
        }

        for (caret in controller.carets) {
            val line = storage.lines.getOrNull(caret.line) ?: StringTextEditorStorage.Line.EMPTY
            val offset = storage.font.getLineWidth(storage.text.subSequence(line.range.first, caret.index)) // TODO
            val x = line.bounds.minX + offset
            // TODO scale properly
            context.drawBox(
                x.toFloat() - 1f, line.bounds.minY.toFloat(),
                x.toFloat() + 1f, line.bounds.maxY.toFloat(),
                root!!.theme.textColor
            )
        }
    }
}