package net.typho.gui_util.text.editor

interface Caret {
    fun left()

    fun leftWord()

    fun right()

    fun rightWord()

    fun up()

    fun down()

    fun type(char: Char)

    fun insert(char: Char)

    fun backspace()

    fun backspaceWord()

    fun delete()

    fun deleteWord()

    fun newLine()

    fun insertLine()
}