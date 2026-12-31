package ru.astrainteractive.astraorders.order.api.usecase

import ru.astrainteractive.astralibs.server.bridge.PlatformServer
import ru.astrainteractive.astralibs.server.player.KPlayer
import ru.astrainteractive.astraorders.data.dao.order.api.OrderRepository
import ru.astrainteractive.astraorders.data.dao.order.model.OrderPlayer
import ru.astrainteractive.astraorders.order.api.util.toOrderPlayer

class FindCustomerUseCase internal constructor(
    private val orderRepository: OrderRepository,
    private val platformServer: PlatformServer
) {
    suspend operator fun invoke(name: String): Result<OrderPlayer?> {
        val onlinePlayer = platformServer.getOnlinePlayers()
            .firstOrNull { player -> player.name.equals(name, ignoreCase = true) }
            ?.toOrderPlayer()
        if (onlinePlayer != null) return Result.success(onlinePlayer)
        val knownPlayer = platformServer.findOfflinePlayer(name)
            ?.takeIf(KPlayer::hasPlayedBefore)
            ?.let { player -> OrderPlayer(uuid = player.uuid, name = player.name ?: name) }
        if (knownPlayer != null) return Result.success(knownPlayer)
        return orderRepository.loadCustomer(name)
    }
}
