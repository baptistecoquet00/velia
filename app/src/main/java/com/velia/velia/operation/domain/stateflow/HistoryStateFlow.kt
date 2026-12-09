package com.velia.velia.operation.domain.stateflow

import com.velia.velia.operation.domain.model.AccountOperations
import com.velia.velia.operation.domain.model.MonthlySummary
import com.velia.velia.operation.domain.model.Operation
import com.velia.velia.operation.domain.model.OperationDayGroup
import com.velia.velia.operation.domain.model.OperationFilter
import com.velia.velia.operation.domain.usecase.ComputeMonthlySummaryUseCase
import com.velia.velia.operation.domain.usecase.FilterOperationsUseCase
import com.velia.velia.operation.domain.usecase.GroupOperationsByDayUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import java.math.BigDecimal
import java.time.LocalDate
import java.time.YearMonth

data class HistoryState(
    val accountId: Int? = null,
    val operations: List<Operation> = emptyList(),
    val query: String = "",
    val filter: OperationFilter = OperationFilter.ALL,
    val groups: List<OperationDayGroup> = emptyList(),
    val summary: MonthlySummary,
) {
    val isEmpty: Boolean get() = groups.isEmpty()
}

interface HistoryStateFlow {
    val history: StateFlow<HistoryState>
}

interface MutableHistoryStateFlow : HistoryStateFlow {
    fun setOperations(accountOperations: AccountOperations)
    fun updateQuery(query: String)
    fun selectFilter(filter: OperationFilter)
    fun asHistoryStateFlow(): HistoryStateFlow = ReadOnlyHistoryStateFlow(this)
}

private class ReadOnlyHistoryStateFlow(d: HistoryStateFlow) : HistoryStateFlow by d

private class HistoryStateFlowImpl(
    private val today: LocalDate,
    private val filterOperations: FilterOperationsUseCase,
    private val computeMonthlySummary: ComputeMonthlySummaryUseCase,
    private val groupOperationsByDay: GroupOperationsByDayUseCase,
) : MutableHistoryStateFlow {
    private val _history = MutableStateFlow(
        HistoryState(summary = MonthlySummary(YearMonth.from(today), BigDecimal.ZERO, BigDecimal.ZERO)),
    )
    override val history = _history.asStateFlow()

    override fun setOperations(accountOperations: AccountOperations) = _history.update {
        it.copy(
            accountId = accountOperations.accountId,
            operations = accountOperations.operations,
            summary = computeMonthlySummary(accountOperations.operations, YearMonth.from(today)),
        ).regrouped()
    }

    override fun updateQuery(query: String) = _history.update { it.copy(query = query).regrouped() }

    override fun selectFilter(filter: OperationFilter) = _history.update { it.copy(filter = filter).regrouped() }

    private fun HistoryState.regrouped(): HistoryState =
        copy(groups = groupOperationsByDay(filterOperations(operations, filter, query), today))
}

fun mutableHistoryStateFlow(
    today: LocalDate = LocalDate.now(),
    filterOperations: FilterOperationsUseCase = FilterOperationsUseCase(),
    computeMonthlySummary: ComputeMonthlySummaryUseCase = ComputeMonthlySummaryUseCase(),
    groupOperationsByDay: GroupOperationsByDayUseCase = GroupOperationsByDayUseCase(),
): MutableHistoryStateFlow = HistoryStateFlowImpl(today, filterOperations, computeMonthlySummary, groupOperationsByDay)
