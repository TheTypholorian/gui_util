package net.typho.gui_util

import net.typho.rendering_util.api.GpuDataType
import net.typho.rendering_util.api.GpuVertexElement
import net.typho.rendering_util.api.GpuVertexFormat

object GuiVertexFormats {
    @JvmField
    val positionElement = GpuVertexElement("a_Position", GpuDataType.FLOAT, 2)
    @JvmField
    val quad = GpuVertexFormat(positionElement, GpuVertexElement.color)
    @JvmField
    val text = GpuVertexFormat(positionElement, GpuVertexElement.texCoord, GpuVertexElement.color)
}