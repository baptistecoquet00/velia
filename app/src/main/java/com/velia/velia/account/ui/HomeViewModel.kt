package com.velia.velia.account.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.velia.velia.account.domain.model.Home
import com.velia.velia.account.domain.stateflow.HomeStateFlow
import com.velia.velia.account.domain.usecase.LoadHomeUseCase
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class HomeViewModel(
    private val loadHome: LoadHomeUseCase,
    homeStateFlow: HomeStateFlow,
) : ViewModel() {
    val home: StateFlow<Home> = homeStateFlow.home

    private var loading: Job? = null

    fun refresh() {
        loading?.cancel()
        loading = viewModelScope.launch { loadHome() }
    }
}
