package com.velia.velia.operation.domain.usecase

import com.velia.velia.core.format.toRelativeDay
import com.velia.velia.operation.domain.model.Operation
import com.velia.velia.operation.domain.model.OperationDayGroup
import java.time.LocalDate

class GroupOperationsByDayUseCase {
    operator fun invoke(operations: List<Operation>, today: LocalDate): List<OperationDayGroup> =
        operations
            .sortedByDescending { it.date }
            .groupBy { it.date.toLocalDate() }
            .map { (date, dayOperations) -> OperationDayGroup(date, date.toRelativeDay(today), dayOperations) }
}
