package net.typho.gui_util.resources

import net.typho.gui_util.text.FontAtlas
import net.typho.rendering_util.api.RenderContext

class FontLoader(
    @JvmField
    val context: RenderContext,
    @JvmField
    val maxAtlases: Int?,
    @JvmField
    val maxDecay: Int?
) : AutoCloseable {
    companion object {
        @JvmField
        val defaultCharacters = 0 until 128
    }

    private data class Key(
        @JvmField
        val path: String,
        @JvmField
        val fontSize: Float,
        @JvmField
        val range: IntRange
    )

    private data class Value(
        @JvmField
        val atlas: FontAtlas,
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
        range: IntRange = defaultCharacters
    ): FontAtlas {
        return cache.computeIfAbsent(Key(path, fontSize, range)) {
            val atlas = FontAtlas(context, ResourceLoader.loadResourceAsByteBuffer(path) ?: throw NullPointerException("Font '$path' does not exist"), range, fontSize)
            Value(atlas, tickCounter, true)
        }.also { it.wasUsedThisTick = true }.atlas
    }
}