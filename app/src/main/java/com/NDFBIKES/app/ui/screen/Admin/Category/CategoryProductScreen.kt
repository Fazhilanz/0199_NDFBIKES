package com.ndfbikes.app.ui.screen.Admin.Category

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.ndfbikes.app.data.model.CategoryModel
import com.ndfbikes.app.ui.viewmodel.ProductViewModel

@Composable
fun CategoryProductScreen(
    category: CategoryModel,
    onBack: () -> Unit,
    productViewModel: ProductViewModel = viewModel()
) {
    val uiState by productViewModel.uiState.collectAsState()

    var searchQuery by remember { mutableStateOf("") }

    LaunchedEffect(category.id) {
        productViewModel.loadProducts()
    }

    val categoryProducts = uiState.products.filter { product ->
        product.category_id == category.id &&
                (
                        product.nama.contains(searchQuery, ignoreCase = true) ||
                                product.sku.contains(searchQuery, ignoreCase = true)
                        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Button(
            onClick = onBack
        ) {
            Text("Kembali")
        }

        Spacer(modifier = Modifier.height(12.dp))

        Text(
            text = "Kategori: ${category.nama}",
            style = MaterialTheme.typography.headlineSmall
        )

        Spacer(modifier = Modifier.height(12.dp))

        OutlinedTextField(
            value = searchQuery,
            onValueChange = {
                searchQuery = it
            },
            label = {
                Text("Cari nama produk atau SKU")
            },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true
        )

        Spacer(modifier = Modifier.height(16.dp))

        when {
            uiState.isLoading -> {
                CircularProgressIndicator()
            }

            uiState.errorMessage != null -> {
                Text(
                    text = uiState.errorMessage ?: "Gagal memuat produk",
                    color = MaterialTheme.colorScheme.error
                )
            }

            categoryProducts.isEmpty() -> {
                Text(
                    if (searchQuery.isBlank()) {
                        "Belum ada produk dalam kategori ini."
                    } else {
                        "Produk tidak ditemukan."
                    }
                )
            }

            else -> {
                Text(
                    text = "Jumlah produk: ${categoryProducts.size}"
                )

                Spacer(modifier = Modifier.height(8.dp))

                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(
                        items = categoryProducts,
                        key = { it.id }
                    ) { product ->
                        Card(
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp)
                            ) {
                                Text(
                                    text = product.nama,
                                    style = MaterialTheme.typography.titleMedium
                                )

                                Text("SKU: ${product.sku}")
                                Text("Harga: Rp ${product.harga_jual}")
                                Text("Stok: ${product.stok}")
                            }
                        }
                    }
                }
            }
        }
    }
}
