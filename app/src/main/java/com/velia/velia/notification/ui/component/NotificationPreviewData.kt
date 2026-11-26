package com.velia.velia.notification.ui.component

import com.velia.velia.notification.domain.model.Notification
import com.velia.velia.notification.domain.model.NotificationType
import java.time.LocalDate

internal val previewToday: LocalDate = LocalDate.of(2026, 10, 29)

internal val previewNotifications = listOf(
    Notification(1, 5, previewToday.atTime(14, 5), NotificationType.OPERATION, "Virement reçu", "Sarah Dubois vous a envoyé 45,00 €.", read = false),
    Notification(2, null, previewToday.atTime(11, 20), NotificationType.OPERATION, "Budget Loisirs dépassé", "Vous avez dépassé votre budget de 12,40 € ce mois-ci.", read = false),
    Notification(3, null, previewToday.minusDays(1).atTime(21, 47), NotificationType.SECURITY, "Nouvelle connexion", "Connexion depuis un iPhone à Paris. Ce n'est pas vous ?", read = true),
    Notification(4, 1, LocalDate.of(2026, 10, 1).atTime(8, 0), NotificationType.OPERATION, "Relevé disponible", "Votre relevé de septembre est prêt à être consulté.", read = true),
    Notification(5, null, LocalDate.of(2026, 9, 28).atTime(10, 0), NotificationType.OPERATION, "Plafond augmenté", "Votre plafond de paiement passe à 3 000 € sur 30 jours.", read = true),
)
