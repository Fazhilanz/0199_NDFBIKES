package com.ndfbikes.app.data.repository

import com.ndfbikes.app.BuildConfig
import com.ndfbikes.app.data.model.LoginRequest
import com.ndfbikes.app.data.model.LoginResponse
import com.ndfbikes.app.data.remote.SupabaseConfig
import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.auth.user.UserSession
import io.github.jan.supabase.functions.functions
import io.ktor.http.Headers
import io.ktor.http.HttpHeaders
import io.ktor.client.call.body

class AuthRepository {

    private val supabase = SupabaseConfig.client

    // Login menggunakan username dan password
    suspend fun login(
        username: String,
        password: String
    ): Result<LoginResponse> {
        return runCatching {

            val response = supabase.functions.invoke(
                function = "username-login",
                body = LoginRequest(
                    username = username,
                    password = password
                ),
                headers = Headers.build {
                    append(
                        HttpHeaders.Authorization,
                        "Bearer ${BuildConfig.SUPABASE_PUBLISHABLE_KEY}"
                    )
                }
            )

            val loginResponse = response.body<LoginResponse>()

            supabase.auth.importSession(
                UserSession(
                    accessToken = loginResponse.access_token,
                    refreshToken = loginResponse.refresh_token,
                    expiresIn = loginResponse.expires_in.toLong(),
                    tokenType = loginResponse.token_type,
                    user = null
                )
            )
            loginResponse
        }
    }

    // Logout dari akun yang sedang aktif
    suspend fun logout(): Result<Unit> {
        return runCatching {
            supabase.auth.signOut()
        }
    }
}