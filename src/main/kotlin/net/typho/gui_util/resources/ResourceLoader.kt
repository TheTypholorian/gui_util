package net.typho.gui_util.resources

import net.typho.rendering_util.util.wrapDirectBuffer
import java.io.InputStream

interface ResourceLoader {
    companion object : ResourceLoader {
        @JvmField
        val loaders = mutableListOf<ResourceLoader>(
            FromClassLoader(ResourceLoader::class.java.classLoader)
        )

        override fun loadResource(path: String): InputStream? {
            return loaders.firstNotNullOfOrNull { it.loadResource(path) }
        }
    }

    fun loadResource(path: String): InputStream?

    fun loadResourceAsBytes(path: String) = loadResource(path)?.use { it.readAllBytes() }

    fun loadResourceAsByteBuffer(path: String) = loadResourceAsBytes(path)?.wrapDirectBuffer()

    fun loadResourceAsText(path: String) = loadResource(path)?.use { it.reader().readText() }

    class FromClassLoader(
        @JvmField
        val classLoader: ClassLoader
    ) : ResourceLoader {
        override fun loadResource(path: String): InputStream? {
            return classLoader.getResourceAsStream(path)
        }
    }
}