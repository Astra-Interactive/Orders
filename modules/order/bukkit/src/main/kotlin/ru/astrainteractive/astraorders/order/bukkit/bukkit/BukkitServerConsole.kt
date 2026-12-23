package ru.astrainteractive.astraorders.order.bukkit.bukkit

import kotlinx.coroutines.withContext
import org.bukkit.Bukkit
import ru.astrainteractive.astraorders.order.api.api.ServerConsole
import ru.astrainteractive.klibs.mikro.core.dispatchers.KotlinDispatchers
import ru.astrainteractive.klibs.mikro.core.logging.JUtiltLogger
import ru.astrainteractive.klibs.mikro.core.logging.Logger

internal class BukkitServerConsole(
    private val dispatchers: KotlinDispatchers
) : ServerConsole, Logger by JUtiltLogger("AstraOrders-BukkitServerConsole").withoutParentHandlers() {
    private fun dispatch(command: String) {
        runCatching { Bukkit.dispatchCommand(Bukkit.getConsoleSender(), command) }
            .onFailure { t -> error(t) { "#dispatch the command failed: $command" } }
    }

    override suspend fun execute(commands: List<String>) {
        withContext(dispatchers.Main) { commands.forEach(::dispatch) }
    }
}
