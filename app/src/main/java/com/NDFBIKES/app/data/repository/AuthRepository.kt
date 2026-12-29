package com.ndfbikes.app.data.repository

import com.ndfbikes.app.data.remote.SupabaseConfig
import io.github.jan.supabase.auth.providers.builtin.Email
import io.github.jan.supabase.auth.auth

class AuthRepository {

    private val supabase = SupabaseConfig.client

    companion object {
        private const val USER_EMAIL_DOMAIN = "ndfbikes.app"
    }

    // Login menggunakan username dan password
    suspend fun login(
        username: String,
        password: String
    ): Result<Unit> {
        return runCatching {
            val email = "${username.trim().lowercase()}@$USER_EMAIL_DOMAIN"

            supabase.auth.signInWith(Email) {
                this.email = email
                this.password = password
            }
        }
    }

    // Logout dari akun yang sedang aktif
    suspend fun logout(): Result<Unit> {
        return runCatching {
            supabase.auth.signOut()
        }
    }
}