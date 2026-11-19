package com.velia.velia.account.data

import retrofit2.http.GET
import retrofit2.http.Path

interface AccountApi {
    @GET("users/{userId}/accounts")
    suspend fun getAccounts(@Path("userId") userId: Int): List<AccountDto>
}
