package ru.astrainteractive.astraorders.service.event

import ru.astrainteractive.astraorders.core.settings.model.PluginConfig
import ru.astrainteractive.astraorders.data.dao.order.api.OrderDeliveryRepository
import ru.astrainteractive.astraorders.data.dao.order.model.Order
import ru.astrainteractive.astraorders.data.dao.order.model.OrderCustomer
import ru.astrainteractive.astraorders.order.api.api.ServerConsole
import ru.astrainteractive.astraorders.order.api.model.OrderEvent
import ru.astrainteractive.klibs.kstorage.api.CachedKrate
import ru.astrainteractive.klibs.kstorage.api.getValue
import ru.astrainteractive.klibs.mikro.core.logging.JUtiltLogger
import ru.astrainteractive.klibs.mikro.core.logging.Logger

internal class OrderCompletionListener(
    private val orderDeliveryRepository: OrderDeliveryRepository,
    private val serverConsole: ServerConsole,
    configKrate: CachedKrate<PluginConfig>
) : Logger by JUtiltLogger("AstraOrders-OrderCompletionListener").withoutParentHandlers() {
    private val config by configKrate

    private fun fill(command: String, order: Order): String {
        val customerName = when (val customer = order.customer) {
            is OrderCustomer.Player -> customer.player.name
            is OrderCustomer.Server -> customer.key.value
        }
        return command
            .replace("%order_id%", "${order.id.value}")
            .replace("%customer%", customerName)
            .replace("%item%", order.item.value)
            .replace("%amount%", "${order.amount}")
    }

    private suspend fun runCommands(order: Order) {
        val completion = config.completion
        if (completion.commands.isEmpty()) return
        if (order.customer is OrderCustomer.Server && !completion.isServerOrderIncluded) return
        val performers = orderDeliveryRepository.loadPerformers(order.id)
            .onFailure { t -> error(t) { "#runCommands could not load performers of ${order.id.value}" } }
            .getOrElse { _ -> return }
        val commands = completion.commands
            .map { command -> fill(command, order) }
            .flatMap { command ->
                if (PERFORMER !in command) return@flatMap listOf(command)
                performers.map { performer -> command.replace(PERFORMER, performer.name) }
            }
        serverConsole.execute(commands)
    }

    suspend fun onEvent(event: OrderEvent) {
        if (event is OrderEvent.Completed) runCommands(event.order)
    }

    companion object {
        private const val PERFORMER = "%performer%"
    }
}
