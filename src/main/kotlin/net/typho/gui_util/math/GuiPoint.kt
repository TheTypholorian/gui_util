package net.typho.gui_util.math

import org.joml.Vector2i
import org.joml.Vector2ic

abstract class GuiPoint {
    abstract val x: Int
    abstract val y: Int

    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (other !is GuiPoint) return false

        if (x != other.x) return false
        if (y != other.y) return false

        return true
    }

    override fun hashCode(): Int {
        var result = x
        result = 31 * result + y
        return result
    }

    class Impl(
        override var x: Int,
        override var y: Int
    ) : GuiPoint()

    class Vec(
        @JvmField
        val vector: Vector2i
    ) : GuiPoint() {
        override val x: Int
            get() = vector.x
        override val y: Int
            get() = vector.y

        constructor(vector: Vector2ic) : this(Vector2i(vector))
    }
}