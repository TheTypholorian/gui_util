package net.typho.gui_util.text

import net.typho.rendering_util.util.Color

interface StyledTextVisitor {
    fun accept(text: CharSequence)

    fun setBold(bold: Boolean)

    fun setItalic(italic: Boolean)

    fun setForeground(color: Color)

    fun setBackground(color: Color)
}