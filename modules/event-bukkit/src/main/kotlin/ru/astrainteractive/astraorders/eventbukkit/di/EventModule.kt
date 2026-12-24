package ru.astrainteractive.astraorders.eventbukkit.di

import org.bukkit.plugin.Plugin
import ru.astrainteractive.astralibs.lifecycle.Lifecycle
import ru.astrainteractive.astraorders.core.di.CoreModule
import ru.astrainteractive.astraorders.eventbukkit.event.CustomerJoinEvent
import ru.astrainteractive.astraorders.order.api.di.OrderModule

class EventModule(
    plugin: Plugin,
    coreModule: CoreModule,
    orderModule: OrderModule
) {
    private val customerJoinEvent = CustomerJoinEvent(
        plugin = plugin,
        mainScope = coreModule.mainScope,
        ioScope = coreModule.ioScope,
        platformServer = coreModule.platformServer,
        notifyCustomerUseCase = orderModule.notifyCustomerUseCase
    )

    val lifecycle: Lifecycle = Lifecycle.Lambda(
        onEnable = {
            customerJoinEvent.playerJoinEvent.start()
        },
        onDisable = {
            customerJoinEvent.playerJoinEvent.cancel()
        }
    )
}
