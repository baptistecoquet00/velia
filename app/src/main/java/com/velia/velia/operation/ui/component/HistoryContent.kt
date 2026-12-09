package com.velia.velia.operation.ui.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.SearchOff
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.velia.velia.core.component.VeliaError
import com.velia.velia.core.component.VeliaLoading
import com.velia.velia.core.theme.InkVelia
import com.velia.velia.core.theme.MutedVelia
import com.velia.velia.core.theme.PurpleSoftVelia
import com.velia.velia.core.theme.PurpleVelia
import com.velia.velia.core.theme.VeliaTheme
import com.velia.velia.core.ui.LoadState
import com.velia.velia.operation.domain.model.OperationDayGroup
import com.velia.velia.operation.domain.model.OperationFilter
import com.velia.velia.operation.domain.stateflow.HistoryState

@Composable
fun HistoryContent(
    history: HistoryState,
    loadState: LoadState<Unit>,
    onQueryChange: (String) -> Unit,
    onFilterSelected: (OperationFilter) -> Unit,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier.fillMaxSize().background(Color.White)) {
        HistoryHeader(
            query = history.query,
            summary = history.summary,
            showAmounts = loadState is LoadState.Success,
            onQueryChange = onQueryChange,
        )
        OperationFilterChips(
            selected = history.filter,
            onFilterSelected = onFilterSelected,
            modifier = Modifier.padding(top = 12.dp),
        )
        Box(Modifier.fillMaxWidth().weight(1f)) {
            when (loadState) {
                LoadState.Loading -> VeliaLoading()
                is LoadState.Error -> VeliaError(loadState.message, onRetry)
                is LoadState.Success ->
                    if (history.isEmpty) HistoryEmptyState()
                    else OperationDayList(history.groups, history.accountId)
            }
        }
    }
}

@Composable
fun OperationDayList(groups: List<OperationDayGroup>, accountId: Int?, modifier: Modifier = Modifier) {
    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 24.dp, end = 24.dp, top = 8.dp, bottom = 24.dp),
    ) {
        groups.forEachIndexed { groupIndex, group ->
            item(key = "day-${group.date}") {
                DayHeader(group.label, topPadding = if (groupIndex == 0) 12.dp else 16.dp)
            }
            items(group.operations, key = { it.id }) { operation ->
                OperationRow(
                    operation = operation,
                    accountId = accountId,
                    showDivider = operation != group.operations.last(),
                )
            }
        }
    }
}

@Composable
fun HistoryEmptyState(modifier: Modifier = Modifier) {
    Column(
        modifier = modifier.fillMaxWidth().padding(horizontal = 32.dp, vertical = 40.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Box(
            modifier = Modifier.size(56.dp).background(PurpleSoftVelia, RoundedCornerShape(18.dp)),
            contentAlignment = Alignment.Center,
        ) {
            Icon(Icons.Rounded.SearchOff, contentDescription = null, tint = PurpleVelia, modifier = Modifier.size(26.dp))
        }
        Text(
            text = "Aucune opération",
            color = InkVelia,
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold, fontSize = 16.sp),
        )
        Text(
            text = "Essayez une autre recherche ou un autre filtre.",
            color = MutedVelia,
            textAlign = TextAlign.Center,
            style = MaterialTheme.typography.bodyMedium,
        )
    }
}

@Preview(heightDp = 844, widthDp = 390)
@Composable
private fun HistoryContentPreview() {
    VeliaTheme {
        HistoryContent(OperationPreviewData.history(), LoadState.Success(Unit), {}, {}, {})
    }
}

@Preview(heightDp = 600, widthDp = 390)
@Composable
private fun HistoryContentEmptyPreview() {
    VeliaTheme {
        HistoryContent(OperationPreviewData.history(query = "introuvable"), LoadState.Success(Unit), {}, {}, {})
    }
}

@Preview(heightDp = 600, widthDp = 390)
@Composable
private fun HistoryContentLoadingPreview() {
    VeliaTheme {
        HistoryContent(OperationPreviewData.emptyHistory(), LoadState.Loading, {}, {}, {})
    }
}

@Preview(heightDp = 600, widthDp = 390)
@Composable
private fun HistoryContentErrorPreview() {
    VeliaTheme {
        HistoryContent(OperationPreviewData.emptyHistory(), LoadState.Error("Serveur injoignable. Vérifiez votre connexion."), {}, {}, {})
    }
}
