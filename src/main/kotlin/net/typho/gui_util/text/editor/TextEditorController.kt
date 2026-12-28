package net.typho.gui_util.text.editor

import net.typho.gui_util.input.CharTypeObserver
import net.typho.gui_util.input.KeyPressObserver
import net.typho.gui_util.input.MouseButtonObserver
import net.typho.rendering_util.util.GuiPoint
import net.typho.rendering_util.util.GuiSize
import org.lwjgl.glfw.GLFW.*

fun CharSequence.lineRanges(): List<IntRange> {
    val lines = mutableListOf<IntRange>()
    var start = 0

    for (i in indices) {
        val char = this[i]

        if (char == '\n' || char == '\r') {
            lines.add(start..i)
            start = i + 1

            val next = getOrNull(i + 1)
            if (next != null && next != char && (next == '\n' || next == '\r')) {
                start++
            }
        }
    }

    if (start <= length) {
        lines.add(start..length)
    }

    return lines
}

open class TextEditorController<C : Caret, S : TextEditorStorage<C>>(
    text: S,
    bounds: GuiSize,
    @JvmField
    val draw: () -> Unit
) : CharTypeObserver, KeyPressObserver, MouseButtonObserver {
    var storage = text
        set(value) {
            field = value
            draw()
        }
    var bounds = bounds
        set(value) {
            field = value

            if (lineWrapping) {
                storage.maxLineWidth = bounds.width
            } else {
                storage.maxLineWidth = null
            }

            draw()
        }
    @JvmField
    var columnSelectMode = false
    var lineWrapping = false
        set(value) {
            if (field != value) {
                field = value

                if (lineWrapping) {
                    storage.maxLineWidth = bounds.width
                } else {
                    storage.maxLineWidth = null
                }

                draw()
            }
        }
    @JvmField
    val carets = mutableListOf<C>()

    override fun onCharTyped(char: Char) {
        carets.forEach { it.type(char) }
        draw()
    }

    override fun onKeyPressed(
        key: Int,
        scancode: Int,
        action: Int,
        modifiers: Int
    ) {
        if (action == GLFW_PRESS || action == GLFW_REPEAT) {
            when (key) {
                GLFW_KEY_LEFT -> {
                    if ((modifiers and GLFW_MOD_CONTROL) == 0) {
                        carets.forEach { it.left() }
                    } else {
                        carets.forEach { it.leftWord() }
                    }

                    draw()
                }
                GLFW_KEY_RIGHT -> {
                    if ((modifiers and GLFW_MOD_CONTROL) == 0) {
                        carets.forEach { it.right() }
                    } else {
                        carets.forEach { it.rightWord() }
                    }

                    draw()
                }
                GLFW_KEY_UP -> {
                    carets.forEach { it.up() }
                    draw()
                }
                GLFW_KEY_DOWN -> {
                    carets.forEach { it.down() }
                    draw()
                }
                GLFW_KEY_BACKSPACE -> {
                    if ((modifiers and GLFW_MOD_CONTROL) == 0) {
                        carets.forEach { it.backspace() }
                    } else {
                        carets.forEach { it.backspaceWord() }
                    }

                    draw()
                }
                GLFW_KEY_DELETE -> {
                    if ((modifiers and GLFW_MOD_CONTROL) == 0) {
                        carets.forEach { it.delete() }
                    } else {
                        carets.forEach { it.deleteWord() }
                    }

                    draw()
                }
                GLFW_KEY_ENTER -> {
                    if ((modifiers and GLFW_MOD_ALT) == 0) {
                        carets.forEach { it.newLine() }
                    } else {
                        carets.forEach { it.insertLine() }
                    }

                    draw()
                }
            }
        }
    }

    override fun onMouseButtonPressed(
        button: Int,
        action: Int,
        modifiers: Int,
        pos: GuiPoint
    ) {
        when (action) {
            GLFW_PRESS -> {
                if (columnSelectMode && (modifiers and GLFW_MOD_ALT) != 0 && (modifiers and GLFW_MOD_SHIFT) != 0) { // TODO
                    carets.add(storage.pick(pos))
                    draw()
                } else {
                    carets.clear()
                    carets.add(storage.pick(pos))
                    draw()
                }
            }
        }
    }
}