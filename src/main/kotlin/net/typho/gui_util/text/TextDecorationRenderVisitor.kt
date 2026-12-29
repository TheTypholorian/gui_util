package net.typho.gui_util.text

interface TextDecorationRenderVisitor {
    fun newLine(x: Float, y: Float)

    fun render(char: Char, minX: Float, maxX: Float)

    fun finish()
}