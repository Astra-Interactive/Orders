package ru.astrainteractive.astraorders.data.dao.order.di

import ru.astrainteractive.astraorders.data.dao.order.api.DisputedOperationRepository
import ru.astrainteractive.astraorders.data.dao.order.api.OrderDeliveryRepository
import ru.astrainteractive.astraorders.data.dao.order.api.OrderOperationRepository
import ru.astrainteractive.astraorders.data.dao.order.api.OrderRepository
import ru.astrainteractive.astraorders.data.dao.order.api.StoredItemRepository

interface OrderDataModule {
    val orderRepository: OrderRepository
    val orderOperationRepository: OrderOperationRepository
    val disputedOperationRepository: DisputedOperationRepository
    val storedItemRepository: StoredItemRepository
    val orderDeliveryRepository: OrderDeliveryRepository
}
