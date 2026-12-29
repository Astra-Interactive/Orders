package ru.astrainteractive.astraorders.gui.bukkit.button.api

import org.bukkit.inventory.ItemStack
import ru.astrainteractive.astraorders.core.settings.model.ItemsAdderId

internal interface CustomItemResolver {
    fun findItemStack(id: ItemsAdderId): ItemStack?

    fun interface Factory {
        fun build(): CustomItemResolver
    }
}
