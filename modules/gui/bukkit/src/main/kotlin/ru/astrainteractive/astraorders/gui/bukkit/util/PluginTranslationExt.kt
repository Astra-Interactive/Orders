package ru.astrainteractive.astraorders.gui.bukkit.util

import ru.astrainteractive.astraorders.core.settings.model.PluginTranslation
import ru.astrainteractive.astraorders.data.dao.order.model.OrderPageRequest
import ru.astrainteractive.astraorders.gui.bukkit.model.Options
import ru.astrainteractive.astraorders.order.api.model.CatalogItem

internal fun PluginTranslation.buildCategoryOptions(selected: CatalogItem.Category?): Options<CatalogItem.Category?> {
    val categories = listOf(null) + CatalogItem.Category.entries
    val labels = categories.associateWith { category ->
        when (category) {
            null -> this.category.all
            CatalogItem.Category.BLOCK -> this.category.blocks
            CatalogItem.Category.FOOD -> this.category.food
            CatalogItem.Category.EQUIPMENT -> this.category.equipment
            CatalogItem.Category.MATERIAL -> this.category.materials
        }
    }
    return Options(labels, selected)
}

internal fun PluginTranslation.buildSortOptions(
    selected: OrderPageRequest.Sort.Field
): Options<OrderPageRequest.Sort.Field> {
    val labels = OrderPageRequest.Sort.Field.entries.associateWith { field ->
        when (field) {
            OrderPageRequest.Sort.Field.CREATED_AT -> sort.newest
            OrderPageRequest.Sort.Field.EXPIRES_AT -> sort.ending
            OrderPageRequest.Sort.Field.REWARD -> sort.reward
            OrderPageRequest.Sort.Field.PRICE_PER_ITEM -> sort.pricePerItem
            OrderPageRequest.Sort.Field.DELIVERED -> sort.delivered
        }
    }
    return Options(labels, selected)
}

internal fun PluginTranslation.buildNameOptions(isDescending: Boolean): Options<Boolean> {
    val labels = listOf(false, true).associateWith { isReversed ->
        if (isReversed) sort.nameDescending else sort.nameAscending
    }
    return Options(labels, isDescending)
}
