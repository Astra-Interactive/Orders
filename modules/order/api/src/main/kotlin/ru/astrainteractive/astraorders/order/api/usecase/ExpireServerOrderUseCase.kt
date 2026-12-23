package ru.astrainteractive.astraorders.order.api.usecase

import ru.astrainteractive.astraorders.data.dao.order.api.OrderRepository
import ru.astrainteractive.astraorders.data.dao.order.model.Money
import ru.astrainteractive.astraorders.data.dao.order.model.Order
import ru.astrainteractive.astraorders.order.api.api.OrderEventPublisher
import ru.astrainteractive.astraorders.order.api.model.OrderEvent

internal class ExpireServerOrderUseCase(
    private val orderRepository: OrderRepository,
    private val orderEventPublisher: OrderEventPublisher
) {
    suspend operator fun invoke(order: Order): Result<Money> {
        val closedOrder = orderRepository.expireServerOrder(order.id)
            .getOrElse { t -> return Result.failure(t) }
        orderEventPublisher.publish(listOf(OrderEvent.Closed(closedOrder, Money.Zero)))
        return Result.success(Money.Zero)
    }
}
