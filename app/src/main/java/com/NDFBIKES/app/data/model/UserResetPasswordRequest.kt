package com.ndfbikes.app.data.model

import kotlinx.serialization.Serializable

@Serializable
data class UserResetPasswordRequest(
    val action: String,
    val id: String,
    val password: String
)
