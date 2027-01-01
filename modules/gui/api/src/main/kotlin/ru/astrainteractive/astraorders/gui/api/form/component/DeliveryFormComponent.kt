package ru.astrainteractive.astraorders.gui.api.form.component

interface DeliveryFormComponent {
    fun onSubmit(amount: String)

    fun onCancel()

    fun interface OnFinishedCallback {
        operator fun invoke()
    }

    fun interface OnRejectedCallback {
        operator fun invoke()
    }

    fun interface OnCancelledCallback {
        operator fun invoke()
    }
}
