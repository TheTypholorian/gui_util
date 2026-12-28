package net.typho.gui_util.text.editor

import net.typho.gui_util.text.Font
import net.typho.rendering_util.util.GuiPoint
import net.typho.rendering_util.util.GuiRect

open class StringTextEditorStorage(
    @JvmField
    val font: Font,
    text: String
) : TextEditorStorage<StringTextEditorStorage.StringCaret> {
    private var cachedLines: List<Line>? = null
    var text = text
        set(value) {
            field = value
            cachedLines = null
        }
    override val length: Int
        get() = text.length
    override var maxLineWidth: Int? = null
        set(value) {
            if (field != value) {
                field = value
                cachedLines = null
            }
        }
    val lines: List<Line>
        get() = calculateLines()

    protected open fun calculateLines(): List<Line> {
        cachedLines?.let { return it }

        val maxLineWidth = maxLineWidth

        if (maxLineWidth == null) {
            var y = 0f

            return text.lineRanges().map { range ->
                Line(
                    range,
                    GuiRect.PosSize(
                        0,
                        y.toInt().also { y += font.lineHeight },
                        font.getLineWidth(/* TODO */ text.subSequence(range.first until range.last)),
                        font.lineHeight.toInt()
                    )
                )
            }
        }

        val lines = mutableListOf<Line>()
        var y = 0f

        for (range in text.lineRanges()) {
            val width = font.getLineWidth(/* TODO */ text.subSequence(range.first until range.last))

            if (width <= maxLineWidth) {
                lines.add(Line(
                    range,
                    GuiRect.PosSize(0, y.toInt(), width, font.lineHeight.toInt())
                ))
                y += font.lineHeight
            } else {
                var index = range.first
                var lineStart = index
                var x = 0f

                fun newLine() {
                    val range = lineStart until index
                    val width = font.getLineWidth(/* TODO */ text.subSequence(range.first until range.last))
                    lines.add(Line(
                        range,
                        GuiRect.PosSize(0, y.toInt(), width, font.lineHeight.toInt())
                    ))

                    y += font.lineHeight
                    x = 0f
                    lineStart = index
                }

                while (index in range) {
                    val char = text[index]

                    if (char.isWhitespace()) {
                        val glyph = font[char]!!

                        if (lineStart != index && x + glyph.xAdvance > maxLineWidth) {
                            newLine()
                        } else {
                            x += glyph.xAdvance
                        }
                    } else {
                        val start = index++ // skip the char already tested

                        while (index in range) {
                            val char = text[index]

                            if (char.isWhitespace()) {
                                break
                            }

                            index++
                        }

                        val text = text.subSequence(start, index)
                        val width = font.getLineWidth(text)

                        if (lineStart != index && x + width > maxLineWidth) {
                            newLine()
                        } else {
                            x += width
                        }
                    }

                    index++
                }
            }
        }

        cachedLines = lines

        return lines
    }

    override fun pick(pos: GuiPoint): StringCaret {
        val lineIndex = (pos.y / font.lineHeight).toInt()

        if (lineIndex < 0) {
            return StringCaret(0, 0)
        } else if (lineIndex >= lines.size) {
            return StringCaret(length, lines.size - 1)
        }

        val line = lines[lineIndex]
        var x = 0f

        for (index in line.rangeExclusive) {
            val char = text[index]
            val glyph = font[char]!!

            if (x + glyph.xAdvance >= pos.x) {
                return StringCaret(index, lineIndex)
            }

            x += glyph.xAdvance
        }

        return StringCaret(line.range.last, lineIndex)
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
        index: Int,
        line: Int
    ) : Caret {
        // index is absolute, line is just for rendering
        var index = index
            private set
        var line = line
            private set

        private fun left(chars: Int) {
            index -= chars

            if (lines.getOrNull(line)?.range?.contains(index) != true) {
                line--
                index = lines[line].range.last
            }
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

            if (lines.getOrNull(line)?.range?.contains(index) != true) {
                line++
                index = lines[line].range.first
            }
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
                val targetX = font.getLineWidth(text.subSequence(lines[line].range.first, index))
                line--
                val line = lines[line]
                var x = 0f

                for (index in line.rangeExclusive) {
                    val char = text[index]
                    val glyph = font[char]!!

                    if (x >= targetX) {
                        this.index = index
                        return
                    }

                    x += glyph.xAdvance
                }

                index = line.range.last
            }
        }

        override fun down() {
            if (line == lines.size - 1) {
                index = length
            } else {
                val targetX = font.getLineWidth(text.subSequence(lines[line].range.first, index))
                line++
                val line = lines[line]
                var x = 0f

                for (index in line.rangeExclusive) {
                    val char = text[index]
                    val glyph = font[char]!!

                    if (x >= targetX) {
                        this.index = index
                        return
                    }

                    x += glyph.xAdvance
                }

                index = line.range.last
            }
        }

        override fun type(char: Char) {
            insert(char)

            right()
        }

        override fun insert(char: Char) {
            text = when (index) {
                0 -> char + text
                length -> text + char
                else -> text.substring(0, index) + char + text.substring(index)
            }
        }

        override fun backspace() {
            if (text.isEmpty()) {
                return
            }

            text = when (index) {
                0 -> return
                length -> text.substring(0, text.length - 1)
                else -> text.substring(0, index - 1) + text.substring(index)
            }

            left()
        }

        override fun backspaceWord() {
            if (text.isEmpty()) {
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

            var index = index

            while (index < text.length && !text[index].isLetterOrDigit()) {
                index++
            }

            while (index < text.length && text[index].isLetterOrDigit()) {
                index++
            }

            text = text.substring(0, this.index) + text.substring(index)
        }

        override fun newLine() {
            type('\n')
        }

        override fun insertLine() {
            insert('\n')
        }
    }
}