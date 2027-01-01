package ru.astrainteractive.astraorders.gui.bukkit.form.gui

import io.papermc.paper.dialog.Dialog
import ru.astrainteractive.astraorders.gui.api.form.component.SearchFormComponent
import ru.astrainteractive.astraorders.gui.bukkit.context.api.MenuContext
import ru.astrainteractive.astraorders.gui.bukkit.form.model.FormText
import ru.astrainteractive.astraorders.gui.bukkit.form.util.buildDialog
import ru.astrainteractive.astraorders.gui.bukkit.form.util.buildTextInput
import ru.astrainteractive.astraorders.gui.bukkit.form.util.readText

internal class SearchFormDialog(
    private val context: MenuContext,
    private val component: SearchFormComponent
) {
    fun buildDialog(): Dialog {
        val form = context.translation.form
        val label = when (component.model.target) {
            SearchFormComponent.Model.Target.ORDERS -> form.searchLabel
            SearchFormComponent.Model.Target.ITEMS -> form.searchItemLabel
        }
        val text = FormText(
            title = context.render(form.searchTitle),
            body = emptyList(),
            submit = context.render(form.submit),
            cancel = context.render(form.cancel)
        )
        return text.buildDialog(
            inputs = listOf(
                buildTextInput(
                    key = SEARCH_KEY,
                    label = context.render(label),
                    initial = component.model.search
                )
            ),
            submitCallback = { response, _ -> component.onSubmit(response.readText(SEARCH_KEY)) },
            cancelCallback = { _, _ -> component.onCancel() }
        )
    }

    companion object {
        private const val SEARCH_KEY = "search"
    }
}
