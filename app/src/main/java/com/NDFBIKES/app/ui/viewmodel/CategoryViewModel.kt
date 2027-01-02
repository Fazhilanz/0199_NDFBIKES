
package com.ndfbikes.app.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ndfbikes.app.data.model.CategoryInsertModel
import com.ndfbikes.app.data.model.CategoryModel
import com.ndfbikes.app.data.repository.CategoryRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class CategoryUiState(
    val categories: List<CategoryModel> = emptyList(),
    val isLoading: Boolean = false,
    val isSaving: Boolean = false,
    val errorMessage: String? = null,
    val successMessage: String? = null
)

class CategoryViewModel : ViewModel() {

    private val repository = CategoryRepository()

    private val _uiState = MutableStateFlow(CategoryUiState())
    val uiState: StateFlow<CategoryUiState> = _uiState.asStateFlow()

    // Mengambil daftar kategori
    fun loadCategories() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(
                isLoading = true,
                errorMessage = null
            )

            repository.getCategories()
                .onSuccess { categories ->
                    _uiState.value = _uiState.value.copy(
                        categories = categories,
                        isLoading = false
                    )
                }
                .onFailure { error ->
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        errorMessage = error.message ?: "Gagal mengambil kategori"
                    )
                }
        }
    }

    // Menambahkan kategori
    fun addCategory(nama: String) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(
                isSaving = true,
                errorMessage = null,
                successMessage = null
            )

            repository.addCategory(CategoryInsertModel(nama = nama))
                .onSuccess {
                    refreshAfterMutation("Kategori berhasil ditambahkan")
                }
                .onFailure { error ->
                    _uiState.value = _uiState.value.copy(
                        isSaving = false,
                        errorMessage = error.message ?: "Gagal menambahkan kategori"
                    )
                }
        }
    }

    // Mengubah kategori
    fun updateCategory(id: String, nama: String) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(
                isSaving = true,
                errorMessage = null,
                successMessage = null
            )

            repository.updateCategory(
                id = id,
                category = CategoryInsertModel(nama = nama)
            )
                .onSuccess {
                    refreshAfterMutation("Kategori berhasil diperbarui")
                }
                .onFailure { error ->
                    _uiState.value = _uiState.value.copy(
                        isSaving = false,
                        errorMessage = error.message ?: "Gagal memperbarui kategori"
                    )
                }
        }
    }

    // Menghapus kategori
    fun deleteCategory(id: String) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(
                isSaving = true,
                errorMessage = null,
                successMessage = null
            )

            repository.deleteCategory(id)
                .onSuccess {
                    refreshAfterMutation("Kategori berhasil dihapus")
                }
                .onFailure { error ->
                    _uiState.value = _uiState.value.copy(
                        isSaving = false,
                        errorMessage = error.message
                            ?: "Gagal menghapus kategori. Pastikan kategori tidak digunakan produk."
                    )
                }
        }
    }

    // Memperbarui daftar setelah tambah, edit, atau hapus
    private suspend fun refreshAfterMutation(message: String) {
        repository.getCategories()
            .onSuccess { categories ->
                _uiState.value = _uiState.value.copy(
                    categories = categories,
                    isSaving = false,
                    successMessage = message
                )
            }
            .onFailure { error ->
                _uiState.value = _uiState.value.copy(
                    isSaving = false,
                    errorMessage = error.message
                        ?: "Data berubah, tetapi gagal memuat ulang kategori"
                )
            }
    }
}
