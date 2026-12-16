package net.typho.gui_util.text

import net.typho.rendering_util.util.Color

interface StyledTextVisitor {
    fun accept(text: CharSequence)

    fun setBold(value: Boolean)

    fun setItalic(value: Boolean)

    fun setForeground(value: Color)

    fun setBackground(value: Color)
}