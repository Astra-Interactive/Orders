package ru.astrainteractive.astraorders.command.order.command

import com.mojang.brigadier.arguments.LongArgumentType
import com.mojang.brigadier.builder.LiteralArgumentBuilder
import ru.astrainteractive.astralibs.command.api.brigadier.command.MultiplatformCommand
import ru.astrainteractive.astralibs.lifecycle.Lifecycle
import ru.astrainteractive.astraorders.command.api.CommandExceptionHandler
import ru.astrainteractive.astraorders.core.settings.model.PluginPermission
import ru.astrainteractive.astraorders.core.settings.model.PluginTranslation
import ru.astrainteractive.astraorders.data.dao.order.model.OperationId
import ru.astrainteractive.astraorders.data.dao.order.model.OrderId
import ru.astrainteractive.astraorders.order.api.model.OperationResolution
import ru.astrainteractive.klibs.kstorage.api.CachedKrate
import ru.astrainteractive.klibs.kstorage.api.getValue

internal class AdminLiteralArgumentBuilder(
    private val multiplatformCommand: MultiplatformCommand,
    private val commandExceptionHandler: CommandExceptionHandler,
    private val executor: OrderCommandExecutor,
    private val lifecyclePlugin: Lifecycle,
    translationKrate: CachedKrate<PluginTranslation>
) {
    private val translation by translationKrate

    private fun LiteralArgumentBuilder<Any>.appendResolution(alias: String, decision: OperationResolution.Decision) {
        with(multiplatformCommand) {
            literal(alias) {
                argument(
                    "operation",
                    LongArgumentType.longArg(1)
                ) { idArg ->
                    runs(commandExceptionHandler::onFailure) { ctx ->
                        ctx.requirePermission(PluginPermission.Admin)
                        val resolution = OperationResolution(
                            operationId = OperationId(ctx.requireArgument(idArg)),
                            decision = decision,
                            isTransferPerformed = true
                        )
                        executor.execute(OrderCommand.Resolve(ctx.getSender(), resolution))
                    }
                    literal(RECORD_ONLY) {
                        runs(commandExceptionHandler::onFailure) { ctx ->
                            ctx.requirePermission(PluginPermission.Admin)
                            val resolution = OperationResolution(
                                operationId = OperationId(ctx.requireArgument(idArg)),
                                decision = decision,
                                isTransferPerformed = false
                            )
                            executor.execute(OrderCommand.Resolve(ctx.getSender(), resolution))
                        }
                    }
                }
            }
        }
    }

    private fun LiteralArgumentBuilder<Any>.appendReload() {
        with(multiplatformCommand) {
            literal("reload") {
                runs(commandExceptionHandler::onFailure) { ctx ->
                    ctx.requirePermission(PluginPermission.Reload)
                    ctx.getSender().sendMessage(translation.admin.reloadStarted)
                    lifecyclePlugin.onReload()
                    ctx.getSender().sendMessage(translation.admin.reloadCompleted)
                }
            }
        }
    }

    fun appendTo(parent: LiteralArgumentBuilder<Any>) {
        with(multiplatformCommand) {
            parent.appendReload()
            parent.literal("admin") {
                appendResolution("complete", OperationResolution.Decision.COMPLETE)
                appendResolution("return", OperationResolution.Decision.REVERT)
                literal("pending") {
                    runs(commandExceptionHandler::onFailure) { ctx ->
                        ctx.requirePermission(PluginPermission.Admin)
                        executor.execute(OrderCommand.ShowPending(ctx.getSender()))
                    }
                }
                literal("close") {
                    argument(
                        "order",
                        LongArgumentType.longArg(1)
                    ) { idArg ->
                        runs(commandExceptionHandler::onFailure) { ctx ->
                            ctx.requirePermission(PluginPermission.Admin)
                            val orderId = OrderId(ctx.requireArgument(idArg))
                            executor.execute(OrderCommand.Close(ctx.getSender(), orderId))
                        }
                    }
                }
            }
        }
    }

    companion object {
        private const val RECORD_ONLY = "record_only"
    }
}
