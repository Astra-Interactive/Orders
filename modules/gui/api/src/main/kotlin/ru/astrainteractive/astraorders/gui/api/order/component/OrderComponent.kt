package ru.astrainteractive.astraorders.gui.api.order.component

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.StateFlow
import ru.astrainteractive.astraorders.data.dao.order.model.Order

interface OrderComponent : CoroutineScope {
    val model: StateFlow<Model?>

    fun onDelivered(amount: Int)

    data class Model(
        val order: Order,
        val ownedAmount: Int,
        val isOwner: Boolean
    )
}
