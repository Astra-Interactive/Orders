package ru.astrainteractive.astraorders.gui.bukkit.form.gui

import io.papermc.paper.dialog.Dialog
import ru.astrainteractive.astraorders.gui.api.form.component.DeliveryFormComponent
import ru.astrainteractive.astraorders.gui.bukkit.context.api.MenuContext
import ru.astrainteractive.astraorders.gui.bukkit.form.model.FormText
import ru.astrainteractive.astraorders.gui.bukkit.form.util.buildDialog
import ru.astrainteractive.astraorders.gui.bukkit.form.util.buildTextInput
import ru.astrainteractive.astraorders.gui.bukkit.form.util.readText

internal class DeliveryFormDialog(
    private val context: MenuContext,
    private val component: DeliveryFormComponent
) {
    fun buildDialog(): Dialog {
        val form = context.translation.form
        val text = FormText(
            title = context.render(form.deliverTitle),
            body = emptyList(),
            submit = context.render(form.submit),
            cancel = context.render(form.cancel)
        )
        return text.buildDialog(
            inputs = listOf(
                buildTextInput(
                    key = AMOUNT_KEY,
                    label = context.render(form.deliverLabel),
                    initial = ""
                )
            ),
            submitCallback = { response, _ -> component.onSubmit(response.readText(AMOUNT_KEY)) },
            cancelCallback = { _, _ -> component.onCancel() }
        )
    }

    companion object {
        private const val AMOUNT_KEY = "amount"
    }
}
