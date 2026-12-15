package net.typho.gui_util.text

interface StyledTextSupplier {
    val characterCount: Int

    fun accept(visitor: StyledTextVisitor)

    data class Unstyled(
        @JvmField
        val text: String
    ) : StyledTextSupplier {
        override val characterCount = text.count { !(it == '\n' || it == '\t') }

        override fun accept(visitor: StyledTextVisitor) {
            var startIndex = 0

            fun flush(index: Int) {
                if (startIndex < index) {
                    visitor.accept(text.substring(startIndex, index))
                    startIndex = index
                }
            }

            text.forEachIndexed { index, char ->
                when (char) {
                    '\n' -> {
                        flush(index)
                        startIndex = index + 1
                        visitor.newLine()
                    }
                    '\t' -> {
                        flush(index)
                        startIndex = index + 1
                        visitor.tab()
                    }
                }
            }

            flush(text.length)
        }
    }
}