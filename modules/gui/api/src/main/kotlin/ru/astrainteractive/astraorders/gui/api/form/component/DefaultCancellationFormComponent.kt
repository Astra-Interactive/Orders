package ru.astrainteractive.astraorders.gui.api.form.component

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch
import ru.astrainteractive.astralibs.server.player.OnlineKPlayer
import ru.astrainteractive.astraorders.data.dao.order.model.OrderId
import ru.astrainteractive.astraorders.gui.api.action.component.PlayerActionComponent

internal class DefaultCancellationFormComponent(
    private val player: OnlineKPlayer,
    private val orderId: OrderId,
    private val playerActionComponent: PlayerActionComponent,
    private val ioScope: CoroutineScope,
    private val onOrderCancelledCallback: CancellationFormComponent.OnOrderCancelledCallback,
    private val onRejectedCallback: CancellationFormComponent.OnRejectedCallback,
    private val onDeclinedCallback: CancellationFormComponent.OnDeclinedCallback
) : CancellationFormComponent {
    override fun onConfirm() {
        ioScope.launch {
            val isCancelled = playerActionComponent.cancel(player, orderId)
            if (isCancelled) onOrderCancelledCallback.invoke() else onRejectedCallback.invoke()
        }
    }

    override fun onDecline() {
        onDeclinedCallback.invoke()
    }
}
