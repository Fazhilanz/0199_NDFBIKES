package com.ndfbikes.app.data.repository

import com.ndfbikes.app.data.model.UserModel
import com.ndfbikes.app.data.remote.SupabaseConfig
import io.github.jan.supabase.postgrest.from

class UserRepository {

    private val supabase = SupabaseConfig.client

    suspend fun getUsers(): Result<List<UserModel>> {
        return runCatching {
            supabase
                .from("users")
                .select(
                    columns = io.github.jan.supabase.postgrest.query.Columns.list(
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
}