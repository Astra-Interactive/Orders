package ru.astrainteractive.astraorders.command.di

import ru.astrainteractive.astralibs.command.api.registrar.registerWhenReady
import ru.astrainteractive.astralibs.lifecycle.Lifecycle
import ru.astrainteractive.astraorders.command.api.CommandExceptionHandler
import ru.astrainteractive.astraorders.command.order.command.AdminActionExecutor
import ru.astrainteractive.astraorders.command.order.command.AdminLiteralArgumentBuilder
import ru.astrainteractive.astraorders.command.order.command.OrderCommandExecutor
import ru.astrainteractive.astraorders.command.order.command.OrderLiteralArgumentBuilder
import ru.astrainteractive.astraorders.core.di.CoreModule
import ru.astrainteractive.astraorders.data.dao.order.di.OrderDataModule
import ru.astrainteractive.astraorders.gui.api.di.GuiModule
import ru.astrainteractive.astraorders.gui.api.router.api.GuiRouter
import ru.astrainteractive.astraorders.order.api.di.OrderModule
import ru.astrainteractive.astraorders.order.api.di.OrderPlatformModule

class CommandModule(
    coreModule: CoreModule,
    orderModule: OrderModule,
    dataModule: OrderDataModule,
    platformModule: OrderPlatformModule,
    guiModule: GuiModule,
    router: GuiRouter
) {
    private val commandExceptionHandler = CommandExceptionHandler(
        multiplatformCommand = coreModule.multiplatformCommand,
        translationKrate = coreModule.pluginTranslationKrate
    )

    private val executor = OrderCommandExecutor(
        router = router,
        playerActionComponent = guiModule.playerActionComponent,
        adminActionExecutor = AdminActionExecutor(
            orderModule = orderModule,
            orderRepository = dataModule.orderRepository,
            disputedOperationRepository = dataModule.disputedOperationRepository,
            itemCatalog = platformModule.itemCatalog,
            platformServer = coreModule.platformServer,
            translationKrate = coreModule.pluginTranslationKrate
        ),
        ioScope = coreModule.ioScope
    )

    private val nodes = OrderLiteralArgumentBuilder(
        multiplatformCommand = coreModule.multiplatformCommand,
        commandExceptionHandler = commandExceptionHandler,
        executor = executor,
        adminLiteralArgumentBuilder = AdminLiteralArgumentBuilder(
            multiplatformCommand = coreModule.multiplatformCommand,
            commandExceptionHandler = commandExceptionHandler,
            executor = executor,
            lifecyclePlugin = coreModule.lifecyclePlugin,
            translationKrate = coreModule.pluginTranslationKrate
        ),
        itemCatalog = platformModule.itemCatalog,
        configKrate = coreModule.configKrate
    ).create()

    val lifecycle: Lifecycle = Lifecycle.Lambda(
        onEnable = { coreModule.commandRegistrarContext.registerWhenReady(nodes, coreModule.unconfinedScope) }
    )
}
