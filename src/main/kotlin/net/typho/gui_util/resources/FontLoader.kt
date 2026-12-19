package net.typho.gui_util.resources

import net.typho.gui_util.text.FontFileInfo
import net.typho.gui_util.text.FontStyles
import net.typho.gui_util.text.STBFontFamily
import net.typho.rendering_util.api.RenderContext

class FontLoader(
    @JvmField
    val context: RenderContext,
    @JvmField
    val resources: ResourceLoader,
    @JvmField
    val maxAtlases: Int?,
    @JvmField
    val maxDecay: Int?
) : AutoCloseable {
    companion object {
        @JvmField
        val defaultCharacters = 0.toChar() until 128.toChar()
    }

    private data class Key(
        @JvmField
        val path: String,
        @JvmField
        val fontSize: Float,
        @JvmField
        val range: CharRange
    )

    private data class Value(
        @JvmField
        val atlas: STBFontFamily,
        @JvmField
        var lastUsageTick: Int,
        @JvmField
        var wasUsedThisTick: Boolean
    )

    private val cache = mutableMapOf<Key, Value>()
    private var tickCounter = 0

    /**
     * Call this method occasionally to garbage collect atlases, this is an optional operation but recommended if you're dealing with a large pool of fonts.
     *
     * At the end of frame is good for static applications, but often changing applications like video games might want to call this less frequently.
     *
     * @return The number of atlases disposed.
     */
    fun tickCleanup(): Int {
        tickCounter++
        var disposed = 0

        // account for overflow
        if (tickCounter < 0) {
            tickCounter = 0
            cache.values.forEach { it.lastUsageTick = 0 }
        }

        cache.values.forEach {
            if (it.wasUsedThisTick) {
                it.wasUsedThisTick = false
                it.lastUsageTick = tickCounter
            }
        }

        if (maxAtlases != null && cache.size > maxAtlases) {
            var count = cache.size
            cache.values.removeIf {
                if (it.lastUsageTick < tickCounter && count > maxAtlases) {
                    count--
                    disposed++
                    it.atlas.close()
                    true
                } else {
                    false
                }
            }
        }

        if (maxDecay != null) {
            cache.values.removeIf {
                if (tickCounter - it.lastUsageTick > maxDecay) {
                    disposed++
                    it.atlas.close()
                    true
                } else {
                    false
                }
            }
        }

        return disposed
    }

    override fun close() {
        cache.values.forEach { it.atlas.close() }
        cache.clear()
    }

    @JvmOverloads
    fun get(
        path: String,
        fontSize: Float,
        range: CharRange = defaultCharacters,
        vararg extraStyles: String
    ): STBFontFamily {
        return cache.computeIfAbsent(Key(path, fontSize, range)) {
            fun load(path: String) = FontFileInfo(resources.loadResourceAsByteBuffer(path) ?: throw NullPointerException("Font '$path' does not exist"), range)

            fun tryLoad(path: String) = resources.loadResourceAsByteBuffer(path)?.let { FontFileInfo(it, range) }

            val atlas = STBFontFamily(
                context,
                buildMap {
                    put(FontStyles.REGULAR, load("$path-${FontStyles.REGULAR}.ttf"))
                    tryLoad("$path-${FontStyles.BOLD}.ttf")?.let { put(FontStyles.BOLD, it) }
                    tryLoad("$path-${FontStyles.ITALIC}.ttf")?.let { put(FontStyles.ITALIC, it) }
                    tryLoad("$path-${FontStyles.BOLD_ITALIC}.ttf")?.let { put(FontStyles.BOLD_ITALIC, it) }

                    extraStyles.forEach {
                        if (!containsKey(it)) {
                            put(it, load("$path-$it.ttf"))
                        }
                    }
                },
                fontSize
            )
            Value(atlas, tickCounter, true)
        }.also { it.wasUsedThisTick = true }.atlas
    }
}