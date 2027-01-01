package com.ndfbikes.app.data.model

import kotlinx.serialization.Serializable

@Serializable
data class CategoryModel(
    val id: String,
    val nama: String
)