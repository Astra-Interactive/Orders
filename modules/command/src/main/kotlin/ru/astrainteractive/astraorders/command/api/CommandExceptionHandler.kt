package ru.astrainteractive.astraorders.command.api

import com.mojang.brigadier.context.CommandContext
import ru.astrainteractive.astralibs.command.api.brigadier.command.MultiplatformCommand
import ru.astrainteractive.astralibs.command.api.exception.CommandException
import ru.astrainteractive.astralibs.command.api.exception.LocalizableComponentCommandException
import ru.astrainteractive.astralibs.command.api.exception.NoPermissionException
import ru.astrainteractive.astralibs.command.api.exception.NotPlayerExecutorException
import ru.astrainteractive.astralibs.localization.component.LocalizableComponent
import ru.astrainteractive.astraorders.core.settings.model.PluginTranslation
import ru.astrainteractive.klibs.kstorage.api.CachedKrate
import ru.astrainteractive.klibs.kstorage.api.getValue
import ru.astrainteractive.klibs.mikro.core.logging.JUtiltLogger
import ru.astrainteractive.klibs.mikro.core.logging.Logger

internal class CommandExceptionHandler(
    private val multiplatformCommand: MultiplatformCommand,
    translationKrate: CachedKrate<PluginTranslation>
) : Logger by JUtiltLogger("AstraOrders-CommandExceptionHandler").withoutParentHandlers() {
    private val translation by translationKrate

    private fun toMessage(throwable: Throwable): LocalizableComponent {
        return when (throwable) {
            is LocalizableComponentCommandException -> throwable.localizableComponent
            is NoPermissionException -> translation.error.noPermission
            is NotPlayerExecutorException -> translation.error.onlyPlayerCommand
            is CommandException -> translation.error.wrongUsage
            else -> {
                error(throwable) { "#toMessage a command failed" }
                translation.error.unexpected
            }
        }
    }

    fun onFailure(ctx: CommandContext<Any>, throwable: Throwable) {
        runCatching { with(multiplatformCommand) { ctx.getSender() } }
            .onSuccess { sender -> sender.sendMessage(toMessage(throwable)) }
            .onFailure { t -> error(t) { "#onFailure could not find the sender of ${ctx.input}" } }
    }
}
