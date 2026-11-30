package com.velia.velia.user.data

import com.velia.velia.core.network.safeApiCall
import com.velia.velia.user.domain.model.User

class RemoteUserRepository(private val api: UserApi) : UserRepository {
    override suspend fun login(clientId: String, secretCode: String): Result<User> =
        safeApiCall { api.login(LoginRequestDto(clientId, secretCode)).toDomain() }

    override suspend fun getUser(id: Int): Result<User> =
        safeApiCall { api.getUser(id).toDomain() }
}
