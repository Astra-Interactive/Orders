package ru.astrainteractive.astraorders.gui.bukkit.form.util

import io.papermc.paper.registry.data.dialog.input.DialogInput
import io.papermc.paper.registry.data.dialog.input.TextDialogInput
import net.kyori.adventure.text.Component
import ru.astrainteractive.astraorders.gui.bukkit.form.model.FormText

internal fun buildTextInput(
    key: String,
    label: Component,
    initial: String
): TextDialogInput {
    return DialogInput.text(key, label)
        .initial(initial.take(FormText.MAX_INPUT_LENGTH))
        .maxLength(FormText.MAX_INPUT_LENGTH)
        .build()
}
