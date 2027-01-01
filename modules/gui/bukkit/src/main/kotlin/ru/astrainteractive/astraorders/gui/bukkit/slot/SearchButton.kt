package ru.astrainteractive.astraorders.gui.bukkit.slot

import ru.astrainteractive.astralibs.localization.component.replace
import ru.astrainteractive.astralibs.localization.text.LocalizedText
import ru.astrainteractive.astralibs.menu.clicker.Click
import ru.astrainteractive.astralibs.menu.slot.InventorySlot
import ru.astrainteractive.astraorders.gui.bukkit.button.api.ButtonItemResolver
import ru.astrainteractive.astraorders.gui.bukkit.context.api.MenuContext

internal fun MenuContext.searchButton(
    index: Int,
    buttonItemResolver: ButtonItemResolver,
    hint: LocalizedText,
    search: String?,
    click: Click
): InventorySlot {
    val menu = translation.menu
    val current = search?.let { text -> listOf(menu.searchQuery.replace("%query%", text), menu.searchReset) }
    return button(
        index = index,
        item = buttonItemResolver.resolve(config.buttons.search),
        lines = listOf(menu.search, hint) + menu.ownItemHint + current.orEmpty(),
        click = click
    )
}
