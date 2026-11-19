package com.velia.velia.core.di

import androidx.compose.runtime.Composable
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.velia.velia.VeliaApplication

/**
 * Récupère un ViewModel construit à partir de l'[AppContainer].
 * Usage : `val vm = veliaViewModel { container -> CardViewModel(CardRepository(container.retrofit)) }`
 */
@Composable
inline fun <reified VM : ViewModel> veliaViewModel(
    key: String? = null,
    noinline create: (AppContainer) -> VM,
): VM = viewModel(
    key = key,
    factory = viewModelFactory {
        initializer { create((this[APPLICATION_KEY] as VeliaApplication).container) }
    },
)
