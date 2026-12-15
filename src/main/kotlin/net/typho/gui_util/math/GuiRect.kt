package net.typho.gui_util.math

import kotlin.math.max
import kotlin.math.min

@Suppress("ConvertTwoComparisonsToRangeCheck")
abstract class GuiRect {
    abstract val minX: Int
    abstract val minY: Int
    open val maxX: Int
        get() = minX + width
    open val maxY: Int
        get() = minY + height
    open val width: Int
        get() = maxX - minX
    open val height: Int
        get() = maxY - minY
    open val area: Int
        get() = width * height
    open val perimeter: Int
        get() = width * 2 + height * 2

    fun contains(x: Int, y: Int): Boolean {
        return x > minX && x < maxX && y > minY && y < maxY
    }

    fun containsInclusive(x: Int, y: Int): Boolean {
        return x >= minX && x <= maxX && y >= minY && y <= maxY
    }

    fun intersects(minX: Int, minY: Int, maxX: Int, maxY: Int): Boolean {
        return this.minX < maxX && this.maxX > minX && this.minY < maxY && this.maxY > minY
    }

    fun intersectsInclusive(minX: Int, minY: Int, maxX: Int, maxY: Int): Boolean {
        return this.minX <= maxX && this.maxX >= minX && this.minY <= maxY && this.maxY >= minY
    }

    fun intersection(minX: Int, minY: Int, maxX: Int, maxY: Int): GuiRect {
        return MinMax(
            if (this.minX < minX) minX else this.minX,
            if (this.minY < minY) minY else this.minY,
            if (this.maxX > maxX) maxX else this.maxX,
            if (this.maxY > maxY) maxY else this.maxY
        )
    }

    fun union(minX: Int, minY: Int, maxX: Int, maxY: Int): GuiRect {
        return MinMax(
            min(this.minX, minX),
            min(this.minY, minY),
            max(this.maxX, maxX),
            max(this.maxY, maxY)
        )
    }

    fun union(x: Int, y: Int): GuiRect {
        return MinMax(
            min(minX, x),
            min(minY, y),
            max(maxX, x),
            max(maxY, y)
        )
    }

    fun offset(x: Int, y: Int): GuiRect {
        return MinMax(minX + x, minY + y, maxX + x, maxY + y)
    }

    fun equalsMinMax(minX: Int, minY: Int, width: Int, height: Int): Boolean {
        return this.minX == minX && this.minY == minY && this.width == width && this.height == height
    }

    fun equalsPosSize(minX: Int, minY: Int, maxX: Int, maxY: Int): Boolean {
        return this.minX == minX && this.minY == minY && this.maxX == maxX && this.maxY == maxY
    }

    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (other !is GuiRect) return false

        if (minX != other.minX) return false
        if (minY != other.minY) return false
        if (width != other.width) return false
        if (height != other.height) return false

        return true
    }

    override fun hashCode(): Int {
        var result = minX
        result = 31 * result + minY
        result = 31 * result + width
        result = 31 * result + height
        return result
    }

    class MinMax(
        override var minX: Int,
        override var minY: Int,
        override var maxX: Int,
        override var maxY: Int
    ) : GuiRect()

    class PosSize(
        override var minX: Int,
        override var minY: Int,
        override var width: Int,
        override var height: Int
    ) : GuiRect()
}