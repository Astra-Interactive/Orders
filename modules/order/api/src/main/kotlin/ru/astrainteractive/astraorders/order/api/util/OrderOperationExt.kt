package ru.astrainteractive.astraorders.order.api.util

import ru.astrainteractive.astraorders.data.dao.order.model.Money
import ru.astrainteractive.astraorders.data.dao.order.model.OrderOperation
import ru.astrainteractive.astraorders.order.api.model.OperationResolution

internal fun OrderOperation.computeMoneyDue(decision: OperationResolution.Decision): Money {
    val isPaidOnDecision = when (kind) {
        OrderOperation.Kind.PLACEMENT -> decision == OperationResolution.Decision.REVERT
        OrderOperation.Kind.DELIVERY, OrderOperation.Kind.REFUND -> decision == OperationResolution.Decision.COMPLETE
        OrderOperation.Kind.COLLECTION -> false
    }
    return if (isPaidOnDecision) money else Money.Zero
}

internal fun OrderOperation.hasItemsToReturn(): Boolean {
    return kind == OrderOperation.Kind.DELIVERY || kind == OrderOperation.Kind.COLLECTION
}
