package com.ndfbikes.app.data.model

import kotlinx.serialization.Serializable

@Serializable
data class ProductInsertModel(
    val nama: String,
    val category_id: String? = null,
    val harga_beli: Long,
    val harga_jual: Long,
    val stok: Int,
    val stok_minimum: Int,
    val sku: String,
    val foto_url: String? = null
)