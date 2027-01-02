package com.ndfbikes.app.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ndfbikes.app.data.model.ProductInsertModel
import com.ndfbikes.app.data.repository.ProductRepository
import com.ndfbikes.app.ui.state.ProductUiState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class ProductViewModel : ViewModel() {

    private val repository = ProductRepository()

    private val _uiState = MutableStateFlow(ProductUiState())
    val uiState: StateFlow<ProductUiState> = _uiState.asStateFlow()

    // Mengambil seluruh produk
    fun loadProducts() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(
                isLoading = true,
                errorMessage = null
            )

            val result = repository.getProducts()

            result.onSuccess { products ->
                _uiState.value = _uiState.value.copy(
                    products = products,
                    isLoading = false
                )
            }.onFailure { error ->
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    errorMessage = error.message ?: "Gagal mengambil data produk"
                )
            }
        }
    }

    // Menyimpan produk baru
    fun addProduct(product: ProductInsertModel) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(
                isSaving = true,
                errorMessage = null,
                successMessage = null
            )

            val result = repository.addProduct(product)

            result.onSuccess {
                val refreshResult = repository.getProducts()

                _uiState.value = _uiState.value.copy(
                    products = refreshResult.getOrDefault(_uiState.value.products),
                    isSaving = false,
                    successMessage = "Produk berhasil ditambahkan!"
                )
            }.onFailure { error ->
                _uiState.value = _uiState.value.copy(
                    isSaving = false,
                    errorMessage = error.message ?: "Gagal menyimpan produk"
                )
            }
        }
    }

    // Mengubah produk
    fun updateProduct(
        id: String,
        product: ProductInsertModel
    ) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(
                isSaving = true,
                errorMessage = null,
                successMessage = null
            )

            val result = repository.updateProduct(id, product)

            result.onSuccess {
                val refreshResult = repository.getProducts()

                _uiState.value = _uiState.value.copy(
                    products = refreshResult.getOrDefault(_uiState.value.products),
                    isSaving = false,
                    successMessage = "Produk berhasil diperbarui!"
                )
            }.onFailure { error ->
                _uiState.value = _uiState.value.copy(
                    isSaving = false,
                    errorMessage = error.message ?: "Gagal memperbarui produk"
                )
            }
        }
    }
}