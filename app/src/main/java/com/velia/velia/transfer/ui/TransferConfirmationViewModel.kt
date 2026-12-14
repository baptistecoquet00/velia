package com.velia.velia.transfer.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.velia.velia.core.ui.LoadState
import com.velia.velia.core.ui.toLoadState
import com.velia.velia.transfer.domain.model.Transfer
import com.velia.velia.transfer.domain.usecase.GetTransferUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class TransferConfirmationViewModel(
    private val getTransfer: GetTransferUseCase,
    private val transferId: Int,
) : ViewModel() {

    private val _transfer = MutableStateFlow<LoadState<Transfer>>(LoadState.Loading)
    val transfer: StateFlow<LoadState<Transfer>> = _transfer.asStateFlow()

    init {
        load()
    }

    fun load() {
        _transfer.value = LoadState.Loading
        viewModelScope.launch { _transfer.value = getTransfer(transferId).toLoadState() }
    }
}
