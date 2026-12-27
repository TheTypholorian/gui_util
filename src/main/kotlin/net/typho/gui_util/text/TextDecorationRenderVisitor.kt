package net.typho.gui_util.text

interface TextDecorationRenderVisitor {
    fun move(x: Float, y: Float)

    fun render(glyph: Glyph, x: Float)

    fun finish()
}