package com.velia.velia.operation.domain.stateflow

import com.velia.velia.operation.domain.model.BudgetData
import com.velia.velia.operation.domain.model.BudgetReport
import com.velia.velia.operation.domain.usecase.ComputeBudgetUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import java.time.YearMonth

data class BudgetState(
    val currentMonth: YearMonth,
    val month: YearMonth = currentMonth,
    val data: BudgetData? = null,
    val report: BudgetReport? = null,
) {
    val canGoNext: Boolean get() = month < currentMonth
}

interface BudgetStateFlow {
    val budget: StateFlow<BudgetState>
}

interface MutableBudgetStateFlow : BudgetStateFlow {
    fun setData(data: BudgetData)
    fun previousMonth()
    fun nextMonth()
    fun asBudgetStateFlow(): BudgetStateFlow = ReadOnlyBudgetStateFlow(this)
}

private class ReadOnlyBudgetStateFlow(d: BudgetStateFlow) : BudgetStateFlow by d

private class BudgetStateFlowImpl(
    currentMonth: YearMonth,
    private val computeBudget: ComputeBudgetUseCase,
) : MutableBudgetStateFlow {
    private val _budget = MutableStateFlow(BudgetState(currentMonth))
    override val budget = _budget.asStateFlow()

    override fun setData(data: BudgetData) = _budget.update { it.copy(data = data).recomputed() }

    override fun previousMonth() = _budget.update { it.copy(month = it.month.minusMonths(1)).recomputed() }

    override fun nextMonth() = _budget.update {
        if (it.canGoNext) it.copy(month = it.month.plusMonths(1)).recomputed() else it
    }

    private fun BudgetState.recomputed(): BudgetState =
        copy(report = data?.let { computeBudget(it.budget, it.operations, month) })
}

fun mutableBudgetStateFlow(
    currentMonth: YearMonth = YearMonth.now(),
    computeBudget: ComputeBudgetUseCase = ComputeBudgetUseCase(),
): MutableBudgetStateFlow = BudgetStateFlowImpl(currentMonth, computeBudget)
