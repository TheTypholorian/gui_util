package net.typho.gui_util.text

import net.typho.rendering_util.util.Color

interface StyledTextVisitor {
    fun accept(text: CharSequence)

    fun setStyle(value: String)

    fun setForeground(value: Color)

    fun setBackground(value: Color)
}