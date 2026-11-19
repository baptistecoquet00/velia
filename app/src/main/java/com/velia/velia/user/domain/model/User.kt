package com.velia.velia.user.domain.model

import java.time.LocalDate

data class User(
    val id: Int,
    val nom: String,
    val prenom: String,
    val idClient: String,   // chaîne : garde les zéros de tête ("0482193755")
    val email: String,
    val telephone: String,  // chaîne : garde le 0 initial
    val dateNaissance: LocalDate,
    val statut: String,     // "Client Premium"
)
