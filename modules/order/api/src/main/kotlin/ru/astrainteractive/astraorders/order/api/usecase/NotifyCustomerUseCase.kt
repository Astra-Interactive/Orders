package ru.astrainteractive.astraorders.order.api.usecase

import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import ru.astrainteractive.astralibs.localization.component.LocalizableComponent
import ru.astrainteractive.astralibs.localization.component.PlaceholderReplacement
import ru.astrainteractive.astralibs.localization.component.replaceAll
import ru.astrainteractive.astralibs.server.player.OnlineKPlayer
import ru.astrainteractive.astraorders.core.settings.model.PluginTranslation
import ru.astrainteractive.astraorders.data.dao.order.api.OrderDeliveryRepository
import ru.astrainteractive.astraorders.data.dao.order.model.ItemKey
import ru.astrainteractive.astraorders.data.dao.order.model.OrderDelivery
import ru.astrainteractive.astraorders.order.api.api.ItemCatalog
import ru.astrainteractive.astraorders.order.api.util.toDisplayName
import ru.astrainteractive.klibs.kstorage.api.CachedKrate
import ru.astrainteractive.klibs.kstorage.api.getValue
import ru.astrainteractive.klibs.mikro.core.logging.JUtiltLogger
import ru.astrainteractive.klibs.mikro.core.logging.Logger

class NotifyCustomerUseCase internal constructor(
    private val orderDeliveryRepository: OrderDeliveryRepository,
    private val itemCatalog: ItemCatalog,
    translationKrate: CachedKrate<PluginTranslation>
) : Logger by JUtiltLogger("AstraOrders-NotifyCustomerUseCase").withoutParentHandlers() {
    private val translation by translationKrate
    private val mutex = Mutex()

    private fun toLine(item: ItemKey, deliveries: List<OrderDelivery>): LocalizableComponent {
        val amount = deliveries.sumOf(OrderDelivery::amount)
        val performers = deliveries.map { delivery -> delivery.performer.name }.distinct()
        return translation.notice.broughtLine.replaceAll(
            PlaceholderReplacement("%item%", itemCatalog.toDisplayName(item)),
            PlaceholderReplacement.plain("%amount%", "$amount"),
            PlaceholderReplacement.plain("%performers%", performers.joinToString())
        )
    }

    suspend operator fun invoke(customer: OnlineKPlayer) {
        mutex.withLock {
            val deliveries = orderDeliveryRepository.loadUnseenDeliveries(customer.uuid)
                .onFailure { t -> error(t) { "#invoke could not load deliveries of ${customer.name}" } }
                .getOrDefault(emptyList())
            if (deliveries.isEmpty()) return
            customer.sendMessage(translation.notice.broughtTitle)
            deliveries.groupBy(OrderDelivery::item)
                .map { entry -> toLine(entry.key, entry.value) }
                .forEach(customer::sendMessage)
            orderDeliveryRepository.markSeen(deliveries.map(OrderDelivery::id))
                .onFailure { t -> error(t) { "#invoke could not mark deliveries of ${customer.name}" } }
        }
    }
}
