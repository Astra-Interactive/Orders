package ru.astrainteractive.astraorders.gui.bukkit.util

import ru.astrainteractive.astralibs.menu.layout.DefaultInventoryLayout
import ru.astrainteractive.astralibs.menu.layout.InventoryLayout
import ru.astrainteractive.astralibs.menu.slot.InventorySlot
import ru.astrainteractive.astraorders.gui.bukkit.model.MenuSlotKey

internal fun List<MenuSlotKey>.toPagedLayout(): InventoryLayout<MenuSlotKey, InventorySlot> {
    val contentRows = List(MenuSlotKey.CONTENT_ROWS) { List(MenuSlotKey.ROW_SIZE) { MenuSlotKey.CONTENT } }
    return DefaultInventoryLayout(contentRows + listOf(this))
}
