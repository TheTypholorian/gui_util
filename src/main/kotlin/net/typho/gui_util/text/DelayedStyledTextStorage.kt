package net.typho.gui_util.text

import net.typho.standard_util.gui.Color
import net.typho.standard_util.string.subView

class DelayedStyledTextStorage(
    @JvmField
    val text: String
) : StyledTextSupplier {
    inner class Section(
        @JvmField
        var range: IntRange,
        @JvmField
        var style: String = FontStyles.REGULAR,
        @JvmField
        var color: Color? = null,
        @JvmField
        val decorations: MutableMap<TextDecoration<*>, StyledTextVisitor.DecorationAndValue<*>> = mutableMapOf()
    ) : StyledTextSupplier {
        override fun render(visitor: StyledTextVisitor) {
            visitor.setStyle(style)
            visitor.setColor(color)
            decorations.values.forEach { (decoration, value) -> visitor.enableDecorationUnchecked(decoration, value) }
            visitor.accept(text.subView(range))
        }

        fun <V> enableDecoration(type: TextDecoration<V>, value: V) {
            decorations[type] = StyledTextVisitor.DecorationAndValue(type, value)
        }

        @Suppress("UNCHECKED_CAST")
        fun <V> enableDecorationUnchecked(type: TextDecoration<V>, value: Any?) = enableDecoration(type, value as V)

        fun <V : Any> enableDecoration(type: TextDecoration<V?>) = enableDecoration(type, null)

        fun disableDecoration(type: TextDecoration<*>) {
            decorations.remove(type)
        }

        override fun toString(): String {
            return "Section(range=$range, style='$style', color=$color, decorations=$decorations)"
        }
    }

    @JvmField
    val sections = mutableListOf<Section>()

    init {
        sections.add(Section(text.indices))
    }

    fun split(range: IntRange): List<Section> {
        val result = mutableListOf<Section>()
        val iterator = sections.listIterator()

        while (iterator.hasNext()) {
            val section = iterator.next()
            val start = maxOf(section.range.first, range.first)
            val end = minOf(section.range.last, range.last)

            if (start > end) {
                continue
            }

            val originalEnd = section.range.last

            if (section.range.first < start) {
                iterator.set(
                    Section(
                        section.range.first..start,
                        section.style,
                        section.color,
                        section.decorations.toMutableMap()
                    )
                )

                iterator.add(
                    Section(
                        start..end,
                        section.style,
                        section.color,
                        section.decorations.toMutableMap()
                    )
                )

                result.add(iterator.previous())
                iterator.next()
            } else {
                section.range = start..end
                result.add(section)
            }

            if (end < originalEnd) {
                iterator.add(
                    Section(
                        end..originalEnd,
                        section.style,
                        section.color,
                        section.decorations.toMutableMap()
                    )
                )
            }
        }

        return result
    }

    override fun render(visitor: StyledTextVisitor) {
        var lastDecorations: Collection<TextDecoration<*>>? = null

        for (section in sections) {
            lastDecorations?.forEach { visitor.disableDecoration(it) }
            lastDecorations = section.decorations.keys
            section.render(visitor)
        }
    }
}