package ru.astrainteractive.astraorders.order.api.di

import ru.astrainteractive.astraorders.order.api.api.ItemCatalog
import ru.astrainteractive.astraorders.order.api.api.ItemNameSource
import ru.astrainteractive.astraorders.order.api.api.PlayerInventoryBridge
import ru.astrainteractive.astraorders.order.api.api.PlayerWallet
import ru.astrainteractive.astraorders.order.api.api.ServerConsole

interface OrderPlatformModule {
    val itemCatalog: ItemCatalog
    val itemNameSource: ItemNameSource
    val playerInventoryBridge: PlayerInventoryBridge
    val playerWallet: PlayerWallet
    val serverConsole: ServerConsole
}
