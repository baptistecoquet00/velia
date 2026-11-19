package com.velia.velia.card.domain.model

import java.math.BigDecimal
import java.time.LocalDate

/** Le code secret n'est pas dans le modèle : il est demandé à la volée ("Voir code"). */
data class Card(
    val id: Int,
    val accountId: Int,
    val nom: String,
    val prenom: String,
    val numero: String,           // 16 chiffres, à masquer par défaut
    val gamme: String,            // "Premium"
    val dateExpiration: LocalDate,
    val plafond: BigDecimal,      // plafond de paiement sur 30 jours
    val plafondUtilise: BigDecimal,
    val bloquee: Boolean,
    val paiementSansContact: Boolean,
    val paiementEnLigne: Boolean,
    val paiementEtranger: Boolean,
)
