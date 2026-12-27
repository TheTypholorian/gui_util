package net.typho.gui_util.text

fun interface StyledTextSupplier {
    fun render(visitor: StyledTextVisitor)
}