package ru.astrainteractive.astraorders.eventbukkit.di

import org.bukkit.plugin.Plugin
import ru.astrainteractive.astralibs.lifecycle.Lifecycle
import ru.astrainteractive.astraorders.core.di.CoreModule
import ru.astrainteractive.astraorders.eventbukkit.event.CustomerJoinListener
import ru.astrainteractive.astraorders.order.api.di.OrderModule

class EventModule(
    plugin: Plugin,
    coreModule: CoreModule,
    orderModule: OrderModule
) {
    private val customerJoinListener = CustomerJoinListener(
        platformServer = coreModule.platformServer,
        notifyCustomerUseCase = orderModule.notifyCustomerUseCase,
        ioScope = coreModule.ioScope
    )

    val lifecycle: Lifecycle = Lifecycle.Lambda(
        onEnable = {
            customerJoinListener.onEnable(plugin)
        },
        onDisable = {
            customerJoinListener.onDisable()
        }
    )
}
