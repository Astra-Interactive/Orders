package ru.astrainteractive.astraorders.data.dao.order.model

data class OperationOutcome(
    val operation: OrderOperation,
    val order: Order?
)
