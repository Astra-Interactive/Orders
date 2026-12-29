package ru.astrainteractive.astraorders.gui.bukkit.slot

import ru.astrainteractive.astralibs.localization.component.PlaceholderReplacement
import ru.astrainteractive.astralibs.localization.component.replaceAll
import ru.astrainteractive.astralibs.menu.clicker.Click
import ru.astrainteractive.astralibs.menu.slot.InventorySlot
import ru.astrainteractive.astraorders.gui.bukkit.button.api.ButtonItemResolver
import ru.astrainteractive.astraorders.gui.bukkit.context.api.MenuContext

internal fun MenuContext.previousPageButton(
    index: Int,
    buttonItemResolver: ButtonItemResolver,
    page: Int,
    pages: Int,
    click: Click
): InventorySlot {
    return button(
        index = index,
        item = buttonItemResolver.resolve(config.buttons.previous),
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
