package com.ndfbikes.app.ui.screen.Admin.Cashier

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ndfbikes.app.data.model.CartItemModel
import com.ndfbikes.app.data.model.ProductModel
import com.ndfbikes.app.data.model.TransactionRequest
import com.ndfbikes.app.data.model.TransactionRequestItem
import com.ndfbikes.app.data.repository.ProductRepository
import com.ndfbikes.app.data.repository.TransactionRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class CashierViewModel : ViewModel() {

    private val productRepository = ProductRepository()
    private val transactionRepository = TransactionRepository()

    private val _uiState = MutableStateFlow(CashierUiState())
    val uiState = _uiState.asStateFlow()

    // Mengambil daftar produk
    fun loadProducts() {
        viewModelScope.launch {
            _uiState.update {
                it.copy(isLoading = true, errorMessage = null)
            }

            productRepository.getProducts()
                .onSuccess { products ->
                    _uiState.update {
                        it.copy(
                            products = products,
                            isLoading = false
                        )
                    }
                }
                .onFailure { error ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            errorMessage = error.message
                                ?: "Gagal mengambil produk"
                        )
                    }
                }
        }
    }

    // Mengubah pencarian produk
    fun updateSearchQuery(query: String) {
        _uiState.update {
            it.copy(searchQuery = query)
        }
    }

    // Menambahkan produk ke keranjang
    fun addToCart(product: ProductModel) {
        val state = _uiState.value

        if (product.stok <= 0) {
            _uiState.update {
                it.copy(errorMessage = "Stok produk habis")
            }
            return
        }

        val existingItem = state.cartItems.find {
            it.productId == product.id
        }

        if (existingItem != null && existingItem.jumlah >= product.stok) {
            _uiState.update {
                it.copy(errorMessage = "Jumlah melebihi stok tersedia")
            }
            return
        }

        val updatedCart = if (existingItem != null) {
            state.cartItems.map {
                if (it.productId == product.id) {
                    it.copy(jumlah = it.jumlah + 1)
                } else {
                    it
                }
            }
        } else {
            state.cartItems + CartItemModel(
                productId = product.id,
                nama = product.nama,
                hargaJual = product.harga_jual,
                stok = product.stok,
                jumlah = 1
            )
        }

        _uiState.update {
            it.copy(
                cartItems = updatedCart,
                errorMessage = null
            )
        }
    }

    // Mengubah jumlah produk di keranjang
    fun updateQuantity(productId: String, jumlah: Int) {
        val item = _uiState.value.cartItems.find {
            it.productId == productId
        } ?: return

        if (jumlah > item.stok) {
            _uiState.update {
                it.copy(errorMessage = "Jumlah melebihi stok tersedia")
            }
            return
        }

        val updatedCart = if (jumlah <= 0) {
            _uiState.value.cartItems.filterNot {
                it.productId == productId
            }
        } else {
            _uiState.value.cartItems.map {
                if (it.productId == productId) {
                    it.copy(jumlah = jumlah)
                } else {
                    it
                }
            }
        }

        _uiState.update {
            it.copy(
                cartItems = updatedCart,
                errorMessage = null
            )
        }
    }

    // Menghapus produk dari keranjang
    fun removeFromCart(productId: String) {
        _uiState.update {
            it.copy(
                cartItems = it.cartItems.filterNot {
                        item -> item.productId == productId
                },
                errorMessage = null
            )
        }
    }

    // Mengosongkan keranjang
    fun clearCart() {
        _uiState.update {
            it.copy(
                cartItems = emptyList(),
                errorMessage = null
            )
        }
    }

    // Mengubah metode pembayaran
    fun updatePaymentMethod(method: String) {
        if (method !in listOf("tunai", "transfer")) return

        _uiState.update {
            it.copy(paymentMethod = method)
        }
    }

    // Memproses transaksi
    fun checkout() {
        val state = _uiState.value

        if (state.cartItems.isEmpty() || state.isProcessing) return

        if (state.paymentMethod == "tunai") {
            val received = state.cashReceived.toLongOrNull() ?: 0L

            if (received < state.total) {
                _uiState.update {
                    it.copy(
                        showConfirmation = false,
                        errorMessage = "Uang pembayaran masih kurang"
                    )
                }
                return
            }
        }

        val request = TransactionRequest(
            metode = state.paymentMethod,
            items = state.cartItems.map {
                TransactionRequestItem(
                    productId = it.productId,
                    jumlah = it.jumlah
                )
            }
        )

        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    isProcessing = true,
                    showConfirmation = false,
                    errorMessage = null,
                    successMessage = null
                )
            }

            transactionRepository.createTransaction(request)
                .onSuccess { transactionId ->
                    _uiState.update {
                        it.copy(
                            cartItems = emptyList(),
                            cashReceived = "",
                            isProcessing = false,
                            successMessage = "Transaksi berhasil disimpan. ID: $transactionId"
                        )
                    }
                    loadProducts()
                }
                .onFailure { error ->
                    _uiState.update {
                        it.copy(
                            isProcessing = false,
                            errorMessage = error.message
                                ?: "Transaksi gagal diproses"
                        )
                    }
                }
        }
    }

    //input uang di terima

    fun updateCashReceived(amount: String) {
        if (amount.isNotEmpty() && amount.any { !it.isDigit() }) return

        _uiState.update {
            it.copy(
                cashReceived = amount,
                errorMessage = null
            )
        }
    }

    //dialog konfirmasi

    fun showCheckoutConfirmation() {
        val state = _uiState.value

        if (state.cartItems.isEmpty()) {
            _uiState.update {
                it.copy(errorMessage = "Keranjang masih kosong")
            }
            return
        }

        if (state.paymentMethod == "tunai") {
            val received = state.cashReceived.toLongOrNull() ?: 0L

            if (received < state.total) {
                _uiState.update {
                    it.copy(errorMessage = "Uang pembayaran masih kurang")
                }
                return
            }
        }

        _uiState.update {
            it.copy(
                showConfirmation = true,
                errorMessage = null
            )
        }
    }

    fun dismissCheckoutConfirmation() {
        _uiState.update {
            it.copy(showConfirmation = false)
        }
    }
}
