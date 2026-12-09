package com.velia.velia.operation.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.velia.velia.core.session.SessionStateFlow
import com.velia.velia.core.ui.LoadState
import com.velia.velia.core.ui.toLoadState
import com.velia.velia.operation.domain.stateflow.BudgetState
import com.velia.velia.operation.domain.stateflow.MutableBudgetStateFlow
import com.velia.velia.operation.domain.stateflow.mutableBudgetStateFlow
import com.velia.velia.operation.domain.usecase.GetBudgetUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class BudgetViewModel(
    private val getBudget: GetBudgetUseCase,
    private val session: SessionStateFlow,
    private val budgetStateFlow: MutableBudgetStateFlow = mutableBudgetStateFlow(),
) : ViewModel() {
    val budget: StateFlow<BudgetState> = budgetStateFlow.asBudgetStateFlow().budget

    private val _loadState = MutableStateFlow<LoadState<Unit>>(LoadState.Loading)
    val loadState: StateFlow<LoadState<Unit>> = _loadState.asStateFlow()

    init {
        load()
    }

    fun load() {
        val userId = session.session.value?.userId
        if (userId == null) {
            _loadState.value = LoadState.Error("Aucun utilisateur connecté")
            return
        }
        _loadState.value = LoadState.Loading
        viewModelScope.launch {
            val result = getBudget(userId)
            result.onSuccess(budgetStateFlow::setData)
            _loadState.value = result.map { }.toLoadState()
        }
    }

    fun onPreviousMonth() = budgetStateFlow.previousMonth()

    fun onNextMonth() = budgetStateFlow.nextMonth()
}
