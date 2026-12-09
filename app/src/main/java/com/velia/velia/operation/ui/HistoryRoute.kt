package com.velia.velia.operation.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.velia.velia.account.data.AccountApi
import com.velia.velia.account.data.RemoteAccountRepository
import com.velia.velia.core.di.veliaViewModel
import com.velia.velia.operation.data.OperationApi
import com.velia.velia.operation.data.RemoteOperationRepository
import com.velia.velia.operation.domain.usecase.GetHistoryUseCase
import com.velia.velia.operation.ui.component.HistoryContent

@Composable
fun HistoryRoute() {
    val viewModel = veliaViewModel { c ->
        HistoryViewModel(
            getHistory = GetHistoryUseCase(
                RemoteAccountRepository(c.retrofit.create(AccountApi::class.java)),
                RemoteOperationRepository(c.retrofit.create(OperationApi::class.java)),
            ),
            session = c.session.asSessionStateFlow(),
        )
    }
    val history by viewModel.history.collectAsStateWithLifecycle()
    val loadState by viewModel.loadState.collectAsStateWithLifecycle()

    HistoryContent(
        history = history,
        loadState = loadState,
        onQueryChange = viewModel::onQueryChange,
        onFilterSelected = viewModel::onFilterSelected,
        onRetry = viewModel::load,
    )
}
