package net.typho.gui_util.text

import net.typho.standard_util.gui.Color

class StyledTextStorage : StyledTextVisitor, StyledTextSupplier {
    data class Section(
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
    val sections = mutableListOf<Section>()

    override fun accept(text: CharSequence) {
        sections.add(Section(text, style, color, decorations.toMutableMap()))
    }

    override fun setStyle(value: String) {
        style = value
    }

    override fun setColor(value: Color?) {
        color = value
    }

    override fun <V> enableDecoration(
        type: TextDecoration<V>,
        value: V
    ) {
        decorations[type] = StyledTextVisitor.DecorationAndValue(type, value)
    }

    override fun disableDecoration(type: TextDecoration<*>) {
        decorations.remove(type)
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