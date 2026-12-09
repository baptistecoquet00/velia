package com.velia.velia.operation.domain.usecase

import com.velia.velia.operation.domain.model.Operation
import com.velia.velia.operation.domain.model.OperationFilter
import java.text.Normalizer
import java.util.Locale

class FilterOperationsUseCase {
    operator fun invoke(operations: List<Operation>, filter: OperationFilter, query: String): List<Operation> {
        val needle = query.normalizedForSearch()
        return operations.filter { operation ->
            (filter.type == null || operation.type == filter.type) &&
                (needle.isEmpty() || operation.searchFields().any { it.normalizedForSearch().contains(needle) })
        }
    }

    private fun Operation.searchFields() = listOf(name, label, category)
}

private val diacritics = Regex("\\p{Mn}+")

internal fun String.normalizedForSearch(): String =
    Normalizer.normalize(trim(), Normalizer.Form.NFD)
        .replace(diacritics, "")
        .lowercase(Locale.ROOT)
