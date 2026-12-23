package ru.astrainteractive.astraorders.gui.bukkit.form.util

import io.papermc.paper.dialog.Dialog
import io.papermc.paper.registry.data.dialog.ActionButton
import io.papermc.paper.registry.data.dialog.DialogBase
import io.papermc.paper.registry.data.dialog.action.DialogAction
import io.papermc.paper.registry.data.dialog.action.DialogActionCallback
import io.papermc.paper.registry.data.dialog.body.DialogBody
import io.papermc.paper.registry.data.dialog.input.DialogInput
import io.papermc.paper.registry.data.dialog.type.DialogType
import net.kyori.adventure.text.Component
import net.kyori.adventure.text.event.ClickCallback
import ru.astrainteractive.astraorders.gui.bukkit.form.model.FormText

private fun createButton(label: Component, callback: DialogActionCallback): ActionButton {
    val action = DialogAction.customClick(callback, ClickCallback.Options.builder().build())
    return ActionButton.builder(label)
        .action(action)
        .build()
}

internal fun createDialog(
    text: FormText,
    inputs: List<DialogInput>,
    submitCallback: DialogActionCallback,
    cancelCallback: DialogActionCallback
): Dialog {
    val base = DialogBase.builder(text.title)
        .body(text.body.map(DialogBody::plainMessage))
        .inputs(inputs)
        .build()
    val type = DialogType.confirmation(
        createButton(text.submit, submitCallback),
        createButton(text.cancel, cancelCallback)
    )
    return Dialog.create { factory ->
        factory.empty()
            .base(base)
            .type(type)
    }
}
