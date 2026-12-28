package net.typho.gui_util.text.editor

import net.typho.gui_util.text.Font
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
        set(value) {
            field = value
            cachedLines = null
        }
    override val length: Int
        get() = text.length
    val lines: List<Line>
        get() = cachedLines ?: calculateLines().also { cachedLines = it }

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
                    return StringCaret(index, lineIndex)
                }

                x = x1
            } else {
                val glyph = font[char]!!

                if (x + glyph.xAdvance / 2 >= pos.x) {
                    return StringCaret(index, lineIndex)
                }

                x += glyph.xAdvance
            }
        }

        return StringCaret(line.range.last, lineIndex)
    }

    override fun selectAll(): StringCaret {
        return StringCaret(text.length, lines.size - 1, 0)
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

    open inner class StringCaret(
        // index is absolute, line is just for rendering
        @JvmField var index: Int,
        @JvmField var line: Int,
        @JvmField
        var selectionIndex: Int? = null
    ) : Caret {
        private fun left(chars: Int) {
            index -= chars
            selectionIndex = null
        }

        override fun left() = left(1)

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

        override fun right() = right(1)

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
            if (line == 0) {
                index = 0
            } else {
                val targetX = font.getLineWidth(text.subView(lines[line].range.first..index))
                line--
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
            if (line == lines.size - 1) {
                index = length
            } else {
                val targetX = font.getLineWidth(text.subView(lines[line].range.first..index))
                line++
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
            line += string.count { it == '\n' }
            right(string.length)
        }

        override fun insert(string: String) {
            val selectionIndex = selectionIndex

            if (selectionIndex == null) {
                text = when (index) {
                    0 -> string + text
                    length -> text + string
                    else -> text.substring(0, index) + string + text.substring(index)
                }
            } else {
                if (index > selectionIndex) {
                    text = text.substring(0, selectionIndex) + string + text.substring(index)
                    right()
                } else {
                    text = text.substring(0, index) + string + text.substring(selectionIndex)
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
            line = other.line
        }

        override fun backspace() {
            if (text.isEmpty()) {
                return
            }

            val selectionIndex = selectionIndex

            if (selectionIndex == null) {
                text = when (index) {
                    0 -> return
                    length -> {
                        if (text.last() == '\n') {
                            line--
                        }

                        text.substring(0, text.length - 1)
                    }
                    else -> {
                        if (text[index] == '\n') {
                            line--
                        }

                        text.substring(0, index - 1) + text.substring(index)
                    }
                }

                left()
            } else {
                val min = minOf(index, selectionIndex)
                val max = maxOf(index, selectionIndex)
                line -= text.subView(min, max).count { it == '\n' }
                text = text.substring(0, min) + text.substring(max)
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

            text = text.substring(0, index) + text.substring(this.index)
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

            text = when (index) {
                0 -> text.substring(1)
                length -> return
                else -> text.substring(0, index) + text.substring(index + 1)
            }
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

            text = text.substring(0, this.index) + text.substring(index)
        }

        override fun copy() {
            if (selectionIndex == null) {
                val line = lines[line]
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