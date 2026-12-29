package ru.astrainteractive.astraorders.gui.bukkit.button.api

import org.bukkit.inventory.ItemStack
import ru.astrainteractive.astraorders.core.settings.model.PluginConfig

internal interface ButtonItemResolver {
    fun resolve(button: PluginConfig.Button): ItemStack
}
