package ru.astrainteractive.astraorders.command.reload.command

import com.mojang.brigadier.builder.LiteralArgumentBuilder
import ru.astrainteractive.astralibs.command.api.brigadier.command.MultiplatformCommand
import ru.astrainteractive.astralibs.lifecycle.Lifecycle
import ru.astrainteractive.astraorders.command.api.CommandExceptionHandler
import ru.astrainteractive.astraorders.core.settings.model.PluginPermission
import ru.astrainteractive.astraorders.core.settings.model.PluginTranslation
import ru.astrainteractive.klibs.kstorage.api.CachedKrate
import ru.astrainteractive.klibs.kstorage.api.getValue

internal class ReloadLiteralArgumentBuilder(
    private val lifecyclePlugin: Lifecycle,
    private val multiplatformCommand: MultiplatformCommand,
    private val commandExceptionHandler: CommandExceptionHandler,
    translationKrate: CachedKrate<PluginTranslation>
) {
    private val translation by translationKrate

    private fun LiteralArgumentBuilder<Any>.runsReload() {
        with(multiplatformCommand) {
            runs(commandExceptionHandler::onFailure) { ctx ->
                ctx.requirePermission(PluginPermission.Reload)
                ctx.getSender().sendMessage(translation.reload.started)
                lifecyclePlugin.onReload()
                ctx.getSender().sendMessage(translation.reload.completed)
            }
        }
    }

    fun appendTo(parent: LiteralArgumentBuilder<Any>) {
        with(multiplatformCommand) {
            parent.literal("reload") { runsReload() }
        }
    }

    fun create(): LiteralArgumentBuilder<Any> {
        return with(multiplatformCommand) {
            command("aordersreload") { runsReload() }
        }
    }
}
