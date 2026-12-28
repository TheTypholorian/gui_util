package net.typho.gui_util.text.editor

import net.typho.standard_util.gui.GuiPoint

interface Caret {
    fun left()

    fun leftWord()

    fun right()

    fun rightWord()

    fun up()

    fun down()

    fun type(string: String)

    fun insert(string: String)

    fun select(pos: GuiPoint)

    fun backspace()

    fun backspaceWord()

    fun delete()

    fun deleteWord()

    fun copy()

    fun paste()

    fun cut()
}