package ru.astrainteractive.astraorders.order.bukkit.di

import ru.astrainteractive.astraorders.core.di.CoreModule
import ru.astrainteractive.astraorders.itemsearch.model.SearchItem
import ru.astrainteractive.astraorders.order.api.api.ItemCatalog
import ru.astrainteractive.astraorders.order.api.api.PlayerInventoryBridge
import ru.astrainteractive.astraorders.order.api.api.PlayerWallet
import ru.astrainteractive.astraorders.order.api.api.ServerConsole
import ru.astrainteractive.astraorders.order.api.di.OrderPlatformModule
import ru.astrainteractive.astraorders.order.api.model.CatalogItem
import ru.astrainteractive.astraorders.order.bukkit.bukkit.BukkitItemCatalog
import ru.astrainteractive.astraorders.order.bukkit.bukkit.BukkitPlayerInventoryBridge
import ru.astrainteractive.astraorders.order.bukkit.bukkit.BukkitServerConsole
import ru.astrainteractive.astraorders.order.bukkit.util.toSearchItem
import ru.astrainteractive.astraorders.order.bukkit.vault.VaultPlayerWallet

class OrderBukkitModule(coreModule: CoreModule) : OrderPlatformModule {
    override val itemCatalog: ItemCatalog = BukkitItemCatalog()

    val searchItems: List<SearchItem> by lazy { itemCatalog.loadItems().map(CatalogItem::toSearchItem) }

    override val playerInventoryBridge: PlayerInventoryBridge = BukkitPlayerInventoryBridge(coreModule.dispatchers)

    override val serverConsole: ServerConsole = BukkitServerConsole(coreModule.dispatchers)

    override val playerWallet: PlayerWallet = VaultPlayerWallet(
        economyProviderResolver = coreModule.economyProviderFactory,
        dispatchers = coreModule.dispatchers,
        configKrate = coreModule.configKrate
    )
}
