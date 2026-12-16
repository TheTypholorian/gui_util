package net.typho.gui_util.text

import net.typho.rendering_util.util.Color

class StyledTextStorage : StyledTextVisitor {
    @JvmField
    val nodes = mutableListOf<Node>()
    @JvmField
    var bold = false
    @JvmField
    var italic = false
    @JvmField
    var foreground = Color.black
    @JvmField
    var background = Color.empty

    override fun accept(text: CharSequence) {
        nodes.add(Node(text, bold, italic, foreground, background))
    }

    override fun setBold(bold: Boolean) {
        this.bold = bold
    }

    override fun setItalic(italic: Boolean) {
        this.italic = italic
    }

    override fun setForeground(color: Color) {
        this.foreground = color
    }

    override fun setBackground(color: Color) {
        this.background = color
    }

    data class Node(
        @JvmField
        val text: CharSequence,
        @JvmField
        val bold: Boolean,
        @JvmField
        val italic: Boolean,
        @JvmField
        val foreground: Color,
        @JvmField
        val background: Color
    )
}