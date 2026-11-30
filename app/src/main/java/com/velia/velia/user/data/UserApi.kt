package com.velia.velia.user.data

import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Path

interface UserApi {
    @POST("auth/login")
    suspend fun login(@Body request: LoginRequestDto): UserDto

    @GET("users/{id}")
    suspend fun getUser(@Path("id") id: Int): UserDto
}
