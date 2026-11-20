package com.velia.velia.user.domain.model

import java.time.LocalDate

data class User(
    val id: Int,
    val nom: String,
    val prenom: String,
    val idClient: String,
    val email: String,
    val telephone: String,
    val dateNaissance: LocalDate,
    val statut: String,
)
