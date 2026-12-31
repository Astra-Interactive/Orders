package ru.astrainteractive.astraorders.command.order.command

import com.mojang.brigadier.arguments.DoubleArgumentType
import com.mojang.brigadier.arguments.IntegerArgumentType
import com.mojang.brigadier.arguments.StringArgumentType
import com.mojang.brigadier.builder.LiteralArgumentBuilder
import com.mojang.brigadier.context.CommandContext
import ru.astrainteractive.astralibs.command.api.brigadier.command.MultiplatformCommand
import ru.astrainteractive.astralibs.server.bridge.PlatformServer
import ru.astrainteractive.astralibs.server.player.OnlineKPlayer
import ru.astrainteractive.astraorders.command.api.CommandExceptionHandler
import ru.astrainteractive.astraorders.core.settings.model.PluginConfig
import ru.astrainteractive.astraorders.core.settings.model.PluginPermission
import ru.astrainteractive.astraorders.data.dao.order.model.ItemKey
import ru.astrainteractive.astraorders.data.dao.order.util.toMoney
import ru.astrainteractive.astraorders.order.api.api.ItemCatalog
import ru.astrainteractive.astraorders.order.api.model.CatalogItem
import ru.astrainteractive.astraorders.order.api.model.OrderDraft
import ru.astrainteractive.astraorders.order.api.util.isItemAllowed
import ru.astrainteractive.klibs.kstorage.api.CachedKrate
import ru.astrainteractive.klibs.kstorage.api.getValue

internal class OrderLiteralArgumentBuilder(
    private val multiplatformCommand: MultiplatformCommand,
    private val commandExceptionHandler: CommandExceptionHandler,
    private val executor: OrderCommandExecutor,
    private val adminLiteralArgumentBuilder: AdminLiteralArgumentBuilder,
    private val itemCatalog: ItemCatalog,
    private val platformServer: PlatformServer,
    configKrate: CachedKrate<PluginConfig>
) {
    private val config by configKrate

    private fun findPlayerHints(ctx: CommandContext<Any>): List<String> {
        val typed = ctx.input.substringAfterLast(' ')
        return platformServer.getOnlinePlayers()
            .map(OnlineKPlayer::name)
            .filter { name -> name.startsWith(typed, ignoreCase = true) }
            .take(MAX_HINTS)
    }

    private fun findItemHints(ctx: CommandContext<Any>): List<String> {
        val typed = ctx.input.substringAfterLast(' ')
        return itemCatalog.loadItems()
            .map(CatalogItem::key)
            .map { key -> key.value.removePrefix(NAMESPACE) }
            .filter { name -> name.startsWith(typed, ignoreCase = true) }
            .filter { name -> config.order.isItemAllowed(ItemKey(NAMESPACE + name)) }
            .take(MAX_HINTS)
    }

    private fun LiteralArgumentBuilder<Any>.appendPlacement() {
        with(multiplatformCommand) {
            argument(
                "item",
                StringArgumentType.word()
            ) { itemArg ->
                hints(::findItemHints)
                argument(
                    "amount",
                    IntegerArgumentType.integer(1)
                ) { amountArg ->
                    argument(
                        "reward",
                        DoubleArgumentType.doubleArg(0.0, MAX_REWARD)
                    ) { rewardArg ->
                        runs(commandExceptionHandler::onFailure) { ctx ->
                            val draft = OrderDraft(
                                item = ItemKey(NAMESPACE + ctx.requireArgument(itemArg).lowercase()),
                                amount = ctx.requireArgument(amountArg),
                                reward = ctx.requireArgument(rewardArg).toMoney()
                            )
                            executor.execute(OrderCommand.Place(ctx.requirePlayer(), draft))
                        }
                    }
                }
            }
        }
    }

    private fun LiteralArgumentBuilder<Any>.appendCustomer() {
        with(multiplatformCommand) {
            literal("player") {
                argument(
                    "name",
                    StringArgumentType.word()
                ) { nameArg ->
                    hints(::findPlayerHints)
                    runs(commandExceptionHandler::onFailure) { ctx ->
                        ctx.requirePermission(PluginPermission.Use)
                        val command = OrderCommand.BrowseCustomer(
                            player = ctx.requirePlayer(),
                            customerName = ctx.requireArgument(nameArg)
                        )
                        executor.execute(command)
                    }
                }
            }
        }
    }

    private fun LiteralArgumentBuilder<Any>.appendMenus() {
        with(multiplatformCommand) {
            appendCustomer()
            literal("search") {
                argument(
                    "text",
                    StringArgumentType.greedyString()
                ) { textArg ->
                    runs(commandExceptionHandler::onFailure) { ctx ->
                        val command = OrderCommand.Browse(
                            player = ctx.requirePlayer(),
                            search = ctx.requireArgument(textArg),
                            isOwn = false
                        )
                        executor.execute(command)
                    }
                }
            }
            literal("my") {
                runs(commandExceptionHandler::onFailure) { ctx ->
                    val command = OrderCommand.Browse(
                        player = ctx.requirePlayer(),
                        search = null,
                        isOwn = true
                    )
                    executor.execute(command)
                }
            }
            literal("storage") {
                runs(commandExceptionHandler::onFailure) { ctx ->
                    executor.execute(OrderCommand.OpenStorage(ctx.requirePlayer()))
                }
            }
            literal("create") {
                appendPlacement()
                runs(commandExceptionHandler::onFailure) { ctx ->
                    executor.execute(OrderCommand.ChooseItem(ctx.requirePlayer()))
                }
            }
        }
    }

    private fun build(alias: String): LiteralArgumentBuilder<Any> {
        return with(multiplatformCommand) {
            command(alias) {
                appendMenus()
                adminLiteralArgumentBuilder.appendTo(this)
                runs(commandExceptionHandler::onFailure) { ctx ->
                    val command = OrderCommand.Browse(
                        player = ctx.requirePlayer(),
                        search = null,
                        isOwn = false
                    )
                    executor.execute(command)
                }
            }
        }
    }

    fun build(): List<LiteralArgumentBuilder<Any>> = listOf("orders", "order").map(::build)

    companion object {
        private const val NAMESPACE = "minecraft:"
        private const val MAX_HINTS = 50
        private const val MAX_REWARD = 1e12
    }
}
