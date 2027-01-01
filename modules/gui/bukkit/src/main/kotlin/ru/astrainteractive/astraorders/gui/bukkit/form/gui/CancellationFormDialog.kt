package ru.astrainteractive.astraorders.gui.bukkit.form.gui

import io.papermc.paper.dialog.Dialog
import ru.astrainteractive.astraorders.gui.api.form.component.CancellationFormComponent
import ru.astrainteractive.astraorders.gui.bukkit.context.api.MenuContext
import ru.astrainteractive.astraorders.gui.bukkit.form.model.FormText
import ru.astrainteractive.astraorders.gui.bukkit.form.util.buildDialog

internal class CancellationFormDialog(
    private val context: MenuContext,
    private val component: CancellationFormComponent
) {
    fun buildDialog(): Dialog {
        val info = context.translation.orderInfo
        val text = FormText(
            title = context.render(context.translation.menu.cancelTitle),
            body = emptyList(),
            submit = context.render(info.confirm),
            cancel = context.render(info.decline)
        )
        return text.buildDialog(
            inputs = emptyList(),
            submitCallback = { _, _ -> component.onConfirm() },
            cancelCallback = { _, _ -> component.onDecline() }
        )
    }
}
