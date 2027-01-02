package com.ndfbikes.app.data.model

import kotlinx.serialization.Serializable

@Serializable
data class UserUpdateRequest(
    val action: String = "update",
    val id: String,
    val nama: String,
    val username: String,
    val role: String
)