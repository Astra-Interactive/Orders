package ru.astrainteractive.astraorders.order.api.util

import net.kyori.adventure.text.Component
import ru.astrainteractive.astralibs.localization.component.LocalizableComponent
import ru.astrainteractive.astralibs.localization.component.PlaceholderReplacement
import ru.astrainteractive.astralibs.localization.component.asLocalizableComponent
import ru.astrainteractive.astraorders.core.settings.model.PluginTranslation
import ru.astrainteractive.astraorders.data.dao.order.model.Order
import ru.astrainteractive.astraorders.data.dao.order.model.OrderCustomer
import ru.astrainteractive.astraorders.data.dao.order.util.toText

fun resolveCustomerName(customer: OrderCustomer, translation: PluginTranslation): LocalizableComponent {
    return when (customer) {
        is OrderCustomer.Player -> Component.text(customer.player.name).asLocalizableComponent()
        is OrderCustomer.Server -> translation.orderInfo.server
    }
}

fun buildOrderReplacements(
    order: Order,
    itemName: LocalizableComponent,
    translation: PluginTranslation
): List<PlaceholderReplacement> {
    return listOf(
        PlaceholderReplacement.plain("%order_id%", "${order.id.value}"),
        PlaceholderReplacement("%item%", itemName),
        PlaceholderReplacement.plain("%amount%", "${order.amount}"),
        PlaceholderReplacement.plain("%reward%", order.reward.toText()),
        PlaceholderReplacement("%customer%", resolveCustomerName(order.customer, translation))
    )
}
