package com.velia.velia.notification.domain.model

import java.time.LocalDateTime

enum class TypeNotification { SECURITE, OPERATION }

data class Notification(
    val id: Int,
    val fromAccountId: Int?,
    val date: LocalDateTime,
    val type: TypeNotification,
    val titre: String,
    val message: String,
    val lue: Boolean,
)
