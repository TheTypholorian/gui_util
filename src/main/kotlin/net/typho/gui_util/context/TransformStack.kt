package net.typho.gui_util.context

import org.joml.Matrix4f

/**
 * [org.joml.Matrix4fStack] except without a size limit
 */
open class TransformStack : Matrix4f() {
    @JvmField
    protected val stack = mutableListOf<Matrix4f>()
    var current = 0
    	protected set

    open fun push(): TransformStack {
        if (stack.size == current) {
            stack.add(Matrix4f())
        }

        stack[current++].set(this)
        return this
    }

    open fun pop(): TransformStack {
        current--
        set(stack[current])
        return this
    }
}