package net.typho.gui_util.text.editor

import net.typho.gui_util.input.CharTypeObserver
import net.typho.gui_util.input.CursorMoveObserver
import net.typho.gui_util.input.KeyPressObserver
import net.typho.gui_util.input.MouseButtonObserver
import net.typho.standard_util.gui.GuiPoint
import net.typho.standard_util.gui.GuiSize
import org.lwjgl.glfw.GLFW.*

fun CharSequence.lineRanges(): List<IntRange> {
    val lines = mutableListOf<IntRange>()
    var start = 0

    for (i in indices) {
        val char = this[i]

        if (char == '\n') {
            lines.add(start..i)
            start = i + 1
        }
    }

    if (start <= length) {
        lines.add(start..length)
    }

    return lines
}

open class TextEditorController<C : Caret, S : TextEditorStorage<C>>(
    storage: S,
    bounds: GuiSize,
    @JvmField
    val draw: () -> Unit
) : CharTypeObserver, CursorMoveObserver, KeyPressObserver, MouseButtonObserver {
    var storage = storage
        set(value) {
            field = value
            draw()
        }
    var bounds = bounds
        set(value) {
            field = value
            draw()
        }
    @JvmField
    val carets = mutableListOf<C>()
    var mouseDown = false
        protected set

    override fun onCharTyped(char: Char) {
        carets.forEach { it.type(char.toString()) }
        draw()
    }

    override fun onCursorMoved(pos: GuiPoint) {
        if (mouseDown) {
            carets.forEach { it.select(pos) }
            draw()
        }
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
                        carets.forEach { it.type("\n") }
                    } else {
                        carets.forEach { it.insert("\n") }
                    }

                    draw()
                }
                GLFW_KEY_A -> {
                    if ((modifiers and GLFW_MOD_CONTROL) != 0) {
                        carets.clear()
                        carets.add(storage.selectAll())
                        draw()
                    }
                }
                GLFW_KEY_Z -> {
                    if ((modifiers and GLFW_MOD_CONTROL) != 0) {
                        storage.undo(carets)
                        draw()
                    }
                }
                GLFW_KEY_Y -> {
                    if ((modifiers and GLFW_MOD_CONTROL) != 0) {
                        storage.redo(carets)
                        draw()
                    }
                }
                GLFW_KEY_C -> {
                    if ((modifiers and GLFW_MOD_CONTROL) != 0) {
                        carets.single().copy() // TODO
                        draw()
                    }
                }
                GLFW_KEY_V -> {
                    if ((modifiers and GLFW_MOD_CONTROL) != 0) {
                        carets.single().paste() // TODO
                        draw()
                    }
                }
                GLFW_KEY_X -> {
                    if ((modifiers and GLFW_MOD_CONTROL) != 0) {
                        carets.single().cut() // TODO
                        draw()
                    }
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
                // TODO column select

                if ((modifiers and GLFW_MOD_SHIFT) != 0 && carets.isNotEmpty()) {
                    carets.forEach { it.select(pos) }
                } else {
                    carets.clear()
                    carets.add(storage.pick(pos))
                }

                mouseDown = true
                draw()
            }
            GLFW_RELEASE -> {
                mouseDown = false
            }
        }
    }
}