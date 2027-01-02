
package com.ndfbikes.app.ui.screen.Admin.Product

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.ndfbikes.app.data.model.ProductModel
import com.ndfbikes.app.data.model.ProductInsertModel
import com.ndfbikes.app.ui.viewmodel.ProductViewModel
import com.ndfbikes.app.ui.viewmodel.CategoryViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditProductScreen(
    product: ProductModel,
    onBack: () -> Unit,
    productViewModel: ProductViewModel,
    categoryViewModel: CategoryViewModel = viewModel()
) {
    var nama by remember(product.id) {
        mutableStateOf(product.nama)
    }

    var sku by remember(product.id) {
        mutableStateOf(product.sku)
    }

    var hargaBeli by remember(product.id) {
        mutableStateOf(product.harga_beli.toString())
    }

    var hargaJual by remember(product.id) {
        mutableStateOf(product.harga_jual.toString())
    }

    var stok by remember(product.id) {
        mutableStateOf(product.stok.toString())
    }

    var stokMinimum by remember(product.id) {
        mutableStateOf(product.stok_minimum.toString())
    }

    var selectedCategoryId by remember(product.id) {
        mutableStateOf(product.category_id)
    }

    var expanded by remember {
        mutableStateOf(false)
    }

    val uiState by productViewModel.uiState.collectAsState()
    val categoryState by categoryViewModel.uiState.collectAsState()

    var saveRequested by remember { mutableStateOf(false) }

    LaunchedEffect(uiState.successMessage, saveRequested) {
        if (saveRequested && uiState.successMessage != null) {
            onBack()
        }
    }

    LaunchedEffect(Unit) {
        categoryViewModel.loadCategories()
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = "Edit Produk",
            style = MaterialTheme.typography.headlineSmall
        )

        OutlinedTextField(
            value = nama,
            onValueChange = { nama = it },
            label = { Text("Nama Produk") },
            modifier = Modifier.fillMaxWidth()
        )

        OutlinedTextField(
            value = sku,
            onValueChange = { sku = it },
            label = { Text("SKU") },
            modifier = Modifier.fillMaxWidth()
        )

        // Dropdown kategori
        ExposedDropdownMenuBox(
            expanded = expanded,
            onExpandedChange = { expanded = !expanded }
        ) {
            val selectedCategory = categoryState.categories
                .find { it.id == selectedCategoryId }

            OutlinedTextField(
                value = selectedCategory?.nama ?: "",
                onValueChange = {},
                readOnly = true,
                label = { Text("Kategori") },
                placeholder = { Text("Pilih kategori") },
                trailingIcon = {
                    ExposedDropdownMenuDefaults.TrailingIcon(
                        expanded = expanded
                    )
                },
                modifier = Modifier
                    .menuAnchor()
                    .fillMaxWidth()
            )

            ExposedDropdownMenu(
                expanded = expanded,
                onDismissRequest = { expanded = false }
            ) {
                categoryState.categories.forEach { category ->
                    DropdownMenuItem(
                        text = { Text(category.nama) },
                        onClick = {
                            selectedCategoryId = category.id
                            expanded = false
                        }
                    )
                }
            }
        }

        if (categoryState.isLoading) {
            CircularProgressIndicator()
        }

        if (categoryState.errorMessage != null) {
            Text(
                text = categoryState.errorMessage ?: "",
                color = MaterialTheme.colorScheme.error
            )
        }

        OutlinedTextField(
            value = hargaBeli,
            onValueChange = {
                hargaBeli = it.filter { char -> char.isDigit() }
            },
            label = { Text("Harga Beli") },
            visualTransformation = ThousandSeparatorTransformation(),
            modifier = Modifier.fillMaxWidth()
        )

        OutlinedTextField(
            value = hargaJual,
            onValueChange = {
                hargaJual = it.filter { char -> char.isDigit() }
            },
            label = { Text("Harga Jual") },
            visualTransformation = ThousandSeparatorTransformation(),
            modifier = Modifier.fillMaxWidth()
        )

        OutlinedTextField(
            value = stok,
            onValueChange = {
                stok = it.filter { char -> char.isDigit() }
            },
            label = { Text("Stok") },
            modifier = Modifier.fillMaxWidth()
        )

        OutlinedTextField(
            value = stokMinimum,
            onValueChange = {
                stokMinimum = it.filter { char -> char.isDigit() }
            },
            label = { Text("Stok Minimum") },
            modifier = Modifier.fillMaxWidth()
        )

        if (uiState.errorMessage != null) {
            Text(
                text = uiState.errorMessage ?: "",
                color = MaterialTheme.colorScheme.error
            )
        }

        if (uiState.successMessage != null) {
            Text(
                text = uiState.successMessage ?: "",
                color = MaterialTheme.colorScheme.primary
            )
        }

        Button(
            onClick = {
                saveRequested = true
                val updatedProduct = ProductInsertModel(
                    nama = nama.trim(),
                    category_id = selectedCategoryId,
                    sku = sku.trim(),
                    harga_beli = hargaBeli.toLongOrNull() ?: 0L,
                    harga_jual = hargaJual.toLongOrNull() ?: 0L,
                    stok = stok.toIntOrNull() ?: 0,
                    stok_minimum = stokMinimum.toIntOrNull() ?: 0,
                    foto_url = product.foto_url
                )

                productViewModel.updateProduct(
                    id = product.id,
                    product = updatedProduct
                )
            },
            enabled = !uiState.isSaving &&
                    nama.isNotBlank() &&
                    sku.isNotBlank() &&
                    selectedCategoryId != null &&
                    categoryState.categories.isNotEmpty(),
            modifier = Modifier.fillMaxWidth()
        ) {
            if (uiState.isSaving) {
                CircularProgressIndicator(
                    modifier = Modifier.size(20.dp),
                    strokeWidth = 2.dp
                )
            } else {
                Text("Simpan Perubahan")
            }
        }

        OutlinedButton(
            onClick = onBack,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Kembali")
        }
    }
}
