package ru.astrainteractive.astraorders.gui.bukkit.form.model

import net.kyori.adventure.text.Component

internal data class FormText(
    val title: Component,
    val body: List<Component>,
    val submit: Component,
    val cancel: Component
) {
    companion object {
        const val MAX_INPUT_LENGTH = 64
    }
}
