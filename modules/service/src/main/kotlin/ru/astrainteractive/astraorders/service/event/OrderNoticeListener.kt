package ru.astrainteractive.astraorders.service.event

import ru.astrainteractive.astralibs.localization.component.LocalizableComponent
import ru.astrainteractive.astralibs.localization.component.PlaceholderReplacement
import ru.astrainteractive.astralibs.localization.component.replaceAll
import ru.astrainteractive.astralibs.server.bridge.PlatformServer
import ru.astrainteractive.astralibs.server.player.OnlineKPlayer
import ru.astrainteractive.astralibs.server.sendMessage
import ru.astrainteractive.astraorders.core.settings.model.PluginConfig
import ru.astrainteractive.astraorders.core.settings.model.PluginPermission
import ru.astrainteractive.astraorders.core.settings.model.PluginTranslation
import ru.astrainteractive.astraorders.data.dao.order.model.Order
import ru.astrainteractive.astraorders.data.dao.order.model.OrderCustomer
import ru.astrainteractive.astraorders.data.dao.order.model.OrderStatus
import ru.astrainteractive.astraorders.data.dao.order.util.toText
import ru.astrainteractive.astraorders.order.api.api.ItemCatalog
import ru.astrainteractive.astraorders.order.api.model.OrderEvent
import ru.astrainteractive.astraorders.order.api.usecase.NotifyCustomerUseCase
import ru.astrainteractive.astraorders.order.api.util.buildOrderReplacements
import ru.astrainteractive.astraorders.order.api.util.resolveItemName
import ru.astrainteractive.klibs.kstorage.api.CachedKrate
import ru.astrainteractive.klibs.kstorage.api.getValue
import ru.astrainteractive.klibs.mikro.core.util.tryCast

internal class OrderNoticeListener(
    private val platformServer: PlatformServer,
    private val itemCatalog: ItemCatalog,
    private val notifyCustomerUseCase: NotifyCustomerUseCase,
    configKrate: CachedKrate<PluginConfig>,
    translationKrate: CachedKrate<PluginTranslation>
) {
    private val config by configKrate
    private val translation by translationKrate

    private fun findOnlineCustomer(order: Order): OnlineKPlayer? {
        return order.customer.tryCast<OrderCustomer.Player>()
            ?.player
            ?.uuid
            ?.let(platformServer::findOnlinePlayer)
    }

    private fun fill(template: LocalizableComponent, order: Order): LocalizableComponent {
        val replacements = buildOrderReplacements(
            order = order,
            itemName = resolveItemName(order.item, itemCatalog.findItem(order.item)),
            translation = translation
        )
        return template.replaceAll(replacements)
    }

    private fun broadcast(order: Order) {
        if (!config.broadcast.isEnabled) return
        val customer = findOnlineCustomer(order)
        platformServer.getOnlinePlayers()
            .filter { player -> player.uuid != customer?.uuid && player.hasPermission(PluginPermission.Broadcast) }
            .sendMessage(fill(translation.notice.broadcast, order))
    }

    private fun tellExpired(event: OrderEvent.Closed) {
        if (event.order.status != OrderStatus.EXPIRED) return
        val refund = PlaceholderReplacement.plain("%money%", event.refund.toText())
        findOnlineCustomer(event.order)
            ?.sendMessage(fill(translation.notice.expired, event.order).replaceAll(refund))
    }

    suspend fun onEvent(event: OrderEvent) {
        when (event) {
            is OrderEvent.Placed -> broadcast(event.order)
            is OrderEvent.Delivered -> findOnlineCustomer(event.order)
                ?.let { customer -> notifyCustomerUseCase.invoke(customer) }

            is OrderEvent.Completed -> findOnlineCustomer(event.order)
                ?.sendMessage(fill(translation.notice.completed, event.order))

            is OrderEvent.Closed -> tellExpired(event)
        }
    }
}
