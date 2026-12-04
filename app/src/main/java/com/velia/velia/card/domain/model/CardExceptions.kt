package com.velia.velia.card.domain.model

class CardBlockedException : Exception("Débloquez votre carte pour modifier ses options de paiement.")

class NoCardException : Exception("Aucune carte n'est associée à votre compte.")
