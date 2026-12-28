package net.typho.gui_util.input

fun interface KeyPressObserver {
    fun onKeyPressed(
        key: Int,
        scancode: Int,
        action: Int,
        modifiers: Int
    )
}