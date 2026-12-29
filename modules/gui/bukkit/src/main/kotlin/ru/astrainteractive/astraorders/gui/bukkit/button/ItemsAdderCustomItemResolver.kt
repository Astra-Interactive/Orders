package ru.astrainteractive.astraorders.gui.bukkit.button

import dev.lone.itemsadder.api.CustomStack
import org.bukkit.inventory.ItemStack
import ru.astrainteractive.astraorders.core.settings.model.ItemsAdderId
import ru.astrainteractive.astraorders.gui.bukkit.button.api.CustomItemResolver

internal class ItemsAdderCustomItemResolver : CustomItemResolver {
    override fun findItemStack(id: ItemsAdderId): ItemStack? {
        return CustomStack.getInstance(id.value)?.itemStack?.clone()
    }
}
