package net.typho.gui_util.text

import net.typho.gui_util.GuiVertexFormats
import net.typho.rendering_util.api.GpuTexture2D
import net.typho.rendering_util.api.GpuTextureReadFormat
import net.typho.rendering_util.api.GpuTextureStorageFormat
import net.typho.rendering_util.api.GpuVertexFormat
import net.typho.rendering_util.api.RenderContext
import net.typho.rendering_util.opengl.GlBufferTarget
import net.typho.rendering_util.opengl.GlBufferUsage
import net.typho.rendering_util.util.Color
import net.typho.rendering_util.util.QuadVertexArray
import net.typho.rendering_util.util.putPackedInt
import net.typho.rendering_util.util.skipFloat
import net.typho.rendering_util.util.wrapDirectBuffer
import org.lwjgl.stb.STBTTFontinfo
import org.lwjgl.stb.STBTTPackContext
import org.lwjgl.stb.STBTTPackedchar
import org.lwjgl.stb.STBTruetype.stbtt_GetFontVMetrics
import org.lwjgl.stb.STBTruetype.stbtt_InitFont
import org.lwjgl.stb.STBTruetype.stbtt_PackBegin
import org.lwjgl.stb.STBTruetype.stbtt_PackEnd
import org.lwjgl.stb.STBTruetype.stbtt_PackFontRange
import org.lwjgl.stb.STBTruetype.stbtt_ScaleForPixelHeight
import org.lwjgl.system.MemoryUtil.memAlloc
import org.lwjgl.system.MemoryUtil.memFree
import java.nio.ByteBuffer
import java.nio.file.Path
import kotlin.io.path.readBytes
import kotlin.math.floor
import kotlin.text.iterator

// TODO convert to interface
class FontAtlas(
    @JvmField
    val context: RenderContext,
    fontFile: ByteBuffer,
    @JvmField
    val range: IntRange,
    @JvmField
    val fontSize: Float
) : AutoCloseable {
    @JvmField
    val texture: GpuTexture2D
    @JvmField
    val width: Int
    @JvmField
    val height: Int
    @JvmField
    val glyphs = STBTTPackedchar.malloc(range.last - range.first + 1)

    @JvmField
    val info = STBTTFontinfo.malloc()
    @JvmField
    val ascent: Int
    @JvmField
    val descent: Int
    @JvmField
    val lineGap: Int
    @JvmField
    val scale: Float
    @JvmField
    val lineHeight: Float
    @JvmField
    val tabWidth: Float

    constructor(
        context: RenderContext,
        file: Path,
        range: IntRange,
        fontSize: Float
    ) : this(context, file.readBytes().wrapDirectBuffer(), range, fontSize)

    init {
        // stupid intellij
        @Suppress("CanBeVal")
        var width = 64
        @Suppress("CanBeVal")
        var height = 64
        var data: ByteBuffer
        val packed = STBTTPackContext.malloc()

        while (true) {
            data = memAlloc(width * height)
            stbtt_PackBegin(packed, data, width, height, 0, 1)
            // TODO multiple fonts in one atlas
            val succeeded = stbtt_PackFontRange(
                packed,
                fontFile,
                0,
                fontSize,
                range.first,
                glyphs
            )
            stbtt_PackEnd(packed)

            if (succeeded) {
                break
            }

            memFree(data)

            if (height >= width) {
                width *= 2
            } else {
                height *= 2
            }
        }

        packed.free()

        texture = context.createTexture2D(width, height, GpuTextureStorageFormat.R8)
        context.uploadToTexture(texture, GpuTextureReadFormat.R_UBYTE, data)
        this.width = width
        this.height = height

        stbtt_InitFont(info, fontFile)

        val pAscent = IntArray(1)
        val pDescent = IntArray(1)
        val pLineGap = IntArray(1)

        stbtt_GetFontVMetrics(info, pAscent, pDescent, pLineGap)
        ascent = pAscent[0]
        descent = pDescent[0]
        lineGap = pLineGap[0]
        scale = stbtt_ScaleForPixelHeight(info, fontSize)
        lineHeight = (ascent - descent + lineGap) * scale
        tabWidth = get(' ')?.xadvance()?.times(4f) ?: fontSize
    }

    override fun close() {
        texture.close()
        glyphs.free()
    }

    operator fun get(char: Char): STBTTPackedchar? {
        val index = char.code - range.first

        return if (index < 0 || index >= glyphs.capacity()) {
            null
        } else {
            glyphs[index]
        }
    }

    // TODO per-character coloring
    fun createTextBuffer(text: String, tint: Color): TextBuffer {
        val characterCount = text.count { !(it == '\n' || it == '\t') }
        val vertexBuffer = context.createBuffer(
            GuiVertexFormats.text * characterCount * 4,
            GlBufferTarget.ARRAY_BUFFER,
            GlBufferUsage.STATIC_DRAW
        )
        vertexBuffer.debugName { "Vertex buffer for text '$text'" }

        context.uploadToBuffer(GlBufferTarget.ARRAY_BUFFER, vertexBuffer.slice()) {
            fun vertex(
                x: Float, y: Float,
                u: Float, v: Float,
                tint: Color
            ) {
                putFloat(x).putFloat(y)
                putFloat(u).putFloat(v)
                putPackedInt(tint.packedRGBA)
            }

            var x = 0f
            var y = -ascent * scale

            for (char in text) {
                if (char == '\n') {
                    x = 0f
                    y -= lineHeight
                    continue
                } else if (char == '\t') {
                    x = (floor(x / tabWidth) + 1f) * tabWidth
                    continue
                }

                val glyph = get(char) ?: get(0.toChar()) ?: throw IllegalArgumentException("Unsupported char '$char'")

                val x0 = x + glyph.xoff()
                val y0 = y - glyph.yoff()
                val x1 = x + glyph.xoff2()
                val y1 = y - glyph.yoff2()

                val u0 = glyph.x0() / width.toFloat()
                val v0 = glyph.y0() / height.toFloat()
                val u1 = glyph.x1() / width.toFloat()
                val v1 = glyph.y1() / height.toFloat()

                vertex(x0, y0, u0, v0, tint)
                vertex(x1, y0, u1, v0, tint)
                vertex(x1, y1, u1, v1, tint)
                vertex(x0, y1, u0, v1, tint)

                x += glyph.xadvance()
            }
        }

        return TextBuffer(this, QuadVertexArray(GuiVertexFormats.text, vertexBuffer, characterCount * 6, context.quadIndexBuffer))
    }
}