
package com.ndfbikes.app.data.repository

import com.ndfbikes.app.data.model.UserModel
import com.ndfbikes.app.data.model.UserUpdateRequest
import com.ndfbikes.app.data.remote.SupabaseConfig
import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.functions.functions
import io.github.jan.supabase.postgrest.from
import io.github.jan.supabase.postgrest.query.Columns
import io.ktor.http.Headers
import io.ktor.http.HttpHeaders

class UserRepository {

    private val supabase = SupabaseConfig.client

    suspend fun getUsers(): Result<List<UserModel>> {
        return runCatching {
            supabase
                .from("users")
                .select(
                    columns = Columns.list(
                        "id",
                        "nama",
                        "username",
                        "role",
                        "created_at"
                    )
                )
                .decodeList<UserModel>()
        }
    }

    suspend fun updateUser(
        request: UserUpdateRequest
    ): Result<Unit> {
        return runCatching {

            val accessToken = supabase.auth
                .currentSessionOrNull()
                ?.accessToken
                ?: error("Sesi login tidak ditemukan. Silakan login kembali.")

            supabase.functions.invoke(
                function = "admin-users",
                body = request,
                headers = Headers.build {
                    append(
                        HttpHeaders.Authorization,
                        "Bearer $accessToken"
                    )
                }
            )
        }
    }
}
