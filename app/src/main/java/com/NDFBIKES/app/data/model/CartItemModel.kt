package com.ndfbikes.app.data.model

data class CartItemModel(
    val productId: String,
    val nama: String,
    val hargaJual: Long,
    val stok: Int,
    val jumlah: Int
) {
    val subtotal: Long
        get() = hargaJual * jumlah
}