package net.typho.gui_util.resources

import net.typho.standard_util.buffer.wrapDirectBuffer
import java.io.InputStream

interface ResourceLoader {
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