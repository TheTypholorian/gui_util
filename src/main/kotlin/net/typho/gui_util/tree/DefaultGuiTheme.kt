package net.typho.gui_util.tree

import net.typho.gui_util.context.GuiContext
import net.typho.rendering_util.util.Anchor
import net.typho.standard_util.gui.Color

object DefaultGuiTheme : GuiTheme {
    const val FONT = "fonts/JetBrainsMono"
    const val FONT_SIZE = 22f
    const val CORNER_RADIUS = 5f

    @JvmField
    val light1: Color = Color.Cached(Color.IntRGB(229, 237, 255))
    @JvmField
    val light2: Color = Color.Cached(Color.IntRGB(211, 218, 234))
    @JvmField
    val light3: Color = Color.Cached(Color.IntRGB(190, 199, 219))

    @JvmField
    val dark1: Color = Color.Cached(Color.IntRGB(84, 92, 112))
    @JvmField
    val dark2: Color = Color.Cached(Color.IntRGB(69, 78, 96))
    @JvmField
    val dark3: Color = Color.Cached(Color.IntRGB(52, 62, 84))
    @JvmField
    val dark4: Color = Color.Cached(Color.IntRGB(37, 47, 71))
    @JvmField
    val dark5: Color = Color.Cached(Color.IntRGB(26, 35, 56))
    @JvmField
    val dark6: Color = Color.Cached(Color.IntRGB(19, 26, 40))
    @JvmField
    val dark7: Color = Color.Cached(Color.IntRGB(14, 19, 30))

    override val textColor = light1
    override val textSelectionColor = dark1
    override val clearColor = dark7

    override fun getFont(context: GuiContext) = context.getFont(FONT, FONT_SIZE)

    override fun drawButton(context: GuiContext, button: GuiButton) {
        context.drawRoundedBox(
            button.bounds.size.atZero(),
            CORNER_RADIUS,
            CORNER_RADIUS,
            dark1
        )
        context.drawRoundedBox(
            button.bounds.size.atZero().shrink(1),
            CORNER_RADIUS,
            CORNER_RADIUS,
            if (button.pressed) dark2 else if (button.hovered) dark4 else dark6
        )
        button.text?.let {
            context.drawText(
                it,
                textColor,
                getFont(context),
                Anchor.MIDDLE of button.bounds.size moves Anchor.MIDDLE
            )
        }
    }
}