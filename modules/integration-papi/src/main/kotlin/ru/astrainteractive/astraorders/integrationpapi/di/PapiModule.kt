package ru.astrainteractive.astraorders.integrationpapi.di

import org.bukkit.Bukkit
import ru.astrainteractive.astralibs.lifecycle.Lifecycle
import ru.astrainteractive.astraorders.core.di.CoreModule
import ru.astrainteractive.astraorders.data.dao.order.di.OrderDataModule
import ru.astrainteractive.astraorders.integrationpapi.expansion.OrdersPlaceholderExpansion
import ru.astrainteractive.astraorders.integrationpapi.service.CompletedOrderCounter
import ru.astrainteractive.astraorders.order.api.di.OrderModule

class PapiModule(
    coreModule: CoreModule,
    orderModule: OrderModule,
    dataModule: OrderDataModule
) {
    private val completedOrderCounter = CompletedOrderCounter(
        orderRepository = dataModule.orderRepository,
        orderEventPublisher = orderModule.orderEventPublisher,
        ioScope = coreModule.ioScope,
        clock = coreModule.clock
    )

    val lifecycle: Lifecycle = Lifecycle.Lambda(
        onEnable = {
            if (!Bukkit.getPluginManager().isPluginEnabled("PlaceholderAPI")) return@Lambda
            OrdersPlaceholderExpansion(completedOrderCounter).register()
            completedOrderCounter.onEnable()
        },
        onDisable = {
            completedOrderCounter.onDisable()
        }
    )
}
