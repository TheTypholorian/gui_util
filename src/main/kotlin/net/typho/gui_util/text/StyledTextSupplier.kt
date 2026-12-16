package net.typho.gui_util.text

import net.typho.rendering_util.util.Color

fun interface StyledTextSupplier {
    fun accept(visitor: StyledTextVisitor)

    data class Single(
        @JvmField
        val text: CharSequence,
        @JvmField
        val bold: Boolean = false,
        @JvmField
        val italic: Boolean = false,
        @JvmField
        val foreground: Color = Color.black,
        @JvmField
        val background: Color = Color.empty
    ) : StyledTextSupplier {
        override fun accept(visitor: StyledTextVisitor) {
            visitor.setBold(bold)
            visitor.setItalic(italic)
            visitor.setForeground(foreground)
            visitor.setBackground(background)
            visitor.accept(text)
        }
    }
}