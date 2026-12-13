package net.typho.gui_util.resources

import net.typho.gui_util.text.FontAtlas
import net.typho.rendering_util.api.RenderContext

class FontLoader(
    @JvmField
    val context: RenderContext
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

    private val cache = mutableMapOf<Key, FontAtlas>()

    override fun close() {
        cache.values.forEach { it.close() }
        cache.clear()
    }

    @JvmOverloads
    fun get(
        path: String,
        fontSize: Float,
        range: IntRange = defaultCharacters
    ): FontAtlas {
        return cache.computeIfAbsent(Key(path, fontSize, range)) {
            FontAtlas(context, ResourceLoader.loadResourceAsByteBuffer(path) ?: throw NullPointerException("Font '$path' does not exist"), range, fontSize)
        }
    }
}