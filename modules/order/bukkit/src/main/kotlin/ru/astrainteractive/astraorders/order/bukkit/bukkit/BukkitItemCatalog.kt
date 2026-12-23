package ru.astrainteractive.astraorders.order.bukkit.bukkit

import org.bukkit.Material
import org.bukkit.Registry
import ru.astrainteractive.astraorders.data.dao.order.model.ItemKey
import ru.astrainteractive.astraorders.order.api.api.ItemCatalog
import ru.astrainteractive.astraorders.order.api.model.CatalogItem

internal class BukkitItemCatalog : ItemCatalog {
    private val items: List<CatalogItem> by lazy {
        Registry.MATERIAL
            .filter { material -> material.isItem && !material.isAir }
            .map(::createItem)
            .sortedBy(CatalogItem::englishName)
    }

    private val itemByKey: Map<ItemKey, CatalogItem> by lazy { items.associateBy(CatalogItem::key) }

    private fun createItem(material: Material): CatalogItem {
        return CatalogItem(
            key = ItemKey(material.key.toString()),
            englishName = material.key.key
                .split('_')
                .joinToString(separator = " ") { word -> word.replaceFirstChar(Char::uppercase) },
            translationKey = material.translationKey(),
            maxStackSize = material.maxStackSize,
            category = when {
                material.isEdible -> CatalogItem.Category.FOOD
                material.maxDurability > 0 -> CatalogItem.Category.EQUIPMENT
                material.isBlock -> CatalogItem.Category.BLOCK
                else -> CatalogItem.Category.MATERIAL
            }
        )
    }

    override fun loadItems(): List<CatalogItem> = items

    override fun findItem(key: ItemKey): CatalogItem? = itemByKey[key]
}
