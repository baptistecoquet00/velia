package com.velia.velia.core.network

import retrofit2.HttpException
import java.io.IOException
import kotlin.coroutines.cancellation.CancellationException

/** Exécute un appel réseau et traduit les erreurs en message lisible pour l'utilisateur. */
suspend fun <T> safeApiCall(block: suspend () -> T): Result<T> = try {
    Result.success(block())
} catch (e: CancellationException) {
    throw e
} catch (e: HttpException) {
    Result.failure(ApiException(e.code(), e.response()?.errorBody()?.string().extractError() ?: "Erreur serveur (${e.code()})"))
} catch (e: IOException) {
    Result.failure(ApiException(null, "Serveur injoignable. Vérifiez votre connexion."))
}

class ApiException(val code: Int?, override val message: String) : Exception(message)

private fun String?.extractError(): String? =
    this?.let { Regex("\"error\"\\s*:\\s*\"([^\"]*)\"").find(it)?.groupValues?.get(1) }
