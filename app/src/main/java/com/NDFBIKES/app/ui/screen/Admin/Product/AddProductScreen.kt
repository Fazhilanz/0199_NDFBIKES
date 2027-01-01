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

@Composable
fun AddProductScreen(
    onBack: () -> Unit,
    productViewModel: ProductViewModel
) {
    var nama by remember { mutableStateOf("") }
    var sku by remember { mutableStateOf("") }
    var hargaBeli by remember { mutableStateOf("") }
    var hargaJual by remember { mutableStateOf("") }
    var stok by remember { mutableStateOf("") }
    var stokMinimum by remember { mutableStateOf("") }

    val uiState by productViewModel.uiState.collectAsState()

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

        OutlinedTextField(
            value = hargaBeli,
            onValueChange = { hargaBeli = it },
            label = { Text("Harga Beli") },
            modifier = Modifier.fillMaxWidth()
        )

        OutlinedTextField(
            value = hargaJual,
            onValueChange = { hargaJual = it },
            label = { Text("Harga Jual") },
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
                    sku = sku.trim(),
                    harga_beli = hargaBeli.toLongOrNull() ?: 0L,
                    harga_jual = hargaJual.toLongOrNull() ?: 0L,
                    stok = stok.toIntOrNull() ?: 0,
                    stok_minimum = stokMinimum.toIntOrNull() ?: 0
                )

                productViewModel.addProduct(product)
            },
            enabled = !uiState.isSaving,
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