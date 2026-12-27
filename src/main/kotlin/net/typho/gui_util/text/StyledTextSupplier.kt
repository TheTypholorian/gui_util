package net.typho.gui_util.text

fun interface StyledTextSupplier {
    fun render(visitor: StyledTextVisitor)

    operator fun plus(other: StyledTextSupplier): StyledTextSupplier {
        val self = this
        return {
            self.render(it)
            other.render(it)
        }
    }
}