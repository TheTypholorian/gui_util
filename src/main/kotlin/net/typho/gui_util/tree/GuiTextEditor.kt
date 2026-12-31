package net.typho.gui_util.tree

import net.typho.gui_util.context.GuiContext
import net.typho.gui_util.text.DelayedStyledTextStorage
import net.typho.gui_util.text.FontFamily
import net.typho.gui_util.text.FontStyles
import net.typho.gui_util.text.HighlightTextDecoration
import net.typho.gui_util.text.StyledTextSupplier
import net.typho.gui_util.text.UnderlineTextDecoration
import net.typho.gui_util.text.editor.StringTextEditorStorage
import net.typho.gui_util.text.editor.TextEditorController
import net.typho.rendering_util.glfw.GlfwCursors
import net.typho.standard_util.collection.parsingIterator
import net.typho.standard_util.gui.Anchor
import net.typho.standard_util.gui.GuiPoint
import net.typho.standard_util.string.subView

open class GuiTextEditor(
    @JvmField
    val fontFamily: FontFamily,
    text: String
) : GuiLeaf() {
    var hovered = false
        protected set(value) {
            if (field != value) {
                field = value
                // TODO sorting order dependent if the cursor moves in one tick from one component to another (with special cursors)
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
        controller.onCursorMoved(pos)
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
        val text = DelayedStyledTextStorage(storage.text)

        for (caret in controller.carets) {
            val selectionIndex = caret.selectionIndex ?: continue
            val range = minOf(selectionIndex, caret.index)..maxOf(selectionIndex, caret.index)
            text.split(range).forEach {
                it.enableDecoration(HighlightTextDecoration, root!!.theme.textSelectionColor)
            }
        }

        context.drawText(
            text,
            root!!.theme.textColor, // TODO
            fontFamily,
            GuiPoint.zero
        )

        for (caret in controller.carets) {
            val line = storage.lines.getOrNull(storage.getLine(caret.index)) ?: StringTextEditorStorage.Line.EMPTY
            val offset = storage.font.getLineWidth(storage.text.subView(line.range.first..caret.index))
            val x = line.bounds.minX + offset
            val halfWidth = (fontFamily.fontSize / 30).coerceAtLeast(1f)
            context.drawBox(
                x.toFloat() - halfWidth, line.bounds.minY.toFloat(),
                x.toFloat() + halfWidth, line.bounds.maxY.toFloat(),
                root!!.theme.textColor
            )
        }
    }
}