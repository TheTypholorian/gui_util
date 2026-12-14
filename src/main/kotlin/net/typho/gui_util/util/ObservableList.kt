package net.typho.gui_util.util

open class ObservableList<T>(
    @JvmField
    protected val onAdd: (T) -> Unit,
    @JvmField
    protected val onRemove: (T) -> Unit
) : AbstractMutableList<T>() {
    @JvmField
    protected val contents = mutableListOf<T>()
    override val size: Int
        get() = contents.size

    override fun add(index: Int, element: T) {
        contents.add(index, element)
        onAdd(element)
    }

    override fun removeAt(index: Int) = contents.removeAt(index).also { onRemove(it) }

    override fun get(index: Int) = contents[index]

    override fun set(index: Int, element: T): T {
        return contents.set(index, element).also {
            onRemove(it)
            onAdd(element)
        }
    }
}