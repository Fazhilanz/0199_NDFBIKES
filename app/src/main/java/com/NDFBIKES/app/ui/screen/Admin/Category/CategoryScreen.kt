package com.ndfbikes.app.ui.screen.Admin.Category

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import com.ndfbikes.app.ui.viewmodel.CategoryViewModel

@Composable
fun CategoryScreen(
    categoryViewModel: CategoryViewModel = viewModel()
) {

    val uiState by categoryViewModel.uiState.collectAsState()

    var selectedCategoryForProducts by remember {
        mutableStateOf<CategoryModel?>(null)
    }
    var showForm by remember { mutableStateOf(false) }
    var selectedCategory by remember { mutableStateOf<CategoryModel?>(null) }
    var categoryName by remember { mutableStateOf("") }
    var categoryToDelete by remember { mutableStateOf<CategoryModel?>(null) }

    if (selectedCategoryForProducts != null) {
        CategoryProductScreen(
            category = selectedCategoryForProducts!!,
            onBack = {
                selectedCategoryForProducts = null
            }
        )
        return
    }

    LaunchedEffect(Unit) {
        categoryViewModel.loadCategories()
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            text = "Manajemen Kategori"
        )

        Text(
            text = "Kelola kategori produk toko Anda."
        )

        Button(
            onClick = {
                selectedCategory = null
                categoryName = ""
                showForm = true
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Tambah Kategori")
        }

        uiState.errorMessage?.let {
            Text(text = "Error: $it")
        }

        uiState.successMessage?.let {
            Text(text = it)
        }

        if (uiState.isLoading) {
            CircularProgressIndicator()
        } else if (uiState.categories.isEmpty()) {
            Text("Belum ada kategori.")
        } else {
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(
                    items = uiState.categories,
                    key = { it.id }
                ) { category ->
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        elevation = CardDefaults.cardElevation(
                            defaultElevation = 2.dp
                        )
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Text(text = category.nama)

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.End
                            ) {
                                OutlinedButton(
                                    onClick = {
                                        selectedCategoryForProducts = category
                                    }
                                ) {
                                    Text("Lihat Produk")
                                }

                                Spacer(modifier = Modifier.width(8.dp))

                                OutlinedButton(
                                    onClick = {
                                        selectedCategory = category
                                        categoryName = category.nama
                                        showForm = true
                                    }
                                ) {
                                    Text("Edit")
                                }

                                Spacer(modifier = Modifier.width(8.dp))

                                TextButton(
                                    onClick = {
                                        categoryToDelete = category
                                    }
                                ) {
                                    Text("Hapus")
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    // Dialog tambah dan edit kategori
    if (showForm) {
        AlertDialog(
            onDismissRequest = {
                if (!uiState.isSaving) {
                    showForm = false
                }
            },
            title = {
                Text(
                    if (selectedCategory == null) {
                        "Tambah Kategori"
                    } else {
                        "Edit Kategori"
                    }
                )
            },
            text = {
                OutlinedTextField(
                    value = categoryName,
                    onValueChange = {
                        categoryName = it
                    },
                    label = {
                        Text("Nama Kategori")
                    },
                    singleLine = true
                )
            },
            confirmButton = {
                TextButton(
                    enabled = categoryName.isNotBlank() && !uiState.isSaving,
                    onClick = {
                        val nama = categoryName.trim()

                        if (selectedCategory == null) {
                            categoryViewModel.addCategory(nama)
                        } else {
                            categoryViewModel.updateCategory(
                                id = selectedCategory!!.id,
                                nama = nama
                            )
                        }

                        showForm = false
                    }
                ) {
                    Text("Simpan")
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        showForm = false
                    },
                    enabled = !uiState.isSaving
                ) {
                    Text("Batal")
                }
            }
        )
    }

    // Dialog konfirmasi hapus kategori
    categoryToDelete?.let { category ->
        AlertDialog(
            onDismissRequest = {
                categoryToDelete = null
            },
            title = {
                Text("Hapus Kategori")
            },
            text = {
                Text("Yakin ingin menghapus kategori ${category.nama}?")
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        categoryViewModel.deleteCategory(category.id)
                        categoryToDelete = null
                    }
                ) {
                    Text("Hapus")
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        categoryToDelete = null
                    }
                ) {
                    Text("Batal")
                }
            }
        )
    }
}
