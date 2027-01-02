package com.ndfbikes.app.ui.screen.Admin.Cashier

import com.ndfbikes.app.data.model.CartItemModel
import com.ndfbikes.app.data.model.ProductModel

data class CashierUiState(
    val products: List<ProductModel> = emptyList(),
    val cartItems: List<CartItemModel> = emptyList(),
    val searchQuery: String = "",
    val paymentMethod: String = "tunai",
    val cashReceived: String = "",
    val showConfirmation: Boolean = false,
    val isLoading: Boolean = false,
    val isProcessing: Boolean = false,
    val errorMessage: String? = null,
    val successMessage: String? = null
) {
    val total: Long
        get() = cartItems.sumOf { it.subtotal }

    val change: Long
        get() = (cashReceived.toLongOrNull() ?: 0L) - total
}
