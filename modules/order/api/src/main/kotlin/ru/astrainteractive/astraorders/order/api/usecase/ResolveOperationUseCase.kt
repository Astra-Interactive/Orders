package ru.astrainteractive.astraorders.order.api.usecase

import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.withContext
import ru.astrainteractive.astraorders.data.dao.order.api.DisputedOperationRepository
import ru.astrainteractive.astraorders.data.dao.order.model.Money
import ru.astrainteractive.astraorders.data.dao.order.model.OperationOutcome
import ru.astrainteractive.astraorders.data.dao.order.model.OrderOperation
import ru.astrainteractive.astraorders.order.api.model.OperationResolution
import ru.astrainteractive.astraorders.order.api.util.computeMoneyDue
import ru.astrainteractive.astraorders.order.api.util.hasItemsToReturn
import ru.astrainteractive.klibs.mikro.core.logging.JUtiltLogger
import ru.astrainteractive.klibs.mikro.core.logging.Logger

class ResolveOperationUseCase internal constructor(
    private val disputedOperationRepository: DisputedOperationRepository,
    private val payPlayerUseCase: PayPlayerUseCase,
    private val finishOperationUseCase: FinishOperationUseCase,
    private val revertOperationUseCase: RevertOperationUseCase
) : Logger by JUtiltLogger("AstraOrders-ResolveOperationUseCase").withoutParentHandlers() {
    suspend operator fun invoke(resolution: OperationResolution): Result<OrderOperation> {
        val isTransferPerformed = resolution.isTransferPerformed
        return withContext(NonCancellable) {
            val operation = disputedOperationRepository.claim(resolution.operationId)
                .getOrElse { t -> return@withContext Result.failure(t) }
            val money = if (isTransferPerformed) operation.computeMoneyDue(resolution.decision) else Money.Zero
            payPlayerUseCase.invoke(operation, money)
                .onFailure { t -> return@withContext Result.failure(t) }
            info { "#invoke $resolution, paid ${money.cents} cents: $operation" }
            when (resolution.decision) {
                OperationResolution.Decision.COMPLETE -> finishOperationUseCase.invoke(operation)
                OperationResolution.Decision.REVERT -> revertOperationUseCase.invoke(
                    operation = operation,
                    isItemReturned = isTransferPerformed && operation.hasItemsToReturn()
                )
            }.map(OperationOutcome::operation)
        }
    }
}
