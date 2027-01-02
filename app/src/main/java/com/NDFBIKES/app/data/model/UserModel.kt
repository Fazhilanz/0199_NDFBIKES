package com.ndfbikes.app.data.model

import kotlinx.serialization.Serializable

@Serializable
data class UserModel(
    val id: String,
    val nama: String,
    val username: String,
    val role: String,
    val created_at: String? = null
)