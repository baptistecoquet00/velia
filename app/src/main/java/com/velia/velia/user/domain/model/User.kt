package com.velia.velia.user.domain.model

import java.math.BigDecimal
import java.util.Date

data class User(
    val id: Int,
    val firstname : String,
    val lastname: String,
    val idClient: String,
    val email: String,
    val phone: BigDecimal,
    val dateOfBirth : Date,
)


data class CreationUser(
    val firstname : String,
    val lastname: String,
    val phone: BigDecimal,
    val email: String,
    val dateOfBirth : Date,
)