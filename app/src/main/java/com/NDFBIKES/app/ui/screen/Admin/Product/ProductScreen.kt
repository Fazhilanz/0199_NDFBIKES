
package com.ndfbikes.app.ui.screen.Admin.Product

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.ndfbikes.app.data.model.ProductModel
import com.ndfbikes.app.ui.viewmodel.ProductViewModel

@Composable
fun ProductScreen(
    productViewModel: ProductViewModel = viewModel()
) {
    val uiState by productViewModel.uiState.collectAsState()

    var showAddForm by remember { mutableStateOf(false) }
    var selectedProduct by remember {
        mutableStateOf<ProductModel?>(null)
    }

    LaunchedEffect(Unit) {
        productViewModel.loadProducts()
    }

    when {
        selectedProduct != null -> {
            EditProductScreen(
                product = selectedProduct!!,
                onBack = {
                    selectedProduct = null
                },
                productViewModel = productViewModel
            )
        }

        showAddForm -> {
            AddProductScreen(
                onBack = {
                    showAddForm = false
                },
                productViewModel = productViewModel
            )
        }

        else -> {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp)
            ) {
                Text(
                    text = "Manajemen Produk",
                    style = MaterialTheme.typography.headlineSmall
                )

                Spacer(modifier = Modifier.height(16.dp))

                Button(
                    onClick = {
                        showAddForm = true
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Tambah Produk")
                }

                Spacer(modifier = Modifier.height(16.dp))

                when {
                    uiState.isLoading -> {
                        CircularProgressIndicator()
                    }

                    uiState.errorMessage != null -> {
                        Text(
                            text = uiState.errorMessage ?: "Terjadi kesalahan",
                            color = MaterialTheme.colorScheme.error
                        )
                    }

                    uiState.products.isEmpty() -> {
                        Text("Belum ada produk.")
                    }

                    else -> {
                        LazyColumn(
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            items(uiState.products) { product ->
                                Card(
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(
                                        modifier = Modifier.padding(16.dp)
                                    ) {
                                        Text(
                                            product.nama,
                                            style = MaterialTheme.typography.titleMedium
                                        )

                                        Text("SKU: ${product.sku}")
                                        Text("Harga: Rp ${product.harga_jual}")
                                        Text("Stok: ${product.stok}")

                                        Spacer(
                                            modifier = Modifier.height(8.dp)
                                        )

                                        OutlinedButton(
                                            onClick = {
                                                selectedProduct = product
                                            },
                                            modifier = Modifier.fillMaxWidth()
                                        ) {
                                            Text("Edit Produk")
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
