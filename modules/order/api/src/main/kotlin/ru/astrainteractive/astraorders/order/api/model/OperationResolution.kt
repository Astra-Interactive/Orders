package ru.astrainteractive.astraorders.order.api.model

import ru.astrainteractive.astraorders.data.dao.order.model.OperationId

data class OperationResolution(
    val operationId: OperationId,
    val decision: Decision,
    val isTransferPerformed: Boolean
) {
    enum class Decision {
        COMPLETE,
        REVERT
    }
}
