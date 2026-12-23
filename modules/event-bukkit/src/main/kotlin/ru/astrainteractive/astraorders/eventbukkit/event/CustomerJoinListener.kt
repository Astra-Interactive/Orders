package ru.astrainteractive.astraorders.eventbukkit.event

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import org.bukkit.event.EventHandler
import org.bukkit.event.player.PlayerJoinEvent
import ru.astrainteractive.astralibs.event.EventListener
import ru.astrainteractive.astralibs.server.bridge.PlatformServer
import ru.astrainteractive.astraorders.order.api.usecase.NotifyCustomerUseCase
import kotlin.time.Duration.Companion.seconds

internal class CustomerJoinListener(
    private val platformServer: PlatformServer,
    private val notifyCustomerUseCase: NotifyCustomerUseCase,
    private val ioScope: CoroutineScope
) : EventListener {
    @EventHandler
    fun onPlayerJoin(e: PlayerJoinEvent) {
        val customerUuid = e.player.uniqueId
        ioScope.launch {
            delay(NOTICE_DELAY)
            val customer = platformServer.findOnlinePlayer(customerUuid) ?: return@launch
            notifyCustomerUseCase.invoke(customer)
        }
    }

    companion object {
        private val NOTICE_DELAY = 3.seconds
    }
}
