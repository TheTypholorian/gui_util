package net.typho.gui_util.resources

import net.typho.rendering_util.api.GpuShader
import net.typho.rendering_util.api.GpuShaderType
import net.typho.rendering_util.api.GpuVertexFormat
import net.typho.rendering_util.api.RenderContext
import net.typho.rendering_util.api.ShaderInterface
import net.typho.rendering_util.util.GlslPreprocessor
import net.typho.rendering_util.util.ShaderDefines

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
        val compute: String?,
        @JvmField
        val defines: ShaderDefines
    )

    private val cache = mutableMapOf<Key, GpuShader<*>>()

    override fun close() {
        cache.values.forEach { it.close() }
        cache.clear()
    }

    private fun String.loadText() = ResourceLoader.loadResourceAsText(this) ?: throw NullPointerException("Shader '$this' does not exist")

    private fun String.loadShader(defines: ShaderDefines): String {
        return GlslPreprocessor(loadText(), this, defines) { it.loadText() }.apply()
    }

    @Suppress("UNCHECKED_CAST")
    fun <I : ShaderInterface> get(
        format: GpuVertexFormat,
        fragmentData: List<String>,
        `interface`: ShaderInterface.Constructor<I>,
        vertex: String? = null,
        fragment: String? = null,
        geometry: String? = null,
        tessEvaluation: String? = null,
        tessControl: String? = null,
        compute: String? = null,
        defines: ShaderDefines = ShaderDefines()
    ): GpuShader<I> {
        return cache.computeIfAbsent(Key(format, fragmentData, vertex, fragment, geometry, tessEvaluation, tessControl, compute, defines)) {
            context.createShader(
                format,
                fragmentData,
                buildMap {
                    vertex?.let { put(GpuShaderType.VERTEX, it.loadShader(defines)) }
                    fragment?.let { put(GpuShaderType.FRAGMENT, it.loadShader(defines)) }
                    geometry?.let { put(GpuShaderType.GEOMETRY, it.loadShader(defines)) }
                    tessEvaluation?.let { put(GpuShaderType.TESS_EVALUATION, it.loadShader(defines)) }
                    tessControl?.let { put(GpuShaderType.TESS_CONTROL, it.loadShader(defines)) }
                    compute?.let { put(GpuShaderType.COMPUTE, it.loadShader(defines)) }
                },
                `interface`,
                buildString {
                    vertex?.let { append("vertex=$it ") }
                    fragment?.let { append("fragment=$it ") }
                    geometry?.let { append("geometry=$it ") }
                    tessEvaluation?.let { append("tessEvaluation=$it ") }
                    tessControl?.let { append("tessControl=$it ") }
                    compute?.let { append("compute=$it ") }
                }.trim()
            )
        } as GpuShader<I>
    }

    // for stinky java users
    @JvmOverloads
    fun <I : ShaderInterface> get(format: GpuVertexFormat, fragmentData: List<String>, `interface`: ShaderInterface.Constructor<I>, vertex: String, fragment: String, defines: ShaderDefines = ShaderDefines()): GpuShader<I> {
        return get(format, fragmentData, `interface`, vertex, fragment, null, null, null, null, defines)
    }
}