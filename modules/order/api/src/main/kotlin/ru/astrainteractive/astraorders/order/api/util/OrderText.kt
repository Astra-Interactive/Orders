package ru.astrainteractive.astraorders.order.api.util

import net.kyori.adventure.text.Component
import ru.astrainteractive.astralibs.localization.component.LocalizableComponent
import ru.astrainteractive.astralibs.localization.component.PlaceholderReplacement
import ru.astrainteractive.astralibs.localization.component.asLocalizableComponent
import ru.astrainteractive.astraorders.core.settings.model.PluginTranslation
import ru.astrainteractive.astraorders.data.dao.order.model.Order
import ru.astrainteractive.astraorders.data.dao.order.model.OrderCustomer
import ru.astrainteractive.astraorders.data.dao.order.util.toText
import ru.astrainteractive.astraorders.order.api.api.ItemCatalog

fun OrderCustomer.toDisplayName(translation: PluginTranslation): LocalizableComponent {
    return when (this) {
        is OrderCustomer.Player -> Component.text(player.name).asLocalizableComponent()
        is OrderCustomer.Server -> translation.orderInfo.server
    }
}

fun createOrderReplacements(
    order: Order,
    itemCatalog: ItemCatalog,
    translation: PluginTranslation
): List<PlaceholderReplacement> {
    return listOf(
        PlaceholderReplacement.plain("%order_id%", "${order.id.value}"),
        PlaceholderReplacement("%item%", itemCatalog.toDisplayName(order.item)),
        PlaceholderReplacement.plain("%amount%", "${order.amount}"),
        PlaceholderReplacement.plain("%reward%", order.reward.toText()),
        PlaceholderReplacement("%customer%", order.customer.toDisplayName(translation))
    )
}
