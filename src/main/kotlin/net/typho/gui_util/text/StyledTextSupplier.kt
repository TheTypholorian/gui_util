package net.typho.gui_util.text

import net.typho.rendering_util.util.Color

fun interface StyledTextSupplier {
    fun render(visitor: StyledTextVisitor)

    data class Single(
        @JvmField
        val text: CharSequence,
        @JvmField
        val style: String = FontStyles.REGULAR,
        @JvmField
        val color: Color = Color.black
    ) : StyledTextSupplier {
        override fun render(visitor: StyledTextVisitor) {
            visitor.setStyle(style)
            visitor.setColor(color)
            visitor.visit(text)
        }
    }
}