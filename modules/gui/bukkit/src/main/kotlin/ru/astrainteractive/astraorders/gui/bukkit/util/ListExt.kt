package ru.astrainteractive.astraorders.gui.bukkit.util

import ru.astrainteractive.astralibs.menu.layout.DefaultInventoryLayout
import ru.astrainteractive.astralibs.menu.layout.InventoryLayout
import ru.astrainteractive.astralibs.menu.slot.InventorySlot
import ru.astrainteractive.astraorders.gui.bukkit.model.MenuSlotKey

private const val ROW_SIZE = 9
private const val CONTENT_ROWS = 5

internal fun List<MenuSlotKey>.toPagedLayout(): InventoryLayout<MenuSlotKey, InventorySlot> {
    val contentRows = List(CONTENT_ROWS) { List(ROW_SIZE) { MenuSlotKey.CONTENT } }
    return DefaultInventoryLayout(contentRows + listOf(this))
}
