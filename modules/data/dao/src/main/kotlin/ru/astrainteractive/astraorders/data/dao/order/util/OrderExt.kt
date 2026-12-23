package ru.astrainteractive.astraorders.data.dao.order.util

import ru.astrainteractive.astraorders.data.dao.order.model.Money
import ru.astrainteractive.astraorders.data.dao.order.model.Order
import ru.astrainteractive.astraorders.data.dao.order.model.OrderCustomer
import ru.astrainteractive.astraorders.data.dao.order.model.OrderOperation
import ru.astrainteractive.astraorders.data.dao.order.model.OrderStatus
import java.util.UUID
import kotlin.time.Instant

fun Order.computeRemainingAmount(): Int = amount - acceptedAmount

fun Order.computeRefund(): Money = Money(reward.cents - paid.cents)

fun Order.isOpenAt(now: Instant): Boolean = status == OrderStatus.ACTIVE && now < expiresAt

fun Order.isBusy(): Boolean = acceptedAmount != deliveredAmount

fun Order.computePayout(deliveredAmount: Int): Money {
    val acceptedTotal = acceptedAmount.plus(deliveredAmount).toLong()
    val doubledShare = 2 * reward.cents * acceptedTotal + amount
    val payableTotal = doubledShare / (2L * amount)
    return payableTotal.minus(paid.cents)
        .coerceAtLeast(0)
        .let(::Money)
}

fun Order.computeAffordableAmount(wantedAmount: Int, payoutLimit: Money): Int {
    return wantedAmount.coerceAtMost(computeRemainingAmount())
        .downTo(1)
        .firstOrNull { itemAmount -> computePayout(itemAmount) <= payoutLimit }
        ?: 0
}

fun Order.acceptDelivery(itemAmount: Int, payout: Money): Order {
    return copy(
        acceptedAmount = acceptedAmount + itemAmount,
        paid = Money(paid.cents + payout.cents)
    )
}

fun Order.isOwnedBy(player: UUID): Boolean = customer is OrderCustomer.Player && customer.player.uuid == player

fun Order.finish(operation: OrderOperation): Order {
    return when (operation.kind) {
        OrderOperation.Kind.PLACEMENT -> copy(status = OrderStatus.ACTIVE)
        OrderOperation.Kind.DELIVERY -> {
            val deliveredTotal = deliveredAmount + operation.itemAmount
            copy(
                deliveredAmount = deliveredTotal,
                status = if (deliveredTotal == amount) OrderStatus.COMPLETED else status
            )
        }

        OrderOperation.Kind.REFUND, OrderOperation.Kind.COLLECTION -> this
    }
}

fun Order.revert(operation: OrderOperation): Order {
    return when (operation.kind) {
        OrderOperation.Kind.PLACEMENT -> copy(status = OrderStatus.REJECTED)
        OrderOperation.Kind.DELIVERY -> copy(
            acceptedAmount = acceptedAmount - operation.itemAmount,
            paid = Money(paid.cents - operation.money.cents)
        )

        OrderOperation.Kind.REFUND -> copy(status = OrderStatus.ACTIVE)
        OrderOperation.Kind.COLLECTION -> this
    }
}
