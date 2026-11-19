package com.velia.velia.core.di

import com.velia.velia.core.network.ApiClient
import com.velia.velia.core.session.MutableSessionStateFlow
import com.velia.velia.core.session.mutableSessionStateFlow
import retrofit2.Retrofit

/**
 * Dépendances partagées de l'application (injection manuelle, comme TaskFlow).
 * Chaque feature construit son propre repository à partir de [retrofit] : on n'ajoute rien ici par feature.
 */
class AppContainer(
    val retrofit: Retrofit = ApiClient.createRetrofit(),
    val session: MutableSessionStateFlow = mutableSessionStateFlow(),
)
