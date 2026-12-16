package net.typho.gui_util.text

import net.typho.rendering_util.util.Color

interface StyledTextVisitor {
    fun accept(text: CharSequence)

    /**
     * Default style names can be found in [FontStyles], and should be in PascalCase.
     *
     * Will always support [FontStyles.REGULAR], but no other styles are guaranteed.
     *
     * Defaults to [FontStyles.REGULAR] if a style is not supported.
     */
    fun setStyle(value: String)

    fun setColor(value: Color)

    fun <V : Any> setDecoration(type: TextDecoration<V>, value: V?)

    fun enableDecoration(type: TextDecoration<Unit>) = setDecoration(type, Unit)

    fun disableDecoration(type: TextDecoration<*>) = setDecoration(type, null)
}