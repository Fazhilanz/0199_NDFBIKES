package com.ndfbikes.app.data.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class TransactionRequest(
    @SerialName("p_metode")
    val metode: String,

    @SerialName("p_items")
    val items: List<TransactionRequestItem>
)

@Serializable
data class TransactionRequestItem(
    @SerialName("product_id")
    val productId: String,

    @SerialName("jumlah")
    val jumlah: Int
)