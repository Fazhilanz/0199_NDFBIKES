package com.ndfbikes.app.ui.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ndfbikes.app.data.repository.AuthRepository
import com.ndfbikes.app.ui.state.AuthUiState
import kotlinx.coroutines.launch

class AuthViewModel : ViewModel() {

    private val authRepository = AuthRepository()

    // Menyimpan kondisi tampilan login
    var uiState by mutableStateOf(AuthUiState())
        private set

    // Menjalankan proses login
    fun login(username: String, password: String) {
        viewModelScope.launch {

            uiState = uiState.copy(
                isLoading = true,
                errorMessage = null
            )

            val result = authRepository.login(username, password)

            uiState = result.fold(
                onSuccess = {
                    uiState.copy(
                        isLoading = false,
                        isLoggedIn = true,
                        userRole = it.user.role,
                        errorMessage = null
                    )
                },
                onFailure = { error ->
                    uiState.copy(
                        isLoading = false,
                        isLoggedIn = false,
                        errorMessage = error.message ?: "Login gagal"
                    )
                }
            )
        }
    }

    // Menjalankan proses logout
    fun logout() {
        viewModelScope.launch {
            val result = authRepository.logout()

            if (result.isSuccess) {
                uiState = AuthUiState()
            }
        }
    }
}
