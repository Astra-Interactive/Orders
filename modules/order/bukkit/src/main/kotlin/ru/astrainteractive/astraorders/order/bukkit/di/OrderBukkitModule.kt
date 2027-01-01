package ru.astrainteractive.astraorders.order.bukkit.di

import kotlinx.coroutines.launch
import org.bukkit.Bukkit
import ru.astrainteractive.astralibs.lifecycle.Lifecycle
import ru.astrainteractive.astraorders.core.di.CoreModule
import ru.astrainteractive.astraorders.order.api.api.ItemCatalog
import ru.astrainteractive.astraorders.order.api.api.ItemNameSource
import ru.astrainteractive.astraorders.order.api.api.PlayerInventoryBridge
import ru.astrainteractive.astraorders.order.api.api.PlayerWallet
import ru.astrainteractive.astraorders.order.api.api.ServerConsole
import ru.astrainteractive.astraorders.order.api.di.OrderPlatformModule
import ru.astrainteractive.astraorders.order.bukkit.bukkit.BukkitItemCatalog
import ru.astrainteractive.astraorders.order.bukkit.bukkit.BukkitPlayerInventoryBridge
import ru.astrainteractive.astraorders.order.bukkit.bukkit.BukkitServerConsole
import ru.astrainteractive.astraorders.order.bukkit.mojang.MojangItemNameSource
import ru.astrainteractive.astraorders.order.bukkit.mojang.MojangLanguageClient
import ru.astrainteractive.astraorders.order.bukkit.vault.VaultPlayerWallet
import java.io.File
import java.net.http.HttpClient
import java.util.Locale

class OrderBukkitModule(coreModule: CoreModule, dataFolder: File) : OrderPlatformModule {
    private val mojangItemNameSource = MojangItemNameSource(
        languageClient = MojangLanguageClient(
            httpClient = HttpClient.newHttpClient(),
            minecraftVersion = Bukkit.getMinecraftVersion()
        ),
        folder = dataFolder.resolve("lang").resolve(Bukkit.getMinecraftVersion()),
        ioScope = coreModule.ioScope,
        dispatchers = coreModule.dispatchers
    )

    override val itemNameSource: ItemNameSource = mojangItemNameSource

    override val itemCatalog: ItemCatalog = BukkitItemCatalog()

    override val playerInventoryBridge: PlayerInventoryBridge = BukkitPlayerInventoryBridge(coreModule.dispatchers)

    override val serverConsole: ServerConsole = BukkitServerConsole(coreModule.dispatchers)

    override val playerWallet: PlayerWallet = VaultPlayerWallet(
        economyProviderResolver = coreModule.economyProviderFactory,
        dispatchers = coreModule.dispatchers,
        configKrate = coreModule.configKrate
    )

    private val loadDefaultNames = { coreModule.ioScope.launch { mojangItemNameSource.loadNames(DEFAULT_LOCALE) } }

    val lifecycle: Lifecycle = Lifecycle.Lambda(
        onEnable = { loadDefaultNames.invoke() },
        onReload = {
            mojangItemNameSource.forget()
            loadDefaultNames.invoke()
        }
    )

    companion object {
        private val DEFAULT_LOCALE = Locale.forLanguageTag("ru-RU")
    }
}
