package ru.astrainteractive.astraorders.gui.bukkit.button.di

import org.bukkit.Bukkit
import ru.astrainteractive.astraorders.gui.bukkit.button.BukkitButtonItemResolver
import ru.astrainteractive.astraorders.gui.bukkit.button.ItemsAdderCustomItemResolver
import ru.astrainteractive.astraorders.gui.bukkit.button.api.ButtonItemResolver
import ru.astrainteractive.astraorders.gui.bukkit.button.api.CustomItemPluginAvailability
import ru.astrainteractive.astraorders.gui.bukkit.button.api.CustomItemResolver

internal class BukkitButtonModule {
    val buttonItemResolver: ButtonItemResolver = BukkitButtonItemResolver(
        availability = CustomItemPluginAvailability {
            Bukkit.getPluginManager().isPluginEnabled("ItemsAdder")
        },
        itemsAdderFactory = CustomItemResolver.Factory(::ItemsAdderCustomItemResolver)
    )
}
