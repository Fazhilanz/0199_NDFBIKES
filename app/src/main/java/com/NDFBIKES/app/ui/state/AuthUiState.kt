package com.ndfbikes.app.ui.state

data class AuthUiState(
    val isLoading: Boolean = false,
    val isLoggedIn: Boolean = false,
    val userRole: String? = null,
    val errorMessage: String? = null
)


