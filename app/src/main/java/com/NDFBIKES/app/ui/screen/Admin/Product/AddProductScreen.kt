package com.ndfbikes.app.ui.screen.Admin.Product

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.ndfbikes.app.data.model.ProductInsertModel
import com.ndfbikes.app.ui.viewmodel.ProductViewModel
import com.ndfbikes.app.ui.viewmodel.CategoryViewModel
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.input.OffsetMapping
import androidx.compose.ui.text.input.TransformedText
import androidx.compose.ui.text.input.VisualTransformation

@OptIn(ExperimentalMaterial3Api::class)
@Composable

fun AddProductScreen(
    onBack: () -> Unit,
    productViewModel: ProductViewModel,
    categoryViewModel: CategoryViewModel = viewModel()
) {
    var nama by remember { mutableStateOf("") }
    var sku by remember { mutableStateOf("") }
    var hargaBeli by remember { mutableStateOf("") }
    var hargaJual by remember { mutableStateOf("") }
    var stok by remember { mutableStateOf("") }
    var stokMinimum by remember { mutableStateOf("") }

    var selectedCategoryId by remember { mutableStateOf<String?>(null) }
    var expanded by remember { mutableStateOf(false) }

    val uiState by productViewModel.uiState.collectAsState()
    val categoryState by categoryViewModel.uiState.collectAsState()

    LaunchedEffect(uiState.successMessage) {
        if (uiState.successMessage != null) {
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
            text = "Tambah Produk",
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
                    ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded)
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
            onValueChange = { hargaBeli = it.filter { char -> char.isDigit() } },
            label = { Text("Harga Beli") },
            visualTransformation = ThousandSeparatorTransformation(),
            modifier = Modifier.fillMaxWidth()
        )

        OutlinedTextField(
            value = hargaJual,
            onValueChange = { hargaJual = it.filter { char -> char.isDigit() } },
            label = { Text("Harga Jual") },
            visualTransformation = ThousandSeparatorTransformation(),
            modifier = Modifier.fillMaxWidth()
        )

        OutlinedTextField(
            value = stok,
            onValueChange = { stok = it },
            label = { Text("Stok") },
            modifier = Modifier.fillMaxWidth()
        )

        OutlinedTextField(
            value = stokMinimum,
            onValueChange = { stokMinimum = it },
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
                val product = ProductInsertModel(
                    nama = nama.trim(),
                    category_id = selectedCategoryId,
                    sku = sku.trim(),
                    harga_beli = hargaBeli.filter { it.isDigit() }.toLongOrNull() ?: 0L,
                    harga_jual = hargaJual.filter { it.isDigit() }.toLongOrNull() ?: 0L,
                    stok = stok.toIntOrNull() ?: 0,
                    stok_minimum = stokMinimum.toIntOrNull() ?: 0
                )

                productViewModel.addProduct(product)
            },
            enabled = !uiState.isSaving &&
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
                Text("Simpan Produk")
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


class ThousandSeparatorTransformation : VisualTransformation {

    override fun filter(text: AnnotatedString): TransformedText {
        val original = text.text.filter { it.isDigit() }

        val formatted = original
            .reversed()
            .chunked(3)
            .joinToString(".")
            .reversed()

        val offsetMapping = object : OffsetMapping {

            override fun originalToTransformed(offset: Int): Int {
                val safeOffset = offset.coerceIn(0, original.length)

                val separators = if (safeOffset == 0) {
                    0
                } else {
                    (safeOffset - 1) / 3
                }

                return (safeOffset + separators).coerceAtMost(formatted.length)
            }

            override fun transformedToOriginal(offset: Int): Int {
                val safeOffset = offset.coerceIn(0, formatted.length)

                return formatted
                    .take(safeOffset)
                    .count { it.isDigit() }
                    .coerceAtMost(original.length)
            }
        }

        return TransformedText(
            AnnotatedString(formatted),
            offsetMapping
        )
    }
}
