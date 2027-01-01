package com.ndfbikes.app.data.model

import kotlinx.serialization.Serializable
import java.util.AbstractQueue

@Serializable
data class ProductModel(
    val id: String,
    val nama: String,
    val category_id: String? = null,
    val harga_beli: Long,
    val harga_jual: Long,
    val stok: Int,
    val stok_minimun: Int,
    val sku: String,
    val foto_url: String? = null

)










