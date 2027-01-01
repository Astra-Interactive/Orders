package ru.astrainteractive.astraorders.gui.api.form.component

interface SearchFormComponent {
    val model: Model

    fun onSubmit(search: String)

    fun onCancel()

    data class Model(
        val search: String,
        val target: Target
    ) {
        enum class Target {
            ORDERS,
            ITEMS
        }
    }

    fun interface OnSubmittedCallback {
        operator fun invoke(search: String?)
    }

    fun interface OnCancelledCallback {
        operator fun invoke()
    }
}
