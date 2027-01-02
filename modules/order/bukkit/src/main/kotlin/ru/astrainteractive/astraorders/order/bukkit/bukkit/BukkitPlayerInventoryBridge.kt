package ru.astrainteractive.astraorders.order.bukkit.bukkit

import kotlinx.coroutines.withContext
import org.bukkit.Bukkit
import org.bukkit.entity.Player
import org.bukkit.inventory.ItemStack
import ru.astrainteractive.astralibs.server.util.countSimilar
import ru.astrainteractive.astralibs.server.util.splitIntoStacks
import ru.astrainteractive.astralibs.server.util.takeExact
import ru.astrainteractive.astraorders.data.dao.order.model.ItemKey
import ru.astrainteractive.astraorders.order.api.api.PlayerInventoryBridge
import ru.astrainteractive.astraorders.order.api.model.OrderRequestError
import ru.astrainteractive.astraorders.order.bukkit.util.toMaterial
import ru.astrainteractive.klibs.mikro.core.coroutines.propagateCancellationException
import ru.astrainteractive.klibs.mikro.core.dispatchers.KotlinDispatchers
import java.util.UUID
import kotlin.Result.Companion.success

internal class BukkitPlayerInventoryBridge(
    private val dispatchers: KotlinDispatchers
) : PlayerInventoryBridge {
    private fun buildTemplate(item: ItemKey): ItemStack {
        val material = item.toMaterial() ?: error("There is no item ${item.value}")
        return ItemStack(material)
    }

    private fun takeItems(player: Player, template: ItemStack, amount: Int): Boolean {
        if (!player.inventory.takeExact(template, amount)) return false
        player.saveData()
        return true
    }

    private fun giveItems(player: Player, template: ItemStack, amount: Int): Int {
        if (amount <= 0) return 0
        val leftoverAmount = template.splitIntoStacks(amount).sumOf { stack ->
            player.inventory.addItem(stack).values.sumOf(ItemStack::getAmount)
        }
        player.saveData()
        return amount - leftoverAmount
    }

    private suspend fun <T> change(
        player: UUID,
        offlineValue: T,
        change: (Player) -> T
    ): Result<T> {
        return withContext(dispatchers.Main) {
            runCatching {
                val onlinePlayer = Bukkit.getPlayer(player) ?: return@runCatching offlineValue
                change.invoke(onlinePlayer)
            }
                .propagateCancellationException()
                .fold(onSuccess = ::success, onFailure = { t -> Result.failure(OrderRequestError.InventoryFailed(t)) })
        }
    }

    override suspend fun countItems(player: UUID, item: ItemKey): Int {
        return change(
            player = player,
            offlineValue = 0,
            change = { onlinePlayer -> onlinePlayer.inventory.countSimilar(buildTemplate(item)) }
        ).getOrDefault(0)
    }

    override suspend fun takeItems(
        player: UUID,
        item: ItemKey,
        amount: Int
    ): Result<Boolean> {
        return change(
            player = player,
            offlineValue = false,
            change = { onlinePlayer ->
                takeItems(
                    player = onlinePlayer,
                    template = buildTemplate(item),
                    amount = amount
                )
            }
        )
    }

    override suspend fun giveItems(
        player: UUID,
        item: ItemKey,
        amount: Int
    ): Result<Int> {
        return change(
            player = player,
            offlineValue = 0,
            change = { onlinePlayer ->
                giveItems(
                    player = onlinePlayer,
                    template = buildTemplate(item),
                    amount = amount
                )
            }
        )
    }
}
