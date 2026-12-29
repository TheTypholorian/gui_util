package net.typho.gui_util.tree

import net.typho.gui_util.context.GuiContext
import net.typho.gui_util.text.FontFamily
import net.typho.gui_util.text.FontStyles
import net.typho.gui_util.text.HighlightTextDecoration
import net.typho.gui_util.text.StyledTextSupplier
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
        val selections = controller.carets
            .mapNotNull { caret ->
                val start = caret.selectionIndex ?: return@mapNotNull null
                minOf(start, caret.index)..maxOf(start, caret.index)
            }
            .sortedBy { it.first }
            .fold(mutableListOf<IntRange>()) { ranges, range ->
                val last = ranges.lastOrNull()

                if (last != null && range.first <= last.last + 1) {
                    ranges[ranges.lastIndex] = last.first..maxOf(last.last, range.last)
                } else {
                    ranges.add(range)
                }

                ranges
            }

        val self = bounds.size.atZero()
        val iterator = storage.lines.parsingIterator()

        while (iterator.hasNext()) {
            val line = iterator.peek()

            if (line.bounds.intersectsInclusive(self)) {
                break
            }

            iterator.next()
        }

        while (iterator.hasNext()) {
            val line = iterator.next()

            if (!line.bounds.intersectsInclusive(self)) {
                break
            }

            val supplier = StyledTextSupplier { visitor ->
                var index = line.range.first

                for (selection in selections) {
                    val start = maxOf(selection.first, line.range.first)
                    val end = minOf(selection.last, line.range.last)

                    if (start >= end) {
                        continue
                    }

                    if (index < start) {
                        visitor.accept(storage.text.subView(index..start))
                    }

                    visitor.enableDecoration(HighlightTextDecoration, root!!.theme.textSelectionColor)
                    visitor.accept(storage.text.subView(start..end))
                    visitor.disableDecoration(HighlightTextDecoration)

                    index = end
                }

                if (index < line.range.last) {
                    visitor.accept(storage.text.subView(index..line.range.last))
                }
            }

            context.drawText(
                supplier,
                root!!.theme.textColor, // TODO
                fontFamily,
                Anchor.TOP_LEFT of line.bounds moves Anchor.TOP_LEFT // TODO
            )
        }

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