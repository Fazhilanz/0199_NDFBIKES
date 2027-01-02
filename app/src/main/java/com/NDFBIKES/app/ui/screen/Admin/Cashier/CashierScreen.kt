package com.ndfbikes.app.ui.screen.Admin.Cashier

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import java.text.NumberFormat
import java.util.Locale

@Composable
fun CashierScreen(
    cashierViewModel: CashierViewModel = viewModel()
) {
    val uiState by cashierViewModel.uiState.collectAsState()

    LaunchedEffect(Unit) {
        cashierViewModel.loadProducts()
    }

    val currencyFormat = remember {
        NumberFormat.getCurrencyInstance(Locale("id", "ID"))
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Text(
            text = "Kasir / POS",
            style = MaterialTheme.typography.headlineMedium
        )

        Spacer(modifier = Modifier.height(16.dp))

        OutlinedTextField(
            value = uiState.searchQuery,
            onValueChange = cashierViewModel::updateSearchQuery,
            label = { Text("Cari nama produk...") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true
        )

        Spacer(modifier = Modifier.height(12.dp))

        Text(
            text = "Daftar Produk",
            style = MaterialTheme.typography.titleLarge
        )

        val filteredProducts = uiState.products.filter {
            it.nama.contains(uiState.searchQuery, ignoreCase = true)
        }

        if (uiState.isLoading) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator()
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
            ) {
                items(filteredProducts) { product ->
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp)
                            .clickable {
                                cashierViewModel.addToCart(product)
                            }
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp)
                        ) {
                            Text(
                                text = product.nama,
                                style = MaterialTheme.typography.titleMedium
                            )

                            Text(
                                text = currencyFormat.format(product.harga_jual)
                            )

                            Text(
                                text = "Stok: ${product.stok}"
                            )

                            Text(
                                text = "Ketuk untuk menambahkan",
                                style = MaterialTheme.typography.labelSmall
                            )
                        }
                    }
                }
            }
        }

        HorizontalDivider(
            modifier = Modifier.padding(vertical = 12.dp)
        )

        Text(
            text = "Keranjang Belanja",
            style = MaterialTheme.typography.titleLarge
        )

        if (uiState.cartItems.isEmpty()) {
            Text(
                text = "Belum ada produk di keranjang",
                modifier = Modifier.padding(vertical = 12.dp)
            )
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 180.dp)
            ) {
                items(uiState.cartItems) { item ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(
                            modifier = Modifier.weight(1f)
                        ) {
                            Text(item.nama)
                            Text(
                                currencyFormat.format(item.subtotal),
                                style = MaterialTheme.typography.bodySmall
                            )
                        }

                        IconButton(
                            onClick = {
                                cashierViewModel.updateQuantity(
                                    item.productId,
                                    item.jumlah - 1
                                )
                            }
                        ) {
                            Text("-")
                        }

                        Text(item.jumlah.toString())

                        IconButton(
                            onClick = {
                                cashierViewModel.updateQuantity(
                                    item.productId,
                                    item.jumlah + 1
                                )
                            }
                        ) {
                            Text("+")
                        }

                        TextButton(
                            onClick = {
                                cashierViewModel.removeFromCart(item.productId)
                            }
                        ) {
                            Text("Hapus")
                        }
                    }
                }
            }
        }

        HorizontalDivider(
            modifier = Modifier.padding(vertical = 8.dp)
        )

        Text(
            text = "Total: ${currencyFormat.format(uiState.total)}",
            style = MaterialTheme.typography.titleLarge
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text("Metode Pembayaran")

        Row(
            verticalAlignment = Alignment.CenterVertically
        ) {
            RadioButton(
                selected = uiState.paymentMethod == "tunai",
                onClick = {
                    cashierViewModel.updatePaymentMethod("tunai")
                }
            )
            Text("Tunai")

            Spacer(modifier = Modifier.width(16.dp))

            RadioButton(
                selected = uiState.paymentMethod == "transfer",
                onClick = {
                    cashierViewModel.updatePaymentMethod("transfer")
                }
            )
            Text("Transfer")
        }

        if (uiState.errorMessage != null) {
            Text(
                text = uiState.errorMessage!!,
                color = MaterialTheme.colorScheme.error
            )
        }

        if (uiState.successMessage != null) {
            Text(
                text = uiState.successMessage!!,
                color = MaterialTheme.colorScheme.primary
            )
        }

        Button(
            onClick = cashierViewModel::checkout,
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 8.dp),
            enabled = uiState.cartItems.isNotEmpty() &&
                    !uiState.isProcessing
        ) {
            if (uiState.isProcessing) {
                CircularProgressIndicator(
                    modifier = Modifier.size(20.dp),
                    color = MaterialTheme.colorScheme.onPrimary,
                    strokeWidth = 2.dp
                )
            } else {
                Text("Bayar Sekarang")
            }
        }
    }
}
