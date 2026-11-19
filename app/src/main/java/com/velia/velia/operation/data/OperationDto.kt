package com.velia.velia.operation.data

import com.velia.velia.core.format.toLocalDateTime
import com.velia.velia.operation.domain.model.Budget
import com.velia.velia.operation.domain.model.BudgetCategory
import com.velia.velia.operation.domain.model.Operation
import com.velia.velia.operation.domain.model.OperationType
import java.math.BigDecimal
import java.time.YearMonth

data class OperationDto(
    val id: Int,
    val fromAccountId: Int?,
    val toAccountId: Int?,
    val nom: String,
    val categorie: String,
    val libelle: String,
    val montant: BigDecimal,
    val type: String,
    val date: String,
)

fun OperationDto.toDomain() = Operation(
    id = id,
    fromAccountId = fromAccountId,
    toAccountId = toAccountId,
    nom = nom,
    categorie = categorie,
    libelle = libelle,
    montant = montant,
    type = OperationType.valueOf(type),
    date = date.toLocalDateTime(),
)

data class BudgetDto(val mois: String, val plafondMensuel: BigDecimal, val categories: List<BudgetCategoryDto>)
data class BudgetCategoryDto(val categorie: String, val plafond: BigDecimal)

fun BudgetDto.toDomain() = Budget(
    mois = YearMonth.parse(mois),
    plafondMensuel = plafondMensuel,
    categories = categories.map { BudgetCategory(it.categorie, it.plafond) },
)
