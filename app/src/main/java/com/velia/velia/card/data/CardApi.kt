package com.velia.velia.card.data

import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.PATCH
import retrofit2.http.Path

interface CardApi {
    @GET("users/{userId}/cards")
    suspend fun getCards(@Path("userId") userId: Int): List<CardDto>

    @PATCH("cards/{cardId}")
    suspend fun updateCard(@Path("cardId") cardId: Int, @Body body: CardPatchBody): CardDto

    @GET("cards/{cardId}/code")
    suspend fun getCode(@Path("cardId") cardId: Int): CardCodeDto
}
