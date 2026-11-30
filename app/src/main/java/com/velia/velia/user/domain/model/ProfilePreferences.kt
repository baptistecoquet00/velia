package com.velia.velia.user.domain.model

data class ProfilePreferences(
    val notifications: Boolean = true,
    val faceId: Boolean = true,
)
