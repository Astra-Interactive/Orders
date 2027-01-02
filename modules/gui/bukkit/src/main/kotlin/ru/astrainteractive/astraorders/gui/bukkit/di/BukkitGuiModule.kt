package ru.astrainteractive.astraorders.gui.bukkit.di

import ru.astrainteractive.astraorders.core.di.CoreModule
import ru.astrainteractive.astraorders.data.dao.order.di.OrderDataModule
import ru.astrainteractive.astraorders.gui.api.action.api.SoundPlayer
import ru.astrainteractive.astraorders.gui.api.di.GuiModule
import ru.astrainteractive.astraorders.gui.api.router.api.GuiRouter
import ru.astrainteractive.astraorders.gui.bukkit.action.bukkit.BukkitSoundPlayer
import ru.astrainteractive.astraorders.gui.bukkit.button.di.BukkitButtonModule
import ru.astrainteractive.astraorders.gui.bukkit.router.BukkitGuiRouter
import ru.astrainteractive.astraorders.itemsearch.di.ItemSearchModule
import ru.astrainteractive.astraorders.order.api.di.OrderModule
import ru.astrainteractive.astraorders.order.api.di.OrderPlatformModule

class BukkitGuiModule(
    coreModule: CoreModule,
    orderModule: OrderModule,
    dataModule: OrderDataModule,
    platformModule: OrderPlatformModule,
    itemSearchModule: ItemSearchModule
) {
    private val soundPlayer: SoundPlayer = BukkitSoundPlayer()
    private val buttonModule = BukkitButtonModule(coreModule.pluginStatusProvider)

    val guiModule = GuiModule(
        coreModule = coreModule,
        orderModule = orderModule,
        dataModule = dataModule,
        platformModule = platformModule,
        itemSearchModule = itemSearchModule,
        soundPlayer = soundPlayer
    )

    val router: GuiRouter = BukkitGuiRouter(
        coreModule = coreModule,
        platformModule = platformModule,
        guiModule = guiModule,
        soundPlayer = soundPlayer,
        buttonItemResolver = buttonModule.buttonItemResolver
    )
}
