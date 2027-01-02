package ru.astrainteractive.astraorders.gui.bukkit.button.di

import ru.astrainteractive.astralibs.server.plugin.PluginStatusProvider
import ru.astrainteractive.astraorders.gui.bukkit.button.BukkitButtonItemResolver
import ru.astrainteractive.astraorders.gui.bukkit.button.ItemsAdderCustomItemResolver
import ru.astrainteractive.astraorders.gui.bukkit.button.api.ButtonItemResolver
import ru.astrainteractive.astraorders.gui.bukkit.button.api.CustomItemPluginAvailability
import ru.astrainteractive.astraorders.gui.bukkit.button.api.CustomItemResolver

internal class BukkitButtonModule(
    pluginStatusProvider: PluginStatusProvider
) {
    val buttonItemResolver: ButtonItemResolver = BukkitButtonItemResolver(
        availability = CustomItemPluginAvailability {
            pluginStatusProvider.isPluginEnabled("ItemsAdder")
        },
        itemsAdderFactory = CustomItemResolver.Factory(::ItemsAdderCustomItemResolver)
    )
}
