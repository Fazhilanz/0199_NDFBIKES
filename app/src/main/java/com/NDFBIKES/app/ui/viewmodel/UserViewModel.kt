package com.ndfbikes.app.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ndfbikes.app.data.repository.UserRepository
import com.ndfbikes.app.ui.state.UserUiState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import com.ndfbikes.app.data.model.UserUpdateRequest
import com.ndfbikes.app.data.model.UserResetPasswordRequest

class UserViewModel : ViewModel() {

    private val repository = UserRepository()

    private val _uiState = MutableStateFlow(UserUiState())
    val uiState: StateFlow<UserUiState> = _uiState.asStateFlow()

    fun loadUsers() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(
                isLoading = true,
                errorMessage = null
            )

            repository.getUsers()
                .onSuccess { users ->
                    _uiState.value = _uiState.value.copy(
                        users = users,
                        isLoading = false
                    )
                }
                .onFailure { error ->
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        errorMessage = error.message ?: "Gagal mengambil data pengguna."
                    )
                }
        }
    }

    fun updateUser(
        request: UserUpdateRequest
    ) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(
                isSaving = true,
                errorMessage = null,
                successMessage = null
            )

            repository.updateUser(request)
                .onSuccess {
                    val result = repository.getUsers()

                    _uiState.value = _uiState.value.copy(
                        users = result.getOrDefault(_uiState.value.users),
                        isSaving = false,
                        successMessage = "Data pengguna berhasil diperbarui.",
                        errorMessage = result.exceptionOrNull()?.message
                    )
                }
                .onFailure { error ->
                    _uiState.value = _uiState.value.copy(
                        isSaving = false,
                        errorMessage = error.message ?: "Gagal memperbarui pengguna."
                    )
                }
        }
    }

    fun resetPassword(request: UserResetPasswordRequest) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(
                isSaving = true,
                errorMessage = null,
                successMessage = null
            )

            repository.resetPassword(request)
                .onSuccess {
                    _uiState.value = _uiState.value.copy(
                        isSaving = false,
                        successMessage = "Password kasir berhasil direset."
                    )
                }
                .onFailure { error ->
                    _uiState.value = _uiState.value.copy(
                        isSaving = false,
                        errorMessage = error.message
                            ?: "Gagal mereset password kasir."
                    )
                }
        }
    }
}