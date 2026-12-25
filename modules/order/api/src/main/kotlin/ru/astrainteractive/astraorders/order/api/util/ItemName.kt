package ru.astrainteractive.astraorders.order.api.util

import net.kyori.adventure.text.Component
import ru.astrainteractive.astralibs.localization.component.LocalizableComponent
import ru.astrainteractive.astralibs.localization.component.asLocalizableComponent
import ru.astrainteractive.astraorders.data.dao.order.model.ItemKey
import ru.astrainteractive.astraorders.order.api.model.CatalogItem

fun resolveItemName(key: ItemKey, item: CatalogItem?): LocalizableComponent {
    if (item == null) return Component.text(key.value).asLocalizableComponent()
    return Component.translatable(item.translationKey, item.englishName).asLocalizableComponent()
}
