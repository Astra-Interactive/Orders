package ru.astrainteractive.astraorders.gui.bukkit.slot

import ru.astrainteractive.astralibs.localization.component.PlaceholderReplacement
import ru.astrainteractive.astralibs.localization.component.replaceAll
import ru.astrainteractive.astralibs.menu.clicker.Click
import ru.astrainteractive.astralibs.menu.slot.InventorySlot
import ru.astrainteractive.astraorders.gui.bukkit.context.api.MenuContext
import ru.astrainteractive.astraorders.gui.bukkit.util.toItemStack

internal fun MenuContext.previousPageButton(
    index: Int,
    page: Int,
    pages: Int,
    click: Click
): InventorySlot {
    return button(
        index = index,
        item = config.buttons.previous.toItemStack(),
        lines = listOf(
            translation.menu.previousPage,
            translation.menu.page.replaceAll(
                PlaceholderReplacement.plain("%page%", "${page + 1}"),
                PlaceholderReplacement.plain("%pages%", "$pages")
            )
        ),
        click = click
    )
}
