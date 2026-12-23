package ru.astrainteractive.astraorders.gui.bukkit.slot

import org.bukkit.inventory.ItemStack
import ru.astrainteractive.astralibs.localization.component.LocalizableComponent
import ru.astrainteractive.astralibs.menu.clicker.Click
import ru.astrainteractive.astralibs.menu.slot.InventorySlot
import ru.astrainteractive.astralibs.menu.slot.setDisplayName
import ru.astrainteractive.astralibs.menu.slot.setIndex
import ru.astrainteractive.astralibs.menu.slot.setItemStack
import ru.astrainteractive.astralibs.menu.slot.setLore
import ru.astrainteractive.astralibs.menu.slot.setOnClickListener
import ru.astrainteractive.astraorders.gui.bukkit.context.api.MenuContext

internal fun MenuContext.button(
    index: Int,
    item: ItemStack,
    lines: List<LocalizableComponent>,
    click: Click
): InventorySlot {
    return InventorySlot.Builder()
        .setIndex(index)
        .setItemStack(item)
        .setDisplayName(render(lines.first()))
        .setLore(lines.drop(1).map(::render))
        .setOnClickListener(click)
        .build()
}
