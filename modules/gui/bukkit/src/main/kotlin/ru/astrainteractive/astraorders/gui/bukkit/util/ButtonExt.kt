package ru.astrainteractive.astraorders.gui.bukkit.util

import org.bukkit.Material
import org.bukkit.inventory.ItemStack
import ru.astrainteractive.astraorders.core.settings.model.PluginConfig

internal fun PluginConfig.Button.toVanillaItemStack(): ItemStack? {
    if (this !is PluginConfig.Button.Vanilla) return null
    val item = ItemStack(Material.matchMaterial(material) ?: Material.PAPER)
    if (customModelData == 0) return item
    item.editMeta { meta -> meta.setCustomModelData(customModelData) }
    return item
}
