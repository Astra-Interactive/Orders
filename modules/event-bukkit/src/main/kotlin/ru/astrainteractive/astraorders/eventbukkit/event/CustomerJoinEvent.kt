package ru.astrainteractive.astraorders.eventbukkit.event

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.filterIsInstance
import kotlinx.coroutines.launch
import org.bukkit.event.player.PlayerJoinEvent
import org.bukkit.plugin.Plugin
import ru.astrainteractive.astralibs.event.flowEvent
import ru.astrainteractive.astralibs.server.bridge.PlatformServer
import ru.astrainteractive.astraorders.order.api.usecase.NotifyCustomerUseCase
import java.util.UUID
import kotlin.time.Duration.Companion.seconds

internal class CustomerJoinEvent(
    plugin: Plugin,
    mainScope: CoroutineScope,
    ioScope: CoroutineScope,
    private val platformServer: PlatformServer,
    private val notifyCustomerUseCase: NotifyCustomerUseCase
) {
    val playerJoinEvent: Job = mainScope.launch(start = CoroutineStart.LAZY) {
        flowEvent<PlayerJoinEvent>(plugin = plugin)
            .filterIsInstance<PlayerJoinEvent>()
            .collect { event -> ioScope.launch { notifyCustomer(event.player.uniqueId) } }
    }

    private suspend fun notifyCustomer(customerUuid: UUID) {
        delay(NOTICE_DELAY)
        val customer = platformServer.findOnlinePlayer(customerUuid) ?: return
        notifyCustomerUseCase.invoke(customer)
    }

    companion object {
        private val NOTICE_DELAY = 3.seconds
    }
}
