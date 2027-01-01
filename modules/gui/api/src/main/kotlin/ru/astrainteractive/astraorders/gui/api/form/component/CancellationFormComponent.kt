package ru.astrainteractive.astraorders.gui.api.form.component

interface CancellationFormComponent {
    fun onConfirm()

    fun onDecline()

    fun interface OnOrderCancelledCallback {
        operator fun invoke()
    }

    fun interface OnRejectedCallback {
        operator fun invoke()
    }

    fun interface OnDeclinedCallback {
        operator fun invoke()
    }
}
