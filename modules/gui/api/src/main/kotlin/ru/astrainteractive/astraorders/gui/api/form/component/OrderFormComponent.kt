package ru.astrainteractive.astraorders.gui.api.form.component

import ru.astrainteractive.astraorders.data.dao.order.model.ItemKey

interface OrderFormComponent {
    val model: Model

    fun onSubmit(amount: String, reward: String)

    fun onCancel()

    data class Model(
        val item: ItemKey,
        val amount: String,
        val reward: String
    )

    fun interface OnPlacedCallback {
        operator fun invoke()
    }

    fun interface OnRejectedCallback {
        operator fun invoke(amount: String, reward: String)
    }

    fun interface OnCancelledCallback {
        operator fun invoke()
    }
}
