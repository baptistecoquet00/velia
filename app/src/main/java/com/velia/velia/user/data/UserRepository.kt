package com.velia.velia.user.data

import com.velia.velia.user.domain.model.User

interface UserRepository {
    suspend fun login(clientId: String, secretCode: String): Result<User>
    suspend fun getUser(id: Int): Result<User>
}
