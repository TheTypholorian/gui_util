package net.typho.gui_util.text

import net.typho.gui_util.GuiVertexFormats
import net.typho.rendering_util.api.*
import net.typho.rendering_util.opengl.GlBufferTarget
import net.typho.rendering_util.util.Color
import net.typho.rendering_util.util.GuiSize
import net.typho.rendering_util.util.QuadVertexArray
import org.lwjgl.stb.STBTTFontinfo
import org.lwjgl.stb.STBTTPackContext
import org.lwjgl.stb.STBTTPackedchar
import org.lwjgl.stb.STBTruetype.*
import org.lwjgl.system.MemoryUtil.memAlloc
import org.lwjgl.system.MemoryUtil.memFree
import java.nio.ByteBuffer
import kotlin.math.floor
import kotlin.math.max
import kotlin.properties.Delegates

// TODO convert to interface
class FontFamilyAtlas(
    @JvmField
    val context: RenderContext,
    regular: FontFileInfo,
    bold: FontFileInfo?,
    italic: FontFileInfo?,
    boldItalic: FontFileInfo?,
    @JvmField
    val fontSize: Float
) : AutoCloseable {
    class Font(
        @JvmField
        val file: FontFileInfo,
        @JvmField
        val info: STBTTFontinfo,
        @JvmField
        val ascent: Int,
        @JvmField
        val descent: Int,
        @JvmField
        val lineGap: Int,
        @JvmField
        val scale: Float,
        @JvmField
        val lineHeight: Float
    ) : AutoCloseable {
        @JvmField
        val glyphs = STBTTPackedchar.malloc(file.range.last.code - file.range.first.code + 1)
        var tabWidth by Delegates.notNull<Float>()

        fun alignTab(x: Float) = (floor(x / tabWidth) + 1f) * tabWidth

        operator fun get(char: Char): STBTTPackedchar? {
            val index = char.code - file.range.first.code

            return if (index < 0 || index >= glyphs.capacity()) {
                if (0.toChar() in file.range) {
                    glyphs[-file.range.first.code]
                } else {
                    null
                }
            } else {
                glyphs[index]
            }
        }

        fun pack(context: STBTTPackContext, fontSize: Float) = stbtt_PackFontRange(
            context,
            file.data,
            0,
            fontSize,
            file.range.first.code,
            glyphs
        )

        fun initTabWidth(fontSize: Float) {
            tabWidth = (this[' ']?.xadvance() ?: fontSize) * 4f
        }

        override fun close() {
            info.close()
            glyphs.close()
        }
    }

    @JvmField
    val texture: GpuTexture2D
    @JvmField
    val width: Int
    @JvmField
    val height: Int
    val regular = loadFont(regular)
    val bold = bold?.let { loadFont(it) }
    val italic = italic?.let { loadFont(it) }
    val boldItalic = boldItalic?.let { loadFont(it) }

    fun loadFont(file: FontFileInfo): Font {
        val info = STBTTFontinfo.malloc()

        stbtt_InitFont(info, file.data)

        val pAscent = IntArray(1)
        val pDescent = IntArray(1)
        val pLineGap = IntArray(1)

        stbtt_GetFontVMetrics(info, pAscent, pDescent, pLineGap)
        val scale = stbtt_ScaleForPixelHeight(info, fontSize)

        return Font(
            file,
            info,
            pAscent[0],
            pDescent[0],
            pLineGap[0],
            scale,
            (pAscent[0] - pDescent[0] + pLineGap[0]) * scale
        )
    }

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

            @Suppress("CanBeVal")
            var succeeded = this.regular.pack(packed, fontSize)
            this.bold?.let { succeeded = succeeded && it.pack(packed, fontSize) }
            this.italic?.let { succeeded = succeeded && it.pack(packed, fontSize) }
            this.boldItalic?.let { succeeded = succeeded && it.pack(packed, fontSize) }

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

        this.regular.initTabWidth(fontSize)
        this.bold?.initTabWidth(fontSize)
        this.italic?.initTabWidth(fontSize)
        this.boldItalic?.initTabWidth(fontSize)
    }

    override fun close() {
        texture.close()
        regular.close()
        bold?.close()
        italic?.close()
        boldItalic?.close()
    }

    @Suppress("KotlinConstantConditions")
    fun getFont(bold: Boolean, italic: Boolean) = when {
        !bold && !italic -> regular
        bold && !italic -> this.bold ?: regular
        !bold && italic -> this.italic ?: regular
        bold && italic -> boldItalic ?: regular
        else -> throw AssertionError()
    }

    fun getTextBounds(text: StyledTextSupplier): GuiSize {
        var height = 0f
        var currentLineHeight = 0f
        var width = 0f
        var x = 0f
        var bold = false
        var italic = false

        text.accept(object : StyledTextVisitor {
            override fun accept(text: CharSequence) {
                val font = getFont(bold, italic)

                text.forEach { char ->
                    currentLineHeight = max(currentLineHeight, font.lineHeight)

                    when (char) {
                        '\n' -> {
                            width = max(width, x)
                            x = 0f
                            height += currentLineHeight
                            currentLineHeight = 0f
                        }
                        '\t' -> {
                            x = font.alignTab(x)
                        }
                        else -> {
                            x += (font[char] ?: throw IllegalArgumentException("Unsupported char '$char'")).xadvance()
                        }
                    }
                }
            }

            override fun setBold(value: Boolean) {
                bold = value
            }

            override fun setItalic(value: Boolean) {
                italic = value
            }

            override fun setForeground(value: Color) {
            }

            override fun setBackground(value: Color) {
            }
        })

        height += currentLineHeight
        width = max(width, x)
        return GuiSize.Impl(width.toInt(), height.toInt())
    }

    fun renderText(
        text: StyledTextSupplier,
        pass: RenderPass,
        temp: QuadVertexArray,
        batchSize: Int
    ) {
        if (temp.format != GuiVertexFormats.text) {
            throw IllegalArgumentException("Vertex array must have vertex format GuiVertexFormats.text")
        }

        var foreground = Color.black
        var background = Color.empty
        var buffer = context.mapBuffer(GlBufferTarget.ARRAY_BUFFER, temp.vertexBuffer.slice())
        var written = 0
        var x = 0f
        var y = 0f
        var bold = false
        var italic = false

        fun flush(hasMore: Boolean) {
            if (written > 0) {
                buffer.close()
                pass.vertexArray = temp.get()
                pass.setUniform("u_Texture", texture)
                pass.setUniform("u_ColorMultiplier", foreground)
                pass.drawIndexed(GpuPrimitiveType.TRIANGLES, written * 6, GpuDataType.UNSIGNED_INT)
                written = 0

                if (hasMore) {
                    buffer = context.mapBuffer(GlBufferTarget.ARRAY_BUFFER, temp.vertexBuffer.slice())
                }
            }
        }

        text.accept(object : StyledTextVisitor {
            override fun accept(text: CharSequence) {
                val font = getFont(bold, italic)

                text.forEach { char ->
                    if (written == batchSize) {
                        flush(true)
                    }

                    when (char) {
                        '\n' -> {
                            x = 0f
                            y += font.lineHeight
                        }
                        '\t' -> {
                            x = font.alignTab(x)
                        }
                        else -> {
                            val glyph = font[char] ?: throw IllegalArgumentException("Unsupported char '$char'")

                            val x0 = x + glyph.xoff()
                            val y0 = -(y + glyph.yoff())
                            val x1 = x + glyph.xoff2()
                            val y1 = -(y + glyph.yoff2())

                            val u0 = glyph.x0() / this@FontFamilyAtlas.width.toFloat()
                            val v0 = glyph.y0() / height.toFloat()
                            val u1 = glyph.x1() / this@FontFamilyAtlas.width.toFloat()
                            val v1 = glyph.y1() / height.toFloat()

                            buffer.data.putFloat(x0).putFloat(y0).putFloat(u0).putFloat(v0)
                            buffer.data.putFloat(x1).putFloat(y0).putFloat(u1).putFloat(v0)
                            buffer.data.putFloat(x1).putFloat(y1).putFloat(u1).putFloat(v1)
                            buffer.data.putFloat(x0).putFloat(y1).putFloat(u0).putFloat(v1)

                            x += glyph.xadvance()
                            written++
                        }
                    }
                }
            }

            override fun setBold(value: Boolean) {
                bold = value
            }

            override fun setItalic(value: Boolean) {
                italic = value
            }

            override fun setForeground(value: Color) {
                flush(true)
                foreground = value
            }

            override fun setBackground(value: Color) {
                flush(true)
                background = value
            }
        })

        flush(false)
        buffer.close()
    }
}