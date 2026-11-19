package com.velia.velia.core.ui

/** État de chargement générique d'un écran alimenté par le réseau. */
sealed interface LoadState<out T> {
    data object Loading : LoadState<Nothing>
    data class Error(val message: String) : LoadState<Nothing>
    data class Success<T>(val data: T) : LoadState<T>
}

fun <T> Result<T>.toLoadState(): LoadState<T> = fold(
    onSuccess = { LoadState.Success(it) },
    onFailure = { LoadState.Error(it.message ?: "Une erreur est survenue") },
)
