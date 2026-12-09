package com.velia.velia.operation.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.velia.velia.account.data.AccountApi
import com.velia.velia.account.data.RemoteAccountRepository
import com.velia.velia.core.di.veliaViewModel
import com.velia.velia.operation.data.OperationApi
import com.velia.velia.operation.data.RemoteOperationRepository
import com.velia.velia.operation.domain.usecase.GetBudgetUseCase
import com.velia.velia.operation.domain.usecase.GetHistoryUseCase
import com.velia.velia.operation.ui.component.BudgetContent

@Composable
fun BudgetRoute(onBack: () -> Unit) {
    val viewModel = veliaViewModel { c ->
        val operationRepository = RemoteOperationRepository(c.retrofit.create(OperationApi::class.java))
        BudgetViewModel(
            getBudget = GetBudgetUseCase(
                operationRepository,
                GetHistoryUseCase(RemoteAccountRepository(c.retrofit.create(AccountApi::class.java)), operationRepository),
            ),
            session = c.session.asSessionStateFlow(),
        )
    }
    val budget by viewModel.budget.collectAsStateWithLifecycle()
    val loadState by viewModel.loadState.collectAsStateWithLifecycle()

    BudgetContent(
        budget = budget,
        loadState = loadState,
        onBack = onBack,
        onPreviousMonth = viewModel::onPreviousMonth,
        onNextMonth = viewModel::onNextMonth,
        onRetry = viewModel::load,
    )
}
