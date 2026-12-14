package com.velia.velia.transfer.data

import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Path

interface TransferApi {
    @GET("users/{userId}/beneficiaries")
    suspend fun getBeneficiaries(@Path("userId") userId: Int): List<BeneficiaryDto>

    @POST("transfers")
    suspend fun sendTransfer(@Body body: NewTransferBody): TransferDto

    @GET("transfers/{id}")
    suspend fun getTransfer(@Path("id") id: Int): TransferDto
}
