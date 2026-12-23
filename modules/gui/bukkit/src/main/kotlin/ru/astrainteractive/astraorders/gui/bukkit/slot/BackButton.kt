package ru.astrainteractive.astraorders.gui.bukkit.slot

import ru.astrainteractive.astralibs.menu.clicker.Click
import ru.astrainteractive.astralibs.menu.slot.InventorySlot
import ru.astrainteractive.astraorders.gui.bukkit.context.api.MenuContext
import ru.astrainteractive.astraorders.gui.bukkit.util.toItemStack

internal fun MenuContext.backButton(index: Int, click: Click): InventorySlot {
    return button(
        index = index,
        item = config.buttons.back.toItemStack(),
        lines = listOf(translation.menu.back),
        click = click
    )
}
