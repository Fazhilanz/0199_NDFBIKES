package com.ndfbikes.app.ui.screen

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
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
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.ndfbikes.app.ui.screen.Admin.Product.ProductScreen
import com.ndfbikes.app.ui.screen.Admin.Category.CategoryScreen
import com.ndfbikes.app.ui.screen.Admin.User.UserScreen
import com.ndfbikes.app.ui.viewmodel.ProductViewModel
import com.ndfbikes.app.ui.viewmodel.CategoryViewModel
import com.ndfbikes.app.ui.screen.Admin.Cashier.CashierScreen

@Composable
fun AdminScreen() {

    val productViewModel: ProductViewModel = viewModel()
    val categoryViewModel: CategoryViewModel = viewModel()

    val productState by productViewModel.uiState.collectAsState()
    val categoryState by categoryViewModel.uiState.collectAsState()

    val menuItems = listOf(
        "Kasir",
        "Produk",
        "Kategori",
        "Cashflow",
        "Laporan",
        "Pengguna",
        "Pengaturan"
    )

    var selectedMenu by remember {
        mutableStateOf("Kasir")
    }

    LaunchedEffect(selectedMenu) {
        if (selectedMenu != "Produk") {
            productViewModel.loadProducts()
            categoryViewModel.loadCategories()
        }
    }

    Scaffold(
        bottomBar = {
            NavigationBar {
                menuItems.forEach { menu ->
                    NavigationBarItem(
                        selected = selectedMenu == menu,
                        onClick = {
                            selectedMenu = menu
                        },
                        icon = {},
                        label = {
                            Text(menu)
                        }
                    )
                }
            }
        }
    ) { paddingValues ->

        when (selectedMenu) {
            "Kasir" -> {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(paddingValues)
                ) {
                    CashierScreen()
                }
            }

            "Produk" -> {
                ProductScreen()
            }

            "Kategori" -> {
                CategoryScreen()
            }

            "Pengguna" -> {
                UserScreen()
            }


            else -> {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(paddingValues)
                        .verticalScroll(rememberScrollState())
                        .padding(24.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {

                    Text(
                        text = "NDFBIKES",
                        fontSize = 28.sp
                    )

                    Text(
                        text = "Selamat Datang, Admin!",
                        fontSize = 22.sp
                    )

                    Text(
                        text = "Kelola toko sepeda Anda dengan mudah."
                    )

                    Text(
                        text = "Dashboard Admin"
                    )

                    SummaryCard(
                        title = "Total Produk",
                        value = if (productState.isLoading) {
                            "..."
                        } else {
                            productState.products.size.toString()
                        }
                    )

                    SummaryCard(
                        title = "Total Kategori",
                        value = if (categoryState.isLoading) {
                            "..."
                        } else {
                            categoryState.categories.size.toString()
                        }
                    )

                    SummaryCard(
                        title = "Total Transaksi",
                        value = "0"
                    )

                    SummaryCard(
                        title = "Total Pengguna",
                        value = "0"
                    )
                }
            }
        }
    }
}

@Composable
fun SummaryCard(
    title: String,
    value: String
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .height(110.dp),
        shape = RoundedCornerShape(12.dp),
        elevation = CardDefaults.cardElevation(
            defaultElevation = 4.dp
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            verticalArrangement = Arrangement.Center
        ) {
            Text(text = title)

            Text(
                text = value,
                fontSize = 24.sp
            )
        }
    }
}
