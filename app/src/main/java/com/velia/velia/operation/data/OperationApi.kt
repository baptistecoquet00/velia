package com.velia.velia.operation.data

import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query

interface OperationApi {
    @GET("accounts/{accountId}/operations")
    suspend fun getOperations(
        @Path("accountId") accountId: Int,
        @Query("type") type: String? = null,
        @Query("q") query: String? = null,
    ): List<OperationDto>

    @GET("users/{userId}/budget")
    suspend fun getBudget(@Path("userId") userId: Int): BudgetDto
}
