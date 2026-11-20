package com.velia.velia.card.domain.model

import java.math.BigDecimal
import java.time.LocalDate

data class Card(
    val id: Int,
    val accountId: Int,
    val nom: String,
    val prenom: String,
    val numero: String,
    val gamme: String,
    val dateExpiration: LocalDate,
    val plafond: BigDecimal,
    val plafondUtilise: BigDecimal,
    val bloquee: Boolean,
    val paiementSansContact: Boolean,
    val paiementEnLigne: Boolean,
    val paiementEtranger: Boolean,
)
