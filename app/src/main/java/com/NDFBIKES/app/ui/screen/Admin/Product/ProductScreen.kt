package com.ndfbikes.app.ui.screen.Admin.Product

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun ProductScreen() {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            text = "Manajemen Produk",
            fontSize = 24.sp
        )

        Text(
            text = "Kelola data produk NDFBIKES di sini."
        )

        Button(
            onClick = { }
        ) {
            Text("Tambah Produk")
        }
    }
}
