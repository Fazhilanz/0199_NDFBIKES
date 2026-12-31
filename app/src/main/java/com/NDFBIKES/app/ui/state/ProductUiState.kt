
package com.ndfbikes.app.ui.state

import com.ndfbikes.app.data.model.ProductModel

data class ProductUiState(
    val products: List<ProductModel> = emptyList(),
    val isLoading: Boolean = false,
    val errorMessage: String? = null
)
