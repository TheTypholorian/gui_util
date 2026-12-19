package net.typho.gui_util.text

import net.typho.rendering_util.util.GuiSize

interface FontFamily {
    val fontSize: Float

    fun getFont(style: String): Font

    fun getTextBounds(text: StyledTextSupplier): GuiSize
}