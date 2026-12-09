package com.velia.velia.operation.domain.model

import java.time.LocalDate

data class OperationDayGroup(
    val date: LocalDate,
    val label: String,
    val operations: List<Operation>,
)
