package com.velia.velia.operation.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.velia.velia.core.session.SessionStateFlow
import com.velia.velia.core.ui.LoadState
import com.velia.velia.core.ui.toLoadState
import com.velia.velia.operation.domain.model.OperationFilter
import com.velia.velia.operation.domain.stateflow.HistoryState
import com.velia.velia.operation.domain.stateflow.MutableHistoryStateFlow
import com.velia.velia.operation.domain.stateflow.mutableHistoryStateFlow
import com.velia.velia.operation.domain.usecase.GetHistoryUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class HistoryViewModel(
    private val getHistory: GetHistoryUseCase,
    private val session: SessionStateFlow,
    private val historyStateFlow: MutableHistoryStateFlow = mutableHistoryStateFlow(),
) : ViewModel() {
    val history: StateFlow<HistoryState> = historyStateFlow.asHistoryStateFlow().history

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
            val result = getHistory(userId)
            result.onSuccess(historyStateFlow::setOperations)
            _loadState.value = result.map { }.toLoadState()
        }
    }

    fun onQueryChange(query: String) = historyStateFlow.updateQuery(query)

    fun onFilterSelected(filter: OperationFilter) = historyStateFlow.selectFilter(filter)
}
