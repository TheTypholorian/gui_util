package net.typho.gui_util.text

import net.typho.rendering_util.api.ShaderInterface
import net.typho.standard_util.gui.GuiPoint

interface TextShaderInterface : ShaderInterface {
    fun setOffset(offset: GuiPoint)
}