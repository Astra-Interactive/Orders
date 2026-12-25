package ru.astrainteractive.astraorders.data.dao.order.util

import ru.astrainteractive.astraorders.data.dao.order.model.Money
import ru.astrainteractive.astraorders.data.dao.order.model.Order

fun computeAffordableAmount(order: Order, wantedAmount: Int, payoutLimit: Money): Int {
    return wantedAmount.coerceAtMost(order.computeRemainingAmount())
        .downTo(1)
        .firstOrNull { itemAmount -> order.computePayout(itemAmount) <= payoutLimit }
        ?: 0
}
