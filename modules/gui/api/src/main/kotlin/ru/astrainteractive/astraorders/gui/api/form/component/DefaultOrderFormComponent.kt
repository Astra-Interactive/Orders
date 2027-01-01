package ru.astrainteractive.astraorders.gui.api.form.component

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch
import ru.astrainteractive.astralibs.server.player.OnlineKPlayer
import ru.astrainteractive.astraorders.data.dao.order.util.toMoneyOrNull
import ru.astrainteractive.astraorders.gui.api.action.component.PlayerActionComponent
import ru.astrainteractive.astraorders.order.api.model.OrderDraft

internal class DefaultOrderFormComponent(
    override val model: OrderFormComponent.Model,
    private val player: OnlineKPlayer,
    private val playerActionComponent: PlayerActionComponent,
    private val ioScope: CoroutineScope,
    private val onPlacedCallback: OrderFormComponent.OnPlacedCallback,
    private val onRejectedCallback: OrderFormComponent.OnRejectedCallback,
    private val onCancelledCallback: OrderFormComponent.OnCancelledCallback
) : OrderFormComponent {
    private suspend fun submit(amount: String, reward: String) {
        val itemAmount = amount.trim().toIntOrNull()
        val money = reward.toMoneyOrNull()
        if (itemAmount == null || money == null) {
            playerActionComponent.notifyInvalidNumber(player)
            onRejectedCallback.invoke(amount, reward)
            return
        }
        val draft = OrderDraft(
            item = model.item,
            amount = itemAmount,
            reward = money
        )
        val isPlaced = playerActionComponent.place(player, draft)
        if (isPlaced) onPlacedCallback.invoke() else onRejectedCallback.invoke(amount, reward)
    }

    override fun onSubmit(amount: String, reward: String) {
        ioScope.launch { submit(amount, reward) }
    }

    override fun onCancel() {
        onCancelledCallback.invoke()
    }
}
