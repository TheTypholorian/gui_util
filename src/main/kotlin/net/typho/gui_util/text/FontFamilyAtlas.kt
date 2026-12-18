package net.typho.gui_util.text

import net.typho.gui_util.context.GuiContext
import net.typho.rendering_util.api.GpuTexture2D
import net.typho.rendering_util.api.GpuTextureReadFormat
import net.typho.rendering_util.api.GpuTextureStorageFormat
import net.typho.rendering_util.api.RenderContext
import net.typho.rendering_util.util.Color
import net.typho.rendering_util.util.GuiPoint
import net.typho.rendering_util.util.GuiSize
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
    files: Map<String, FontFileInfo>,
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
    @JvmField
    val styles = files.mapValues { loadFont(it.value) }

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
        if (files[FontStyles.REGULAR] == null) {
            throw NullPointerException("Font files must contain a '${FontStyles.REGULAR}' entry, got $files")
        }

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
            val succeeded = styles.values.all { it.pack(packed, fontSize) }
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

        styles.values.forEach { it.initTabWidth(fontSize) }
    }

    override fun close() {
        texture.close()
        styles.values.forEach { it.close() }
    }

    fun getFont(style: String) = styles[style] ?: (styles[FontStyles.REGULAR]!!)

    fun getTextBounds(text: StyledTextSupplier): GuiSize {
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

        text.accept(object : StyledTextVisitor {
            override fun accept(text: CharSequence) {
                text.forEach { char ->
                    currentLineHeight = max(currentLineHeight, font.lineHeight)

                    when (char) {
                        '\n' -> flush()
                        '\t' -> x = font.alignTab(x)
                        else -> x += (font[char] ?: throw IllegalArgumentException("Unsupported char '$char'")).xadvance()
                    }
                }
            }

            override fun setStyle(value: String) {
                font = getFont(value)
            }

            override fun setColor(value: Color) {
            }

            override fun <V : Any> setDecoration(type: TextDecoration<V>, value: V?) {
            }
        })

        flush()
        return GuiSize.Impl(width.toInt(), height.toInt())
    }

    fun renderText(text: StyledTextSupplier, context: GuiContext, origin: GuiPoint) {
        var font = getFont(FontStyles.REGULAR)
        var foreground = Color.black

        class DecorationTracker<V : Any>(
            @JvmField
            val decoration: TextDecoration<V>,
            @JvmField
            val value: V
        ) {
            fun renderBeforeText(glyph: STBTTPackedchar, x: Float, y: Float) {
                decoration.renderBeforeText(context, value, font, foreground, glyph, x, y)
            }

            fun renderAfterText(glyph: STBTTPackedchar, x: Float, y: Float) {
                decoration.renderAfterText(context, value, font, foreground, glyph, x, y)
            }
        }

        val decorations = mutableMapOf<TextDecoration<*>, DecorationTracker<*>>()
        var x = origin.x.toFloat()
        var y = origin.y.toFloat()

        text.accept(object : StyledTextVisitor {
            override fun accept(text: CharSequence) {
                text.forEach { char ->
                    when (char) {
                        '\n' -> {
                            x = origin.x.toFloat()
                            y -= font.lineHeight
                        }
                        '\t' -> {
                            x = font.alignTab(x)
                        }
                        else -> {
                            val glyph = font[char] ?: throw IllegalArgumentException("Unsupported char '$char'")

                            val minX = x + glyph.xoff()
                            val minY = y - glyph.yoff()
                            val maxX = x + glyph.xoff2()
                            val maxY = y - glyph.yoff2()

                            val minU = glyph.x0() / this@FontFamilyAtlas.width.toFloat()
                            val minV = glyph.y0() / height.toFloat()
                            val maxU = glyph.x1() / this@FontFamilyAtlas.width.toFloat()
                            val maxV = glyph.y1() / height.toFloat()

                            decorations.values.forEach {
                                it.renderBeforeText(glyph, x, y)
                            }

                            context.drawSingleChannelTexturedBox(
                                texture,
                                minX, minY,
                                maxX, maxY,
                                minU, minV,
                                maxU, maxV,
                                foreground
                            )

                            decorations.values.forEach {
                                it.renderAfterText(glyph, x, y)
                            }

                            x += glyph.xadvance()
                        }
                    }
                }
            }

            override fun setStyle(value: String) {
                font = getFont(value)
            }

            override fun setColor(value: Color) {
                foreground = value
            }

            override fun <V : Any> setDecoration(type: TextDecoration<V>, value: V?) {
                if (value == null) {
                    decorations.remove(type)
                } else {
                    decorations[type] = DecorationTracker(type, value)
                }
            }
        })
    }
}