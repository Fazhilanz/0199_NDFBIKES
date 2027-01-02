
package com.ndfbikes.app.data.repository

import com.ndfbikes.app.data.model.UserModel
import com.ndfbikes.app.data.model.UserUpdateRequest
import com.ndfbikes.app.data.remote.SupabaseConfig
import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.functions.functions
import io.github.jan.supabase.postgrest.from
import io.github.jan.supabase.postgrest.query.Columns
import com.ndfbikes.app.data.model.UserResetPasswordRequest

class UserRepository {

    private val supabase = SupabaseConfig.client

    suspend fun getUsers(): Result<List<UserModel>> = runCatching {
        supabase.from("users").select(
            columns = Columns.list(
                "id",
                "nama",
                "username",
                "role",
                "created_at"
            )
        ).decodeList<UserModel>()
    }

    suspend fun updateUser(
        request: UserUpdateRequest
    ): Result<Unit> = runCatching {

        val session = supabase.auth.currentSessionOrNull()
            ?: error("Sesi login tidak ditemukan. Silakan login kembali.")

        check(session.accessToken.isNotBlank()) {
            "Access token tidak ditemukan. Silakan login kembali."
        }

        supabase.functions.invoke(
            function = "admin-users",
            body = request
        )
    }

    suspend fun resetPassword(
        request: UserResetPasswordRequest
    ): Result<Unit> = runCatching {

        val session = supabase.auth.currentSessionOrNull()
            ?: error("Sesi login tidak ditemukan. Silakan login kembali.")

        check(session.accessToken.isNotBlank()) {
            "Access token tidak ditemukan. Silakan login kembali."
        }

        supabase.functions.invoke(
            function = "admin-users",
            body = request
        )
    }
}
