package ru.astrainteractive.astraorders.gui.bukkit.slot

import ru.astrainteractive.astralibs.localization.component.replace
import ru.astrainteractive.astralibs.menu.clicker.Click
import ru.astrainteractive.astralibs.menu.slot.InventorySlot
import ru.astrainteractive.astraorders.gui.bukkit.context.api.MenuContext
import ru.astrainteractive.astraorders.gui.bukkit.util.toItemStack

internal fun MenuContext.searchButton(
    index: Int,
    search: String?,
    click: Click
): InventorySlot {
    val menu = translation.menu
    val current = search?.let { text -> listOf(menu.searchQuery.replace("%query%", text), menu.searchReset) }
    return button(
        index = index,
        item = config.buttons.search.toItemStack(),
        lines = listOf(menu.search, menu.searchHint) + menu.ownItemHint + current.orEmpty(),
        click = click
    )
}
