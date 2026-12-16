package net.typho.gui_util.text

import net.typho.rendering_util.util.Color

fun interface StyledTextSupplier {
    fun accept(visitor: StyledTextVisitor)

    data class Single(
        @JvmField
        val text: CharSequence,
        @JvmField
        val style: String = FontStyles.REGULAR,
        @JvmField
        val color: Color = Color.black
    ) : StyledTextSupplier {
        override fun accept(visitor: StyledTextVisitor) {
            visitor.setStyle(style)
            visitor.setColor(color)
            visitor.accept(text)
        }
    }
}