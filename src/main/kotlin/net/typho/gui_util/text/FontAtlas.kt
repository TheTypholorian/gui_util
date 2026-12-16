package net.typho.gui_util.text

import net.typho.gui_util.GuiVertexFormats
import net.typho.rendering_util.api.GpuTexture2D
import net.typho.rendering_util.api.GpuTextureReadFormat
import net.typho.rendering_util.api.GpuTextureStorageFormat
import net.typho.rendering_util.api.RenderContext
import net.typho.rendering_util.api.RenderPass
import net.typho.rendering_util.opengl.GlBufferTarget
import net.typho.rendering_util.opengl.GlBufferUsage
import net.typho.rendering_util.util.Anchor
import net.typho.rendering_util.util.Color
import net.typho.rendering_util.util.ElementOffset
import net.typho.rendering_util.util.GuiRect
import net.typho.rendering_util.util.QuadVertexArray
import net.typho.rendering_util.util.putColor
import net.typho.rendering_util.util.wrapDirectBuffer
import org.lwjgl.stb.STBTTFontinfo
import org.lwjgl.stb.STBTTPackContext
import org.lwjgl.stb.STBTTPackedchar
import org.lwjgl.stb.STBTruetype.*
import org.lwjgl.system.MemoryUtil.memAlloc
import org.lwjgl.system.MemoryUtil.memFree
import java.nio.ByteBuffer
import java.nio.file.Path
import kotlin.io.path.readBytes
import kotlin.math.floor
import kotlin.math.max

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
            if (0 in range) {
                glyphs[-range.first]
            } else {
                null
            }
        } else {
            glyphs[index]
        }
    }

    // TODO both 2D and 3D
    fun renderText(
        text: StyledTextSupplier,
        pass: RenderPass,
        position: ElementOffset,
        temp: QuadVertexArray,
        batchSize: Int
    ): TextBuffer {
        if (temp.format != GuiVertexFormats.quad) {
            throw IllegalArgumentException("Temp quad vertex array must have vertex format GuiVertexFormats.quad")
        }

        val storage = StyledTextStorage()
        text.accept(storage)
        val lines = storage.nodes.sumOf { it.text.count { it == '\n' } }
        var width = 0f

        var x = 0f

        storage.nodes.forEach { node ->
            node.text.forEach { char ->
                when (char) {
                    '\n' -> {
                        width = max(width, x)
                        x = 0f
                    }
                    '\t' -> {
                        x = (floor(x / tabWidth) + 1f) * tabWidth
                    }
                    else -> {
                        x += (get(char) ?: throw IllegalArgumentException("Unsupported char '$char'")).xadvance()
                    }
                }
            }
        }

        width = max(width, x)
        x = 0f
        val height = lines * lineHeight
        val offset = position.getOffset(Anchor.TOP_LEFT, GuiRect.Size(width.toInt(), height.toInt()))

        storage.nodes.forEach { node ->
            node.text.forEach { char ->
                when (char) {
                    '\n' -> {
                        width = max(width, x)
                        x = 0f
                    }
                    '\t' -> {
                        x = (floor(x / tabWidth) + 1f) * tabWidth
                    }
                    else -> {
                        x += (get(char) ?: throw IllegalArgumentException("Unsupported char '$char'")).xadvance()
                    }
                }
            }
        }

        var maxWidth = 0f
        var index = 0

        context.uploadToBuffer(GlBufferTarget.ARRAY_BUFFER, vertexArray.vertexBuffer.slice()) {
            val visitor = object : StyledTextVisitor {
                @JvmField
                var x = 0f
                @JvmField
                var y = ascent * scale
                @JvmField
                var foreground: Color = Color.white

                override fun accept(text: CharSequence) {
                    index += text.length

                    if (index > characterCount) {
                        throw IllegalArgumentException("Overflow in StyledTextSupplier character count (expected at least $index but got $characterCount)")
                    }

                    for (char in text) {
                        val glyph = get(char) ?: throw IllegalArgumentException("Unsupported char '$char'")

                        val x0 = x + glyph.xoff()
                        val y0 = -(y + glyph.yoff())
                        val x1 = x + glyph.xoff2()
                        val y1 = -(y + glyph.yoff2())

                        val u0 = glyph.x0() / this@FontAtlas.width.toFloat()
                        val v0 = glyph.y0() / height.toFloat()
                        val u1 = glyph.x1() / this@FontAtlas.width.toFloat()
                        val v1 = glyph.y1() / height.toFloat()

                        putFloat(x0).putFloat(y0).putFloat(u0).putFloat(v0).putColor(foreground)
                        putFloat(x1).putFloat(y0).putFloat(u1).putFloat(v0).putColor(foreground)
                        putFloat(x1).putFloat(y1).putFloat(u1).putFloat(v1).putColor(foreground)
                        putFloat(x0).putFloat(y1).putFloat(u0).putFloat(v1).putColor(foreground)

                        x += glyph.xadvance()
                        maxWidth = maxWidth.coerceAtLeast(x)
                    }
                }

                override fun newLine() {
                    lines++
                    x = 0f
                    y += lineHeight
                }

                override fun tab() {
                    x = (floor(x / tabWidth) + 1f) * tabWidth
                }

                override fun setBold(bold: Boolean) {
                    TODO("Not yet implemented")
                }

                override fun setItalic(italic: Boolean) {
                    TODO("Not yet implemented")
                }

                override fun setForeground(color: Color) {
                    foreground = color
                }

                override fun setBackground(color: Color) {
                    TODO("Not yet implemented")
                }
            }

            text.accept(visitor)
        }

        if (index != characterCount) {
            throw IllegalArgumentException("Underflow in StyledTextSupplier character count (expected $index but got $characterCount)")
        }

        return TextBuffer(this, vertexArray, maxWidth, lines * lineHeight)
    }
}