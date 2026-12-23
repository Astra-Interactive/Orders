package ru.astrainteractive.astraorders.gui.bukkit.util

import ru.astrainteractive.astraorders.core.settings.model.PluginTranslation
import ru.astrainteractive.astraorders.data.dao.order.model.OrderPageRequest
import ru.astrainteractive.astraorders.gui.bukkit.model.Options
import ru.astrainteractive.astraorders.order.api.model.CatalogItem

internal fun createCategoryOptions(
    translation: PluginTranslation,
    selected: CatalogItem.Category?
): Options<CatalogItem.Category?> {
    val categories = listOf(null) + CatalogItem.Category.entries
    val labels = categories.associateWith { category ->
        when (category) {
            null -> translation.category.all
            CatalogItem.Category.BLOCK -> translation.category.blocks
            CatalogItem.Category.FOOD -> translation.category.food
            CatalogItem.Category.EQUIPMENT -> translation.category.equipment
            CatalogItem.Category.MATERIAL -> translation.category.materials
        }
    }
    return Options(labels, selected)
}

internal fun createSortOptions(
    translation: PluginTranslation,
    selected: OrderPageRequest.Sort.Field
): Options<OrderPageRequest.Sort.Field> {
    val labels = OrderPageRequest.Sort.Field.entries.associateWith { field ->
        when (field) {
            OrderPageRequest.Sort.Field.CREATED_AT -> translation.sort.newest
            OrderPageRequest.Sort.Field.EXPIRES_AT -> translation.sort.ending
            OrderPageRequest.Sort.Field.REWARD -> translation.sort.reward
            OrderPageRequest.Sort.Field.PRICE_PER_ITEM -> translation.sort.pricePerItem
            OrderPageRequest.Sort.Field.DELIVERED -> translation.sort.delivered
        }
    }
    return Options(labels, selected)
}

internal fun createNameOptions(translation: PluginTranslation, isDescending: Boolean): Options<Boolean> {
    val labels = listOf(false, true).associateWith { isReversed ->
        if (isReversed) translation.sort.nameDescending else translation.sort.nameAscending
    }
    return Options(labels, isDescending)
}
