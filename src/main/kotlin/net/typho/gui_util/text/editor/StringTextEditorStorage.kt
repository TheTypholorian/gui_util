package net.typho.gui_util.text.editor

import net.typho.gui_util.text.Font
import net.typho.standard_util.collection.SetSizeQueue
import net.typho.standard_util.gui.GuiPoint
import net.typho.standard_util.gui.GuiRect
import net.typho.standard_util.string.subView
import java.awt.Toolkit
import java.awt.datatransfer.DataFlavor
import java.awt.datatransfer.StringSelection

open class StringTextEditorStorage(
    @JvmField
    val font: Font,
    text: String
) : TextEditorStorage<StringTextEditorStorage.StringCaret> {
    protected var cachedLines: List<Line>? = null
    var text = text
        protected set(value) {
            field = value
            cachedLines = null
        }
    override val length: Int
        get() = text.length
    val lines: List<Line>
        get() = cachedLines ?: calculateLines().also { cachedLines = it }

    @JvmField
    val edits = SetSizeQueue<Edit>(50)
    @JvmField
    var editIndex = 0

    fun clearRedo() {
        edits.removeLast(edits.size - editIndex)
    }

    fun insert(index: Int, string: String) {
        addEdit(Edit(index, "", string))
        text = text.substring(0, index) + string + text.substring(index)
        clearRedo()
    }

    fun replace(range: IntRange, string: String): String {
        val old = text.substring(range)
        addEdit(Edit(range.first, old, string))
        text = text.replaceRange(range, string)
        clearRedo()
        return old
    }

    fun remove(range: IntRange): String {
        val old = text.substring(range)
        addEdit(Edit(range.first, old, ""))
        text = text.removeRange(range)
        clearRedo()
        return old
    }

    fun remove(index: Int) {
        addEdit(Edit(index, text[index].toString(), ""))
        text = text.substring(0, index) + text.substring(index + 1)
        clearRedo()
    }

    fun addEdit(edit: Edit) {
        edits.add(edit)
        editIndex++
    }

    override fun undo(carets: MutableList<StringCaret>) {
        if (editIndex > 0) {
            val edit = edits[editIndex - 1]
            text = text.replaceRange(edit.index, edit.index + edit.after.length, edit.before)
            editIndex--
            carets.forEach {
                it.index = it.index.coerceIn(0, text.length)
                it.selectionIndex = it.selectionIndex?.coerceIn(0, text.length)
            }
        }
    }

    override fun redo(carets: MutableList<StringCaret>) {
        if (editIndex < edits.size) {
            val edit = edits[editIndex]
            text = text.replaceRange(edit.index, edit.index + edit.before.length, edit.after)
            editIndex++
            carets.forEach {
                it.index = it.index.coerceIn(0, text.length)
                it.selectionIndex = it.selectionIndex?.coerceIn(0, text.length)
            }
        }
    }

    protected open fun calculateLines(): List<Line> {
        var y = 0f

        return text.lineRanges().map { range ->
            Line(
                range,
                GuiRect.PosSize(
                    0,
                    y.toInt().also { y += font.lineHeight },
                    font.getLineWidth(text.subView(range.first until range.last)),
                    font.lineHeight.toInt()
                )
            )
        }
    }

    override fun pick(pos: GuiPoint): StringCaret {
        val lineIndex = (pos.y / font.lineHeight).toInt().coerceAtLeast(0).coerceAtMost(lines.size - 1)
        val line = lines[lineIndex]
        var x = 0f

        for (index in line.rangeExclusive) {
            val char = text[index]

            if (char == '\t') {
                val x1 = font.alignTab(x)

                if ((x1 + x) / 2 >= pos.x) {
                    return StringCaret(index)
                }

                x = x1
            } else {
                val glyph = font[char]!!

                if (x + glyph.xAdvance / 2 >= pos.x) {
                    return StringCaret(index)
                }

                x += glyph.xAdvance
            }
        }

        return StringCaret(line.range.last)
    }

    override fun selectAll(): StringCaret {
        return StringCaret(text.length, 0)
    }

    fun getLine(index: Int) = lines.binarySearch {
        when {
            index < it.range.first -> 1
            index > it.range.last -> -1
            else -> 0
        }
    }

    class Line(
        @JvmField
        val range: IntRange,
        @JvmField
        val bounds: GuiRect
    ) {
        @JvmField
        val rangeExclusive = range.first until range.last

        companion object {
            @JvmField
            val EMPTY = Line(IntRange(0, 0), GuiRect.PosSize(0, 0, 0, 0))
        }
    }

    data class Edit(
        @JvmField
        val index: Int,
        @JvmField
        val before: String,
        @JvmField
        val after: String
    )

    open inner class StringCaret(
        @JvmField
        var index: Int,
        @JvmField
        var selectionIndex: Int? = null
    ) : Caret {
        private fun left(chars: Int) {
            index -= chars
            selectionIndex = null
        }

        override fun left() {
            if (index > 0) {
                left(1)
            }
        }

        override fun leftWord() {
            var index = index
            var i = 0

            while (index > 0 && !text[index - 1].isLetterOrDigit()) {
                index--
                i++
            }

            while (index > 0 && text[index - 1].isLetterOrDigit()) {
                index--
                i++
            }

            left(i)
        }

        private fun right(chars: Int) {
            index += chars
            selectionIndex = null
        }

        override fun right() {
            if (index < text.length) {
                right(1)
            }
        }

        override fun rightWord() {
            var index = index
            var i = 0

            while (index < text.length && !text[index].isLetterOrDigit()) {
                index++
                i++
            }

            while (index < text.length && text[index].isLetterOrDigit()) {
                index++
                i++
            }

            right(i)
        }

        override fun up() {
            val line = getLine(index)

            if (line == 0) {
                index = 0
            } else {
                val targetX = font.getLineWidth(text.subView(lines[line].range.first..index))
                val line = lines[line]
                var x = 0f

                for (index in line.rangeExclusive) {
                    if (x >= targetX) {
                        this.index = index
                        return
                    }

                    val char = text[index]

                    if (char == '\t') {
                        x = font.alignTab(x)
                    } else {
                        x += font[char]!!.xAdvance
                    }
                }

                index = line.range.last
            }

            selectionIndex = null
        }

        override fun down() {
            val line = getLine(index)

            if (line == lines.size - 1) {
                index = length
            } else {
                val targetX = font.getLineWidth(text.subView(lines[line].range.first..index))
                val line = lines[line]
                var x = 0f

                for (index in line.rangeExclusive) {
                    if (x >= targetX) {
                        this.index = index
                        return
                    }

                    val char = text[index]

                    if (char == '\t') {
                        x = font.alignTab(x)
                    } else {
                        x += font[char]!!.xAdvance
                    }
                }

                index = line.range.last
            }

            selectionIndex = null
        }

        override fun type(string: String) {
            insert(string)
            right(string.length)
        }

        override fun insert(string: String) {
            val selectionIndex = selectionIndex

            if (selectionIndex == null) {
                insert(index, string)
            } else {
                if (index > selectionIndex) {
                    right(replace(selectionIndex until index, string).length)
                } else {
                    replace(index until selectionIndex, string)
                }

                this.selectionIndex = null
            }
        }

        override fun select(pos: GuiPoint) {
            val other = pick(pos)

            if (selectionIndex == null) {
                selectionIndex = index
            }

            index = other.index
        }

        override fun backspace() {
            if (text.isEmpty()) {
                return
            }

            val selectionIndex = selectionIndex

            if (selectionIndex == null) {
                if (index == 0) {
                    return
                }

                remove(index - 1)
                left()
            } else {
                val min = minOf(index, selectionIndex)
                val max = maxOf(index, selectionIndex)

                remove(min until max)

                index = min
                this.selectionIndex = null
            }
        }

        override fun backspaceWord() {
            if (text.isEmpty()) {
                return
            }

            if (selectionIndex != null) {
                backspace()
                return
            }

            var index = index
            var i = 0

            while (index > 0 && !text[index - 1].isLetterOrDigit()) {
                index--
                i++
            }

            while (index > 0 && text[index - 1].isLetterOrDigit()) {
                index--
                i++
            }

            remove(index until this.index)
            left(i)
        }

        override fun delete() {
            if (text.isEmpty()) {
                return
            }

            if (selectionIndex != null) {
                backspace()
                return
            }

            if (index == length) {
                return
            }

            remove(index)
        }

        override fun deleteWord() {
            if (text.isEmpty()) {
                return
            }

            if (selectionIndex != null) {
                backspace()
                return
            }

            var index = index

            while (index < text.length && !text[index].isLetterOrDigit()) {
                index++
            }

            while (index < text.length && text[index].isLetterOrDigit()) {
                index++
            }

            remove(this.index until index)
        }

        override fun copy() {
            if (selectionIndex == null) {
                val line = lines[getLine(index)]
                index = line.rangeExclusive.last
                selectionIndex = line.range.first
            }

            val selectionIndex = selectionIndex!!
            val min = minOf(index, selectionIndex)
            val max = maxOf(index, selectionIndex)
            Toolkit.getDefaultToolkit().systemClipboard.setContents(StringSelection(text.substring(min, max)), null)
        }

        override fun paste() {
            val clipboard = Toolkit.getDefaultToolkit().systemClipboard

            if (clipboard.isDataFlavorAvailable(DataFlavor.stringFlavor)) {
                type(clipboard.getData(DataFlavor.stringFlavor) as String)
            }
        }

        override fun cut() {
            copy()
            backspace()
        }
    }
}