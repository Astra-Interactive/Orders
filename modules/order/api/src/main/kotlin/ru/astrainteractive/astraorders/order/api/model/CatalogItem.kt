package ru.astrainteractive.astraorders.order.api.model

import ru.astrainteractive.astraorders.data.dao.order.model.ItemKey

data class CatalogItem(
    val key: ItemKey,
    val englishName: String,
    val translationKey: String,
    val maxStackSize: Int,
    val category: Category
) {
    enum class Category {
        BLOCK,
        FOOD,
        EQUIPMENT,
        MATERIAL
    }
}
