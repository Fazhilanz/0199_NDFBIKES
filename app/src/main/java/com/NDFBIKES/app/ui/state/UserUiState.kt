package com.ndfbikes.app.ui.state

import com.ndfbikes.app.data.model.UserModel

data class UserUiState(
    val users: List<UserModel> = emptyList(),
    val isLoading: Boolean = false,
    val isSaving: Boolean = false,
    val errorMessage: String? = null,
    val successMessage: String? = null
)