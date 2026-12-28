package net.typho.gui_util.text

import net.typho.rendering_util.api.GpuTexture2D
import net.typho.rendering_util.api.GpuTextureReadFormat
import net.typho.rendering_util.api.GpuTextureStorageFormat
import net.typho.rendering_util.api.RenderContext
import net.typho.rendering_util.util.Color
import net.typho.rendering_util.util.GuiSize
import org.lwjgl.stb.STBTTFontinfo
import org.lwjgl.stb.STBTTPackContext
import org.lwjgl.stb.STBTTPackedchar
import org.lwjgl.stb.STBTruetype.*
import org.lwjgl.system.MemoryUtil.memAlloc
import org.lwjgl.system.MemoryUtil.memFree
import java.nio.ByteBuffer
import kotlin.math.max

// TODO convert to interface
class STBFontFamily(
    @JvmField
    val context: RenderContext,
    files: Map<String, FontFileInfo>,
    override val fontSize: Float
) : FontFamily, AutoCloseable {
    @JvmField
    val texture: GpuTexture2D
    @JvmField
    val styles: Map<String, FontImpl>

    companion object {
        @JvmStatic
        fun readUnderlineMetrics(data: ByteBuffer): Pair<Int, Int> {
            val count = data.getShort(data.position() + 4).toInt() and 0xFFFF

            for (index in 0 until count) {
                val offset = data.position() + 12 + index * 16

                if (data.getInt(offset) == 0x706F7374) {
                    val table = data.getInt(offset + 8)
                    return data.getShort(table + 8).toInt() to data.getShort(table + 10).toInt()
                }
            }

            throw IllegalArgumentException("Font does not have underline metrics")
        }
    }

    fun loadFont(file: FontFileInfo, glyphs: List<Glyph>): FontImpl {
        val info = STBTTFontinfo.malloc()

        stbtt_InitFont(info, file.data)

        val pAscent = IntArray(1)
        val pDescent = IntArray(1)
        val pLineGap = IntArray(1)

        stbtt_GetFontVMetrics(info, pAscent, pDescent, pLineGap)
        val scale = stbtt_ScaleForPixelHeight(info, fontSize)

        val (underlineY, underlineHeight) = readUnderlineMetrics(file.data)

        info.close()

        return FontImpl(
            file.range,
            glyphs,
            texture,
            pAscent[0] * scale,
            pDescent[0] * scale,
            pLineGap[0] * scale,
            underlineY * scale,
            underlineHeight * scale
        )
    }

    init {
        if (files[FontStyles.REGULAR] == null) {
            throw NullPointerException("Font files must contain a '${FontStyles.REGULAR}' entry, got $files")
        }

        // stupid intellij
        @Suppress("CanBeVal")
        var width = 64
        @Suppress("CanBeVal")
        var height = 64
        var data: ByteBuffer
        val packContext = STBTTPackContext.malloc()
        val glyphs = files.mapValues { (style, file) -> file to STBTTPackedchar.malloc(file.range.last - file.range.first + 1) }

        while (true) {
            data = memAlloc(width * height)
            stbtt_PackBegin(packContext, data, width, height, 0, 1)
            val succeeded = glyphs.values.all { (file, glyphs) ->
                stbtt_PackFontRange(packContext, file.data, 0, fontSize, file.range.first.code, glyphs)
            }
            stbtt_PackEnd(packContext)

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

        texture = context.createTexture2D(width, height, GpuTextureStorageFormat.R8)
        context.uploadToTexture(texture, GpuTextureReadFormat.R_UBYTE, data)

        styles = glyphs.mapValues { entry ->
            val (file, glyphs) = entry.value
            loadFont(file, glyphs.map {
                Glyph(
                    it.xoff(),
                    it.yoff(),
                    it.xoff2(),
                    it.yoff2(),
                    it.x0() / width.toFloat(),
                    it.y0() / height.toFloat(),
                    it.x1() / width.toFloat(),
                    it.y1() / height.toFloat(),
                    it.xadvance()
                )
            })
        }

        packContext.close()
        glyphs.values.forEach { (file, glyphs) -> glyphs.close() }
        memFree(data)
    }

    override fun close() {
        texture.close()
    }

    override fun getFont(style: String) = styles[style] ?: (styles[FontStyles.REGULAR]!!)

    override fun getTextBounds(text: StyledTextSupplier): GuiSize {
        var height = 0f
        var currentLineHeight = 0f
        var width = 0f
        var x = 0f
        var font = getFont(FontStyles.REGULAR)

        fun flush() {
            width = max(width, x)
            x = 0f
            height += currentLineHeight
            currentLineHeight = font.lineHeight
        }

        text.render(object : StyledTextVisitor {
            override fun accept(text: CharSequence): StyledTextVisitor {
                text.forEach { char ->
                    currentLineHeight = max(currentLineHeight, font.lineHeight)

                    when (char) {
                        '\n' -> flush()
                        '\t' -> x = font.alignTab(x)
                        else -> x += (font[char] ?: throw IllegalArgumentException("Unsupported char '$char'")).xAdvance
                    }
                }

                return this
            }

            override fun setStyle(value: String): StyledTextVisitor {
                font = getFont(value)

                return this
            }

            override fun setColor(value: Color?): StyledTextVisitor {
                return this
            }

            override fun <V> enableDecoration(type: TextDecoration<V>, value: V): StyledTextVisitor {
                return this
            }

            override fun disableDecoration(type: TextDecoration<*>): StyledTextVisitor {
                return this
            }
        })

        flush()
        return GuiSize.Impl(width.toInt(), height.toInt())
    }
}