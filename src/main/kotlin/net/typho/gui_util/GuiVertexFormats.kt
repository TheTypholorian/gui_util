package net.typho.gui_util

import net.typho.rendering_util.api.GpuDataType
import net.typho.rendering_util.api.GpuVertexElement
import net.typho.rendering_util.api.GpuVertexElement.Interpretation
import net.typho.rendering_util.api.GpuVertexFormat

object GuiVertexFormats {
    @JvmField
    val positionElement = GpuVertexElement("a_Position", GpuDataType.FLOAT, 3)
    @JvmField
    val texCoordElement = GpuVertexElement("a_TexCoord", GpuDataType.FLOAT, 2)
    @JvmField
    val roundingCoordElement = GpuVertexElement("a_RoundingCoord", GpuDataType.FLOAT, 2)
    @JvmField
    val colorElement = GpuVertexElement("a_Color", GpuDataType.UNSIGNED_BYTE, 4, interpretation = Interpretation.NORMALIZED)

    @JvmField
    val quad = GpuVertexFormat(positionElement, colorElement)
    @JvmField
    val texturedQuad = GpuVertexFormat(positionElement, colorElement, texCoordElement)
    @JvmField
    val roundedQuad = GpuVertexFormat(positionElement, colorElement, roundingCoordElement)
    @JvmField
    val text = GpuVertexFormat(positionElement, texCoordElement, colorElement)
}