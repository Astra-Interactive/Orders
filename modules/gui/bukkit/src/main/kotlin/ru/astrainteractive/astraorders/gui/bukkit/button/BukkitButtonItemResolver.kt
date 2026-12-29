package ru.astrainteractive.astraorders.gui.bukkit.button

import org.bukkit.Material
import org.bukkit.inventory.ItemStack
import ru.astrainteractive.astraorders.core.settings.model.PluginConfig
import ru.astrainteractive.astraorders.gui.bukkit.button.api.ButtonItemResolver
import ru.astrainteractive.astraorders.gui.bukkit.button.api.CustomItemPluginAvailability
import ru.astrainteractive.astraorders.gui.bukkit.button.api.CustomItemResolver
import ru.astrainteractive.astraorders.gui.bukkit.util.toVanillaItemStack
import ru.astrainteractive.klibs.mikro.core.logging.JUtiltLogger
import ru.astrainteractive.klibs.mikro.core.logging.Logger

internal class BukkitButtonItemResolver(
    private val availability: CustomItemPluginAvailability,
    private val itemsAdderFactory: CustomItemResolver.Factory
) : ButtonItemResolver,
    Logger by JUtiltLogger("AstraOrders-ButtonItemResolver").withoutParentHandlers() {
    private val itemsAdderResolver: CustomItemResolver by lazy(itemsAdderFactory::build)

    override fun resolve(button: PluginConfig.Button): ItemStack {
        return when (button) {
            is PluginConfig.Button.Vanilla -> button.toVanillaItemStack() ?: ItemStack(Material.PAPER)
            is PluginConfig.Button.ItemsAdder -> {
                val customItem = if (availability.isAvailable()) {
                    itemsAdderResolver.findItemStack(button.namespaceId)
                } else {
                    null
                }
                customItem ?: run {
                    warn { "ItemsAdder item '${button.namespaceId.value}' is unavailable, falling back to PAPER" }
                    ItemStack(Material.PAPER)
                }
            }
        }
    }
}
