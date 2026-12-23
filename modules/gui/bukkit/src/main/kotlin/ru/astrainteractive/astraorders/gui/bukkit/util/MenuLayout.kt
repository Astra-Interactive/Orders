package ru.astrainteractive.astraorders.gui.bukkit.util

import ru.astrainteractive.astralibs.menu.layout.InventoryLayout
import ru.astrainteractive.astralibs.menu.layout.slotInventoryLayout
import ru.astrainteractive.astralibs.menu.slot.InventorySlot
import ru.astrainteractive.astraorders.gui.bukkit.model.MenuSlotKey

internal fun orderLayout(): InventoryLayout<MenuSlotKey, InventorySlot> {
    return slotInventoryLayout {
        row(
            MenuSlotKey.BORDER,
            MenuSlotKey.BORDER,
            MenuSlotKey.BORDER,
            MenuSlotKey.BORDER,
            MenuSlotKey.ORDER,
            MenuSlotKey.BORDER,
            MenuSlotKey.BORDER,
            MenuSlotKey.BORDER,
            MenuSlotKey.BORDER
        )
        row(
            MenuSlotKey.BORDER,
            MenuSlotKey.BORDER,
            MenuSlotKey.DELIVER_STACK,
            MenuSlotKey.BORDER,
            MenuSlotKey.DELIVER_AMOUNT,
            MenuSlotKey.BORDER,
            MenuSlotKey.DELIVER_ALL,
            MenuSlotKey.BORDER,
            MenuSlotKey.BORDER
        )
        row(
            MenuSlotKey.BACK,
            MenuSlotKey.BORDER,
            MenuSlotKey.BORDER,
            MenuSlotKey.BORDER,
            MenuSlotKey.CANCEL,
            MenuSlotKey.BORDER,
            MenuSlotKey.BORDER,
            MenuSlotKey.BORDER,
            MenuSlotKey.BORDER
        )
    }
}
