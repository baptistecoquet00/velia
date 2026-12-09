package com.velia.velia.operation.ui.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.velia.velia.core.component.VeliaError
import com.velia.velia.core.component.VeliaHeader
import com.velia.velia.core.component.VeliaHeaderTitle
import com.velia.velia.core.component.VeliaLoading
import com.velia.velia.core.theme.InkVelia
import com.velia.velia.core.theme.VeliaTheme
import com.velia.velia.core.ui.LoadState
import com.velia.velia.operation.domain.model.BudgetReport
import com.velia.velia.operation.domain.stateflow.BudgetState
import java.time.YearMonth

@Composable
fun BudgetContent(
    budget: BudgetState,
    loadState: LoadState<Unit>,
    onBack: () -> Unit,
    onPreviousMonth: () -> Unit,
    onNextMonth: () -> Unit,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier.fillMaxSize().background(Color.White)) {
        VeliaHeader(
            contentPadding = PaddingValues(start = 24.dp, end = 24.dp, top = 24.dp, bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp),
        ) {
            VeliaHeaderTitle("Budget", onBack = onBack)
            BudgetMonthSelector(
                month = budget.month,
                canGoNext = budget.canGoNext,
                onPrevious = onPreviousMonth,
                onNext = onNextMonth,
            )
        }
        val report = budget.report
        when {
            loadState is LoadState.Error -> VeliaError(loadState.message, onRetry)
            loadState is LoadState.Loading || report == null -> VeliaLoading()
            else -> BudgetBody(report, Modifier.weight(1f))
        }
    }
}

@Composable
fun BudgetBody(report: BudgetReport, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(start = 24.dp, end = 24.dp, top = 24.dp, bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(22.dp),
    ) {
        BudgetOverview(report)
        BudgetRemainingCard(report)
        Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
            Text(
                text = "Par catégorie",
                modifier = Modifier.semantics { heading() },
                color = InkVelia,
                style = MaterialTheme.typography.titleMedium.copy(fontSize = 18.sp, fontWeight = FontWeight.ExtraBold),
            )
            report.categories.forEach { BudgetCategoryRow(it) }
        }
    }
}

@Preview(heightDp = 844, widthDp = 390)
@Composable
private fun BudgetContentPreview() {
    VeliaTheme {
        BudgetContent(OperationPreviewData.budgetState(), LoadState.Success(Unit), {}, {}, {}, {})
    }
}

@Preview(heightDp = 500, widthDp = 390)
@Composable
private fun BudgetContentErrorPreview() {
    VeliaTheme {
        BudgetContent(BudgetState(YearMonth.of(2026, 10)), LoadState.Error("Serveur injoignable. Vérifiez votre connexion."), {}, {}, {}, {})
    }
}
