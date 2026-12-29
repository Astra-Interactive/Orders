package ru.astrainteractive.astraorders.gui.bukkit.slot

import ru.astrainteractive.astralibs.menu.clicker.Click
import ru.astrainteractive.astralibs.menu.slot.InventorySlot
import ru.astrainteractive.astraorders.gui.bukkit.button.api.ButtonItemResolver
import ru.astrainteractive.astraorders.gui.bukkit.context.api.MenuContext

internal fun MenuContext.backButton(
    index: Int,
    buttonItemResolver: ButtonItemResolver,
    click: Click
): InventorySlot {
    return button(
        index = index,
        item = buttonItemResolver.resolve(config.buttons.back),
        lines = listOf(translation.menu.back),
        click = click
    )
}
