package com.velia.velia.core.di

import com.velia.velia.core.network.ApiClient
import com.velia.velia.core.session.MutableSessionStateFlow
import com.velia.velia.core.session.mutableSessionStateFlow
import retrofit2.Retrofit

class AppContainer(
    val retrofit: Retrofit = ApiClient.createRetrofit(),
    val session: MutableSessionStateFlow = mutableSessionStateFlow(),
)
