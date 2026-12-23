package ru.astrainteractive.astraorders.order.api.model

import ru.astrainteractive.astraorders.data.dao.order.model.ItemKey
import ru.astrainteractive.astraorders.data.dao.order.model.Money

data class OrderDraft(
    val item: ItemKey,
    val amount: Int,
    val reward: Money
)
