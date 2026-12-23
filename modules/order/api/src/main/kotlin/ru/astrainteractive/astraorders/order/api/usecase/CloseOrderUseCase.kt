package ru.astrainteractive.astraorders.order.api.usecase

import ru.astrainteractive.astraorders.data.dao.order.api.OrderRepository
import ru.astrainteractive.astraorders.data.dao.order.model.Money
import ru.astrainteractive.astraorders.data.dao.order.model.OrderCustomer
import ru.astrainteractive.astraorders.data.dao.order.model.OrderId
import ru.astrainteractive.astraorders.data.dao.order.model.OrderPlayer
import ru.astrainteractive.astraorders.data.dao.order.model.OrderStatus
import ru.astrainteractive.astraorders.data.dao.order.model.OrderStorageError
import ru.astrainteractive.astraorders.order.api.model.OrderRequestError

class CloseOrderUseCase internal constructor(
    private val orderRepository: OrderRepository,
    private val refundOrderUseCase: RefundOrderUseCase,
    private val expireServerOrderUseCase: ExpireServerOrderUseCase
) {
    suspend operator fun invoke(
        orderId: OrderId,
        closedStatus: OrderStatus,
        requester: OrderPlayer?
    ): Result<Money> {
        val order = orderRepository.findOrder(orderId)
            .getOrElse { t -> return Result.failure(t) }
            ?: return Result.failure(OrderStorageError.OrderNotActive())
        val customer = order.customer
        val isOwner = customer is OrderCustomer.Player && customer.player.uuid == requester?.uuid
        if (requester != null && !isOwner) return Result.failure(OrderRequestError.NotOwner())
        return when (customer) {
            is OrderCustomer.Player -> refundOrderUseCase.invoke(order, closedStatus)
            is OrderCustomer.Server -> expireServerOrderUseCase.invoke(order)
        }
    }
}
