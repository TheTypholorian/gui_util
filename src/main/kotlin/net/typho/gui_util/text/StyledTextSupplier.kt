package net.typho.gui_util.text

fun interface StyledTextSupplier {
    fun accept(visitor: StyledTextVisitor)

    data class Unstyled(
        @JvmField
        val text: CharSequence
    ) : StyledTextSupplier {
        override fun accept(visitor: StyledTextVisitor) {
            visitor.accept(text)
        }
    }
}