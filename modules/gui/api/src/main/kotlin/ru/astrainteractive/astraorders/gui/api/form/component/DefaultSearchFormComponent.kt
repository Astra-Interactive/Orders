package ru.astrainteractive.astraorders.gui.api.form.component

internal class DefaultSearchFormComponent(
    search: String?,
    target: SearchFormComponent.Model.Target,
    private val onSubmittedCallback: SearchFormComponent.OnSubmittedCallback,
    private val onCancelledCallback: SearchFormComponent.OnCancelledCallback
) : SearchFormComponent {
    override val model = SearchFormComponent.Model(search = search.orEmpty(), target = target)

    override fun onSubmit(search: String) {
        onSubmittedCallback.invoke(search.trim().takeIf(String::isNotEmpty))
    }

    override fun onCancel() {
        onCancelledCallback.invoke()
    }
}
