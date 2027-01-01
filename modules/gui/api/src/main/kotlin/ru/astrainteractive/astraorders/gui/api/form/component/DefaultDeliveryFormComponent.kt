package ru.astrainteractive.astraorders.gui.api.form.component

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch
import ru.astrainteractive.astralibs.server.player.OnlineKPlayer
import ru.astrainteractive.astraorders.data.dao.order.model.OrderId
import ru.astrainteractive.astraorders.gui.api.action.component.PlayerActionComponent

internal class DefaultDeliveryFormComponent(
    private val player: OnlineKPlayer,
    private val orderId: OrderId,
    private val playerActionComponent: PlayerActionComponent,
    private val ioScope: CoroutineScope,
    private val onFinishedCallback: DeliveryFormComponent.OnFinishedCallback,
    private val onRejectedCallback: DeliveryFormComponent.OnRejectedCallback,
    private val onCancelledCallback: DeliveryFormComponent.OnCancelledCallback
) : DeliveryFormComponent {
    private suspend fun submit(amount: String) {
        val itemAmount = amount.trim().toIntOrNull()
        if (itemAmount == null) {
            playerActionComponent.notifyInvalidNumber(player)
            onRejectedCallback.invoke()
            return
        }
        playerActionComponent.deliver(
            player = player,
            orderId = orderId,
            amount = itemAmount
        )
        onFinishedCallback.invoke()
    }

    override fun onSubmit(amount: String) {
        ioScope.launch { submit(amount) }
    }

    override fun onCancel() {
        onCancelledCallback.invoke()
    }
}
