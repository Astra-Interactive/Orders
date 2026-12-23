package ru.astrainteractive.astraorders.gui.api.util

fun <T> List<T>.nextAfter(current: T, isBackward: Boolean): T {
    val step = if (isBackward) -1 else 1
    val index = indexOf(current) + step
    return get(index.mod(size))
}
