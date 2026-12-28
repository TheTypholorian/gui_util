package net.typho.gui_util.text

import net.typho.standard_util.buffer.wrapDirectBuffer
import java.nio.ByteBuffer
import java.nio.file.Path
import kotlin.io.path.readBytes

data class FontFileInfo(
    @JvmField
    val data: ByteBuffer,
    @JvmField
    val range: CharRange
) {
    constructor(file: Path, range: CharRange) : this(file.readBytes().wrapDirectBuffer(), range)
}