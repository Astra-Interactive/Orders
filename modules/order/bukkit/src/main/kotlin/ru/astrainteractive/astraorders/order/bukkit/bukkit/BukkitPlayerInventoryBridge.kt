package ru.astrainteractive.astraorders.order.bukkit.bukkit

import kotlinx.coroutines.withContext
import org.bukkit.Bukkit
import org.bukkit.entity.Player
import org.bukkit.inventory.ItemStack
import org.bukkit.inventory.PlayerInventory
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
    private fun countItems(inventory: PlayerInventory, template: ItemStack): Int {
        return inventory.storageContents
            .filterNotNull()
            .filter(template::isSimilar)
            .sumOf(ItemStack::getAmount)
    }

    private fun createTemplate(item: ItemKey): ItemStack {
        val material = item.toMaterial() ?: error("There is no item ${item.value}")
        return ItemStack(material)
    }

    private fun takeItems(player: Player, items: ItemStack): Boolean {
        if (countItems(player.inventory, items) < items.amount) return false
        player.inventory.removeItem(items)
        player.saveData()
        return true
    }

    private fun giveItems(player: Player, items: ItemStack): Int {
        val amount = items.amount
        val leftovers = player.inventory.addItem(items)
        player.saveData()
        return amount - leftovers.values.sumOf(ItemStack::getAmount)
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
                .fold(
                    onSuccess = ::success,
                    onFailure = { t -> Result.failure(OrderRequestError.InventoryFailed(t)) }
                )
        }
    }

    override suspend fun countItems(player: UUID, item: ItemKey): Int {
        return change(
            player = player,
            offlineValue = 0,
            change = { onlinePlayer -> countItems(onlinePlayer.inventory, createTemplate(item)) }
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
            change = { onlinePlayer -> takeItems(onlinePlayer, createTemplate(item).asQuantity(amount)) }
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
            change = { onlinePlayer -> giveItems(onlinePlayer, createTemplate(item).asQuantity(amount)) }
        )
    }
}
