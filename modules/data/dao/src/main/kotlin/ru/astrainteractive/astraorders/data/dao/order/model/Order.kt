package ru.astrainteractive.astraorders.data.dao.order.model

import kotlin.time.Instant

data class Order(
    val id: OrderId,
    val customer: OrderCustomer,
    val item: ItemKey,
    val amount: Int,
    val reward: Money,
    val acceptedAmount: Int,
    val deliveredAmount: Int,
    val paid: Money,
    val status: OrderStatus,
    val createdAt: Instant,
    val expiresAt: Instant
) {
    init {
        require(amount > 0) { "An order must need at least one item: $amount" }
        require(acceptedAmount in 0..amount) { "Accepted $acceptedAmount items of $amount" }
        require(deliveredAmount in 0..acceptedAmount) { "Delivered $deliveredAmount items of $acceptedAmount accepted" }
        require(paid <= reward) { "Paid ${paid.cents} cents of ${reward.cents}" }
    }
}
