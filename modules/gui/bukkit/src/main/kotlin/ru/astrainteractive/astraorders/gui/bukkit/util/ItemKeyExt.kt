package ru.astrainteractive.astraorders.gui.bukkit.util

import org.bukkit.Material
import org.bukkit.inventory.ItemStack
import ru.astrainteractive.astraorders.data.dao.order.model.ItemKey

internal fun ItemKey.toItemStack(): ItemStack {
    val material = Material.matchMaterial(value)?.takeIf(Material::isItem) ?: Material.PAPER
    return ItemStack(material)
}
