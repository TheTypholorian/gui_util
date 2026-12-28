package net.typho.gui_util.text.editor

import net.typho.rendering_util.util.GuiPoint

interface TextEditorStorage<C : Caret> {
    val length: Int
    var maxLineWidth: Int?

    fun pick(pos: GuiPoint): C
}