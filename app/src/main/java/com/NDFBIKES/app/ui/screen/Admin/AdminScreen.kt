package com.ndfbikes.app.ui.screen

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.padding
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun AdminScreen() {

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
    ) { innerPadding ->

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(24.dp),
            horizontalAlignment = Alignment.Start,
            verticalArrangement = Arrangement.Top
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
        }
    }
}
