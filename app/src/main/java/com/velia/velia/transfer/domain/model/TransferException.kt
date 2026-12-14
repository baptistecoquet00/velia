package com.velia.velia.transfer.domain.model

sealed class TransferException(override val message: String) : Exception(message) {
    class InvalidSecretCode : TransferException("Le code secret doit contenir 6 chiffres")
    class InvalidForm(message: String) : TransferException(message)
    class NoCheckingAccount : TransferException("Aucun compte courant disponible")
}
