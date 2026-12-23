package ru.astrainteractive.astraorders.order.bukkit.vault

import kotlinx.coroutines.withContext
import ru.astrainteractive.astralibs.economy.EconomyFacade
import ru.astrainteractive.astraorders.core.economy.api.CurrencyEconomyProviderResolver
import ru.astrainteractive.astraorders.core.settings.model.PluginConfig
import ru.astrainteractive.astraorders.data.dao.order.model.Money
import ru.astrainteractive.astraorders.data.dao.order.util.toDouble
import ru.astrainteractive.astraorders.order.api.api.PlayerWallet
import ru.astrainteractive.astraorders.order.api.model.OrderRequestError
import ru.astrainteractive.klibs.kstorage.api.CachedKrate
import ru.astrainteractive.klibs.kstorage.api.getValue
import ru.astrainteractive.klibs.mikro.core.coroutines.propagateCancellationException
import ru.astrainteractive.klibs.mikro.core.dispatchers.KotlinDispatchers
import java.util.UUID
import kotlin.Result.Companion.success

internal class VaultPlayerWallet(
    private val economyProviderResolver: CurrencyEconomyProviderResolver,
    private val dispatchers: KotlinDispatchers,
    configKrate: CachedKrate<PluginConfig>
) : PlayerWallet {
    private val config by configKrate

    private fun findEconomy(): EconomyFacade? {
        val currencyId = config.currencyId ?: return economyProviderResolver.findDefault()
        return economyProviderResolver.findByCurrencyId(currencyId)
    }

    private suspend fun transfer(
        money: Money,
        transaction: suspend EconomyFacade.(Double) -> Boolean
    ): Result<Boolean> {
        if (money == Money.Zero) return Result.success(true)
        return withContext(dispatchers.Main) {
            val economy = findEconomy() ?: return@withContext Result.failure(OrderRequestError.EconomyUnavailable())
            runCatching { transaction.invoke(economy, money.toDouble()) }
                .propagateCancellationException()
                .fold(
                    onSuccess = ::success,
                    onFailure = { t -> Result.failure(OrderRequestError.EconomyFailed(t)) }
                )
        }
    }

    override suspend fun take(player: UUID, money: Money): Result<Boolean> {
        return transfer(money) { coins -> takeMoney(player, coins) }
    }

    override suspend fun give(player: UUID, money: Money): Result<Boolean> {
        return transfer(money) { coins -> addMoney(player, coins) }
    }
}
