package net.typho.gui_util.text.editor

import net.typho.standard_util.gui.GuiPoint

interface TextEditorStorage<C : Caret> {
    val length: Int

    fun pick(pos: GuiPoint): C

    fun selectAll(): C

    fun undo(carets: MutableList<C>)

    fun redo(carets: MutableList<C>)
}