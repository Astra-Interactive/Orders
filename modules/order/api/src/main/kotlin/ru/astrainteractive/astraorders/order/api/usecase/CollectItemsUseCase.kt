package ru.astrainteractive.astraorders.order.api.usecase

import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.withContext
import ru.astrainteractive.astralibs.server.player.OnlineKPlayer
import ru.astrainteractive.astraorders.data.dao.order.api.OrderOperationRepository
import ru.astrainteractive.astraorders.data.dao.order.model.CollectionRequest
import ru.astrainteractive.astraorders.data.dao.order.model.StoredItem
import ru.astrainteractive.astraorders.order.api.util.toOrderPlayer
import kotlin.time.Clock

class CollectItemsUseCase internal constructor(
    private val orderOperationRepository: OrderOperationRepository,
    private val giveStoredItemsUseCase: GiveStoredItemsUseCase,
    private val clock: Clock
) {
    suspend operator fun invoke(owner: OnlineKPlayer, storedItem: StoredItem): Result<Int> {
        val request = CollectionRequest(
            owner = owner.toOrderPlayer(),
            item = storedItem.item,
            amount = storedItem.amount,
            requestedAt = clock.now()
        )
        return withContext(NonCancellable) {
            val operation = orderOperationRepository.startCollection(request)
                .getOrElse { t -> return@withContext Result.failure(t) }
            giveStoredItemsUseCase.invoke(operation)
        }
    }
}
