package net.typho.gui_util.text

import net.typho.gui_util.context.GuiContext
import net.typho.rendering_util.util.Color

/**
 * All methods should return `this`
 */
interface StyledTextVisitor {
    fun accept(text: CharSequence): StyledTextVisitor

    /**
     * Default style names can be found in [FontStyles], and should be in PascalCase.
     *
     * Will always support [FontStyles.REGULAR], but no other styles are guaranteed.
     *
     * Defaults to [FontStyles.REGULAR] if a style is not supported.
     */
    fun setStyle(value: String): StyledTextVisitor

    fun setColor(value: Color?): StyledTextVisitor

    fun <V> enableDecoration(type: TextDecoration<V>, value: V): StyledTextVisitor

    @Suppress("UNCHECKED_CAST")
    fun <V> enableDecorationUnchecked(type: TextDecoration<V>, value: Any?) = enableDecoration(type, value as V)

    fun <V : Any> enableDecoration(type: TextDecoration<V?>) = enableDecoration(type, null)

    fun disableDecoration(type: TextDecoration<*>): StyledTextVisitor

    data class DecorationAndValue<V>(
        @JvmField
        val decoration: TextDecoration<V>,
        @JvmField
        val value: V
    ) {
        fun renderBeforeText(context: GuiContext, font: Font, foreground: Color, x: Float, y: Float): TextDecorationRenderVisitor? {
            return decoration.renderBeforeText(context, value, font, foreground, x, y)
        }

        fun renderAfterText(context: GuiContext, font: Font, foreground: Color, x: Float, y: Float): TextDecorationRenderVisitor? {
            return decoration.renderAfterText(context, value, font, foreground, x, y)
        }
    }
}