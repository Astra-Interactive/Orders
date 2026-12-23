package ru.astrainteractive.astraorders.order.api.api

import ru.astrainteractive.astraorders.data.dao.order.model.Money
import java.util.UUID

interface PlayerWallet {
    suspend fun take(player: UUID, money: Money): Result<Boolean>

    suspend fun give(player: UUID, money: Money): Result<Boolean>
}
