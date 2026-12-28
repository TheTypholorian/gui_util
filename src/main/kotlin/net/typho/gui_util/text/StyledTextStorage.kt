package net.typho.gui_util.text

import net.typho.rendering_util.util.Color

class StyledTextStorage : StyledTextVisitor, StyledTextSupplier {
    data class Single(
        @JvmField
        var text: CharSequence,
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
            visitor.accept(text)
        }
    }

    @JvmField
    var style = FontStyles.REGULAR
    @JvmField
    var color: Color? = null
    @JvmField
    val decorations = mutableMapOf<TextDecoration<*>, StyledTextVisitor.DecorationAndValue<*>>()
    @JvmField
    val sections = mutableListOf<Single>()

    override fun accept(text: CharSequence): StyledTextStorage {
        sections.add(Single(text, style, color, decorations.toMutableMap()))
        return this
    }

    override fun setStyle(value: String): StyledTextStorage {
        style = value
        return this
    }

    override fun setColor(value: Color?): StyledTextStorage {
        color = value
        return this
    }

    override fun <V> enableDecoration(
        type: TextDecoration<V>,
        value: V
    ): StyledTextStorage {
        decorations[type] = StyledTextVisitor.DecorationAndValue(type, value)
        return this
    }

    override fun disableDecoration(type: TextDecoration<*>): StyledTextStorage {
        decorations.remove(type)
        return this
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