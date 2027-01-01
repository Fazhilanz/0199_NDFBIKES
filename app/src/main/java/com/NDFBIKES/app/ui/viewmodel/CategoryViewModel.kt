package com.ndfbikes.app.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ndfbikes.app.data.model.CategoryModel
import com.ndfbikes.app.data.repository.CategoryRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class CategoryUiState(
    val categories: List<CategoryModel> = emptyList(),
    val isLoading: Boolean = false,
    val errorMessage: String? = null
)

class CategoryViewModel : ViewModel() {

    private val repository = CategoryRepository()

    private val _uiState = MutableStateFlow(CategoryUiState())
    val uiState: StateFlow<CategoryUiState> = _uiState.asStateFlow()

    fun loadCategories() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(
                isLoading = true,
                errorMessage = null
            )

            repository.getCategories()
                .onSuccess { categories ->
                    _uiState.value = CategoryUiState(
                        categories = categories
                    )
                }
                .onFailure { error ->
                    _uiState.value = CategoryUiState(
                        errorMessage = error.message
                            ?: "Gagal mengambil kategori"
                    )
                }
        }
    }
}