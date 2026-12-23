package ru.astrainteractive.astraorders.gui.bukkit.slot

import net.kyori.adventure.text.Component
import ru.astrainteractive.astralibs.localization.component.asLocalizableComponent
import ru.astrainteractive.astralibs.menu.clicker.Click
import ru.astrainteractive.astralibs.menu.slot.InventorySlot
import ru.astrainteractive.astraorders.gui.bukkit.context.api.MenuContext
import ru.astrainteractive.astraorders.gui.bukkit.util.toItemStack

internal fun MenuContext.borderButton(index: Int): InventorySlot {
    return button(
        index = index,
        item = config.buttons.border.toItemStack(),
        lines = listOf(Component.space().asLocalizableComponent()),
        click = Click.Empty
    )
}
