package ru.astrainteractive.astraorders.integrationpapi.di

import ru.astrainteractive.astralibs.expansion.asLifecycle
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

    private val expansionLifecycleLazy = lazy {
        OrdersPlaceholderExpansion(completedOrderCounter).asLifecycle(coreModule.pluginStatusProvider)
    }

    val lifecycle: Lifecycle = Lifecycle.Lambda(
        onEnable = {
            if (!coreModule.pluginStatusProvider.isPluginEnabled(PLACEHOLDER_API_PLUGIN)) return@Lambda
            completedOrderCounter.onEnable()
            expansionLifecycleLazy.value.onEnable()
        },
        onReload = {
            if (!coreModule.pluginStatusProvider.isPluginEnabled(PLACEHOLDER_API_PLUGIN)) return@Lambda
            expansionLifecycleLazy.value.onReload()
        },
        onDisable = {
            if (expansionLifecycleLazy.isInitialized()) {
                expansionLifecycleLazy.value.onDisable()
            }
            completedOrderCounter.onDisable()
        }
    )

    companion object {
        private const val PLACEHOLDER_API_PLUGIN = "PlaceholderAPI"
    }
}
