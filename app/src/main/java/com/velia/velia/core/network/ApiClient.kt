package com.velia.velia.core.network

import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

object ApiClient {
    /** Mock serveur (Documents/velia-mock-server) vu depuis l'émulateur. Contrat : docs/api.md */
    const val BASE_URL = "http://10.0.2.2:3000/"

    fun createRetrofit(baseUrl: String = BASE_URL): Retrofit = Retrofit.Builder()
        .baseUrl(baseUrl)
        .addConverterFactory(GsonConverterFactory.create())
        .build()
}
