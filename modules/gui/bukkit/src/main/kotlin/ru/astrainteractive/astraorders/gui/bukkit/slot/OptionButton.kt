package ru.astrainteractive.astraorders.gui.bukkit.slot

import net.kyori.adventure.text.Component
import net.kyori.adventure.text.format.NamedTextColor
import ru.astrainteractive.astralibs.localization.component.LocalizableComponent
import ru.astrainteractive.astralibs.localization.component.asLocalizableComponent
import ru.astrainteractive.astralibs.menu.clicker.Click
import ru.astrainteractive.astralibs.menu.slot.InventorySlot
import ru.astrainteractive.astraorders.core.settings.model.PluginConfig
import ru.astrainteractive.astraorders.gui.bukkit.button.api.ButtonItemResolver
import ru.astrainteractive.astraorders.gui.bukkit.context.api.MenuContext
import ru.astrainteractive.astraorders.gui.bukkit.model.Options

private fun MenuContext.option(label: LocalizableComponent, isSelected: Boolean): LocalizableComponent {
    val color = if (isSelected) NamedTextColor.GOLD else NamedTextColor.GRAY
    val marker = if (isSelected) "> " else "  "
    return Component.text(marker, color)
        .append(render(label).color(color))
        .asLocalizableComponent()
}

internal fun <T> MenuContext.optionButton(
    index: Int,
    buttonItemResolver: ButtonItemResolver,
    view: PluginConfig.Button,
    title: LocalizableComponent,
    options: Options<T>,
    click: Click
): InventorySlot {
    val lines = options.labels.map { entry -> option(entry.value, entry.key == options.selected) }
    return button(
        index = index,
        item = buttonItemResolver.resolve(view),
        lines = listOf(title) + lines,
        click = click
    )
}
