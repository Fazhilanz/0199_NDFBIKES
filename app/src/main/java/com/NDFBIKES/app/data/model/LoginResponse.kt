package com.ndfbikes.app.data.model

import kotlinx.serialization.Serializable

@Serializable
data class LoginResponse(
    val message: String,
    val access_token: String,
    val refresh_token: String,
    val expires_in: Int,
    val token_type: String,
    val user: LoginUser
)

@Serializable
data class LoginUser(
    val id: String,
    val username: String,
    val role: String
)