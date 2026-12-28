package net.typho.gui_util.text

import net.typho.standard_util.gui.GuiSize

interface FontFamily {
    val fontSize: Float

    fun getFont(style: String): Font

    fun getTextBounds(text: StyledTextSupplier): GuiSize
}