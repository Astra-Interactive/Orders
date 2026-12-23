package ru.astrainteractive.astraorders.order.api.model

import ru.astrainteractive.astraorders.data.dao.order.model.Money
import ru.astrainteractive.astraorders.data.dao.order.model.OperationId

sealed class OrderRequestError(message: String, cause: Throwable? = null) : Exception(message, cause) {
    class ItemNotAllowed : OrderRequestError("The item can not be ordered")
    class AmountOutOfRange(val min: Int, val max: Int) : OrderRequestError("The amount is not in $min..$max")
    class RewardOutOfRange(val min: Money, val max: Money) : OrderRequestError("The reward is out of range")
    class EconomyUnavailable : OrderRequestError("No economy provider is found")
    class EconomyFailed(cause: Throwable) : OrderRequestError("The economy provider failed", cause)
    class InventoryFailed(cause: Throwable) : OrderRequestError("The inventory could not be changed", cause)
    class NotEnoughMoney(val money: Money) : OrderRequestError("The player does not have ${money.cents} cents")
    class NotEnoughItems : OrderRequestError("The player does not have the items")
    class NotOwner : OrderRequestError("The order belongs to another player")
    class PayoutFailed : OrderRequestError("The economy refused to pay, the items are in the storage")
    class OperationDisputed(val id: OperationId, cause: Throwable?) :
        OrderRequestError("Operation ${id.value} is interrupted and needs an administrator", cause)
}
