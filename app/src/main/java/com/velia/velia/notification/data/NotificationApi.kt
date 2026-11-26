package com.velia.velia.notification.data

import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Path

interface NotificationApi {
    @GET("users/{userId}/notifications")
    suspend fun getNotifications(@Path("userId") userId: Int): List<NotificationDto>

    @POST("users/{userId}/notifications/read-all")
    suspend fun markAllRead(@Path("userId") userId: Int)
}
