package net.typho.gui_util.text

import net.typho.rendering_util.util.Color

interface StyledTextVisitor {
    fun visit(text: CharSequence)

    /**
     * Default style names can be found in [FontStyles], and should be in PascalCase.
     *
     * Will always support [FontStyles.REGULAR], but no other styles are guaranteed.
     *
     * Defaults to [FontStyles.REGULAR] if a style is not supported.
     */
    fun setStyle(value: String)

    fun setColor(value: Color)

    fun <V> enableDecoration(type: TextDecoration<V>, value: V)

    fun <V : Any> enableDecoration(type: TextDecoration<V?>) = enableDecoration(type, null)

    fun disableDecoration(type: TextDecoration<*>)
}