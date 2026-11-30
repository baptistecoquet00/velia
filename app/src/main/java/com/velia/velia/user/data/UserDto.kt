package com.velia.velia.user.data

import com.velia.velia.core.format.toLocalDate
import com.velia.velia.user.domain.model.User

data class LoginRequestDto(
    val clientId: String,
    val secretCode: String,
)

data class UserDto(
    val id: Int,
    val lastName: String,
    val firstName: String,
    val clientId: String,
    val email: String,
    val phone: String,
    val birthDate: String,
    val status: String,
)

fun UserDto.toDomain() = User(
    id = id,
    lastName = lastName,
    firstName = firstName,
    clientId = clientId,
    email = email,
    phone = phone,
    birthDate = birthDate.toLocalDate(),
    status = status,
)
