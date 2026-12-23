package ru.astrainteractive.astraorders.data.dao.order.model

import kotlin.time.Duration

sealed class OrderStorageError(message: String, cause: Throwable? = null) : Exception(message, cause) {
    class QueryFailed(cause: Throwable) : OrderStorageError("An order database query failed", cause)
    class OrderNotActive : OrderStorageError("The order is not active")
    class OrderFull : OrderStorageError("The order needs no more items")
    class OwnOrder : OrderStorageError("A customer can not deliver to their own order")
    class OrderBusy : OrderStorageError("The order has an operation in progress")
    class TooManyOrders(val limit: Int) : OrderStorageError("The customer already has $limit active orders")
    class CooldownActive(val left: Duration) : OrderStorageError("The next order can be placed in $left")
    class ServerPayoutLimitReached(val limit: Money) : OrderStorageError("Server orders pay no more this week")
    class NotEnoughStored : OrderStorageError("The storage holds fewer items")
    class OperationClosed : OrderStorageError("The operation is already closed")
}
