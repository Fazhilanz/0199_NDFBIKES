
package com.ndfbikes.app.ui.screen.Admin.Product

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun AddProductScreen(
    onBack: () -> Unit
) {

    var nama by remember { mutableStateOf("") }
    var sku by remember { mutableStateOf("") }
    var hargaBeli by remember { mutableStateOf("") }
    var hargaJual by remember { mutableStateOf("") }
    var stok by remember { mutableStateOf("") }
    var stokMinimum by remember { mutableStateOf("") }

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

        Spacer(modifier = Modifier.height(8.dp))

        Button(
            onClick = { },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Simpan Produk")
        }

        OutlinedButton(
            onClick = onBack,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Kembali")
        }
    }
}
