
package com.ndfbikes.app.ui.screen.Admin.User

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
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.ndfbikes.app.data.model.UserUpdateRequest
import com.ndfbikes.app.ui.viewmodel.UserViewModel
import com.ndfbikes.app.data.model.UserResetPasswordRequest

@Composable
fun UserScreen(
    userViewModel: UserViewModel = viewModel()
) {
    val uiState by userViewModel.uiState.collectAsState()

    var selectedUserId by remember { mutableStateOf<String?>(null) }
    var editNama by remember { mutableStateOf("") }
    var editUsername by remember { mutableStateOf("") }
    var editRole by remember { mutableStateOf("kasir") }
    var selectedUserForReset by remember { mutableStateOf<String?>(null) }
    var newPassword by remember { mutableStateOf("") }
    var confirmPassword by remember { mutableStateOf("") }

    LaunchedEffect(Unit) {
        userViewModel.loadUsers()
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text("Manajemen Pengguna")
        Text("Kelola akun admin dan kasir NDFBIKES.")

        uiState.errorMessage?.let {
            Text("Error: $it")
        }

        uiState.successMessage?.let {
            Text(it)
        }

        if (uiState.isLoading) {
            CircularProgressIndicator()
        } else if (uiState.users.isEmpty()) {
            Text("Belum ada pengguna.")
        } else {
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(
                    items = uiState.users,
                    key = { it.id }
                ) { user ->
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
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(user.nama)
                            Text("Username: ${user.username}")
                            Text("Role: ${user.role}")

                            if (user.role == "kasir") {
                                Row {
                                    OutlinedButton(
                                        onClick = {
                                            selectedUserId = user.id
                                            editNama = user.nama
                                            editUsername = user.username
                                            editRole = user.role
                                        }
                                    ) {
                                        Text("Edit")
                                    }

                                    Spacer(modifier = Modifier.width(8.dp))

                                    OutlinedButton(
                                        onClick = {
                                            selectedUserForReset = user.id
                                            newPassword = ""
                                            confirmPassword = ""
                                        }
                                    ) {
                                        Text("Reset Password")
                                    }
                                }
                            }

                            if (selectedUserForReset != null) {
                                AlertDialog(
                                    onDismissRequest = {
                                        if (!uiState.isSaving) {
                                            selectedUserForReset = null
                                        }
                                    },
                                    title = {
                                        Text("Reset Password Kasir")
                                    },
                                    text = {
                                        Column(
                                            verticalArrangement = Arrangement.spacedBy(12.dp)
                                        ) {
                                            OutlinedTextField(
                                                value = newPassword,
                                                onValueChange = { newPassword = it },
                                                label = { Text("Password Baru") },
                                                singleLine = true,
                                                modifier = Modifier.fillMaxWidth()
                                            )

                                            OutlinedTextField(
                                                value = confirmPassword,
                                                onValueChange = { confirmPassword = it },
                                                label = { Text("Konfirmasi Password") },
                                                singleLine = true,
                                                modifier = Modifier.fillMaxWidth()
                                            )

                                            if (newPassword.isNotEmpty() && newPassword.length < 8) {
                                                Text("Password minimal 8 karakter.")
                                            }

                                            if (confirmPassword.isNotEmpty() &&
                                                newPassword != confirmPassword
                                            ) {
                                                Text("Konfirmasi password tidak cocok.")
                                            }
                                        }
                                    },
                                    confirmButton = {
                                        Button(
                                            enabled = !uiState.isSaving &&
                                                    newPassword.length >= 8 &&
                                                    newPassword == confirmPassword,
                                            onClick = {
                                                userViewModel.resetPassword(
                                                    UserResetPasswordRequest(
                                                        action = "reset_password",
                                                        id = selectedUserForReset!!,
                                                        password = newPassword
                                                    )
                                                )
                                                selectedUserForReset = null
                                            }
                                        ) {
                                            if (uiState.isSaving) {
                                                CircularProgressIndicator()
                                            } else {
                                                Text("Simpan Password")
                                            }
                                        }
                                    },
                                    dismissButton = {
                                        TextButton(
                                            enabled = !uiState.isSaving,
                                            onClick = {
                                                selectedUserForReset = null
                                            }
                                        ) {
                                            Text("Batal")
                                        }
                                    }
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    if (selectedUserId != null) {
        AlertDialog(
            onDismissRequest = {
                if (!uiState.isSaving) {
                    selectedUserId = null
                }
            },
            title = {
                Text("Edit Data Kasir")
            },
            text = {
                Column(
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    OutlinedTextField(
                        value = editNama,
                        onValueChange = { editNama = it },
                        label = { Text("Nama") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedTextField(
                        value = editUsername,
                        onValueChange = {
                            editUsername = it.lowercase().trim()
                        },
                        label = { Text("Username") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    enabled = !uiState.isSaving &&
                            editNama.isNotBlank() &&
                            editUsername.isNotBlank(),
                    onClick = {
                        userViewModel.updateUser(
                            UserUpdateRequest(
                                action = "update",
                                id = selectedUserId!!,
                                nama = editNama.trim(),
                                username = editUsername.trim(),
                                role = editRole
                            )
                        )
                        selectedUserId = null
                    }
                ) {
                    if (uiState.isSaving) {
                        CircularProgressIndicator()
                    } else {
                        Text("Simpan")
                    }
                }
            },
            dismissButton = {
                TextButton(
                    enabled = !uiState.isSaving,
                    onClick = {
                        selectedUserId = null
                    }
                ) {
                    Text("Batal")
                }
            }
        )
    }
}
