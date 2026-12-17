package net.typho.gui_util.text

import net.typho.rendering_util.api.ShaderInterface
import net.typho.rendering_util.util.GuiPoint

interface TextShaderInterface : ShaderInterface {
    fun setOffset(offset: GuiPoint)
}