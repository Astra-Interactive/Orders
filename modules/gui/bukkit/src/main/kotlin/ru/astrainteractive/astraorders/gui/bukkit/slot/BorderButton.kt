package ru.astrainteractive.astraorders.gui.bukkit.slot

import net.kyori.adventure.text.Component
import ru.astrainteractive.astralibs.localization.component.asLocalizableComponent
import ru.astrainteractive.astralibs.menu.clicker.Click
import ru.astrainteractive.astralibs.menu.slot.InventorySlot
import ru.astrainteractive.astraorders.gui.bukkit.button.api.ButtonItemResolver
import ru.astrainteractive.astraorders.gui.bukkit.context.api.MenuContext

internal fun MenuContext.borderButton(
    index: Int,
    buttonItemResolver: ButtonItemResolver
): InventorySlot {
    return button(
        index = index,
        item = buttonItemResolver.resolve(config.buttons.border),
        lines = listOf(Component.space().asLocalizableComponent()),
        click = Click.Empty
    )
}
