package net.typho.gui_util

import net.typho.rendering_util.api.GpuShader
import net.typho.rendering_util.api.GpuShaderType
import net.typho.rendering_util.api.GpuVertexFormat
import net.typho.rendering_util.api.RenderContext

class ShaderLoader(
    @JvmField
    val context: RenderContext
) : AutoCloseable {
    private data class Key(
        @JvmField
        val format: GpuVertexFormat,
        @JvmField
        val fragmentData: List<String>,
        @JvmField
        val vertex: String?,
        @JvmField
        val fragment: String?,
        @JvmField
        val geometry: String?,
        @JvmField
        val tessEvaluation: String?,
        @JvmField
        val tessControl: String?,
        @JvmField
        val compute: String?
    )

    private val cache = mutableMapOf<Key, GpuShader>()

    override fun close() {
        cache.values.forEach { it.close() }
        cache.clear()
    }

    private fun String.loadShader() = ResourceLoader.loadResourceAsText(this) ?: throw NullPointerException("Shader '$this' does not exist")

    fun get(
        format: GpuVertexFormat,
        fragmentData: List<String>,
        vertex: String? = null,
        fragment: String? = null,
        geometry: String? = null,
        tessEvaluation: String? = null,
        tessControl: String? = null,
        compute: String? = null,
    ): GpuShader {
        return cache.computeIfAbsent(Key(format, fragmentData, vertex, fragment, geometry, tessEvaluation, tessControl, compute)) {
            context.createShader(
                format,
                fragmentData,
                buildMap {
                    vertex?.let { put(GpuShaderType.VERTEX, it.loadShader()) }
                    fragment?.let { put(GpuShaderType.FRAGMENT, it.loadShader()) }
                    geometry?.let { put(GpuShaderType.GEOMETRY, it.loadShader()) }
                    tessEvaluation?.let { put(GpuShaderType.TESS_EVALUATION, it.loadShader()) }
                    tessControl?.let { put(GpuShaderType.TESS_CONTROL, it.loadShader()) }
                    compute?.let { put(GpuShaderType.COMPUTE, it.loadShader()) }
                }
            )
        }
    }

    // for stinky java users
    fun get(format: GpuVertexFormat, fragmentData: List<String>, vertex: String, fragment: String): GpuShader {
        return get(format, fragmentData, vertex, fragment, null, null, null, null)
    }
}