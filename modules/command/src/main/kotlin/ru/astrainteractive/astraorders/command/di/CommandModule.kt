package ru.astrainteractive.astraorders.command.di

import ru.astrainteractive.astralibs.command.api.exception.DefaultCommandExceptionHandler
import ru.astrainteractive.astralibs.command.api.registrar.registerWhenReady
import ru.astrainteractive.astralibs.command.api.reload.appendReloadSubcommand
import ru.astrainteractive.astralibs.command.api.reload.reloadCommand
import ru.astrainteractive.astralibs.lifecycle.Lifecycle
import ru.astrainteractive.astraorders.command.order.command.AdminActionExecutor
import ru.astrainteractive.astraorders.command.order.command.AdminLiteralArgumentBuilder
import ru.astrainteractive.astraorders.command.order.command.OrderCommandExecutor
import ru.astrainteractive.astraorders.command.order.command.OrderLiteralArgumentBuilder
import ru.astrainteractive.astraorders.core.di.CoreModule
import ru.astrainteractive.astraorders.core.settings.model.PluginPermission
import ru.astrainteractive.astraorders.data.dao.order.di.OrderDataModule
import ru.astrainteractive.astraorders.gui.api.di.GuiModule
import ru.astrainteractive.astraorders.gui.api.router.api.GuiRouter
import ru.astrainteractive.astraorders.order.api.di.OrderModule
import ru.astrainteractive.astraorders.order.api.di.OrderPlatformModule
import ru.astrainteractive.klibs.mikro.core.logging.JUtiltLogger

class CommandModule(
    coreModule: CoreModule,
    orderModule: OrderModule,
    dataModule: OrderDataModule,
    platformModule: OrderPlatformModule,
    guiModule: GuiModule,
    router: GuiRouter
) {
    private val commandExceptionHandler = DefaultCommandExceptionHandler(
        multiplatformCommand = coreModule.multiplatformCommand,
        messagesProvider = { coreModule.pluginTranslationKrate.cachedValue.error },
        logger = JUtiltLogger("AstraOrders-CommandExceptionHandler")
    )

    private val multiplatformCommand = coreModule.multiplatformCommand
        .withFailureHandler(commandExceptionHandler::onFailure)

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
        findCustomerUseCase = orderModule.findCustomerUseCase,
        ioScope = coreModule.ioScope,
        translationKrate = coreModule.pluginTranslationKrate
    )

    private val orderLiteralArgumentBuilder = OrderLiteralArgumentBuilder(
        multiplatformCommand = multiplatformCommand,
        executor = executor,
        adminLiteralArgumentBuilder = AdminLiteralArgumentBuilder(
            multiplatformCommand = multiplatformCommand,
            executor = executor
        ),
        itemCatalog = platformModule.itemCatalog,
        platformServer = coreModule.platformServer,
        configKrate = coreModule.configKrate
    )

    private val nodes = orderLiteralArgumentBuilder.build()
        .onEach { parent ->
            multiplatformCommand.appendReloadSubcommand(
                parent = parent,
                permission = PluginPermission.Reload,
                lifecycle = coreModule.lifecyclePlugin,
                messagesProvider = { coreModule.pluginTranslationKrate.cachedValue.reload }
            )
        }
        .plus(
            multiplatformCommand.reloadCommand(
                alias = "aordersreload",
                permission = PluginPermission.Reload,
                lifecycle = coreModule.lifecyclePlugin,
                messagesProvider = { coreModule.pluginTranslationKrate.cachedValue.reload }
            )
        )

    val lifecycle: Lifecycle = Lifecycle.Lambda(
        onEnable = { coreModule.commandRegistrarContext.registerWhenReady(nodes, coreModule.unconfinedScope) }
    )
}
