package com.velia.velia.user.domain.model

import java.time.LocalDate

data class User(
    val id: Int,
    val lastName: String,
    val firstName: String,
    val clientId: String,
    val email: String,
    val phone: String,
    val birthDate: LocalDate,
    val status: String,
)
