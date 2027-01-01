package com.ndfbikes.app.data.repository

import com.ndfbikes.app.data.model.CategoryModel
import com.ndfbikes.app.data.remote.SupabaseConfig
import io.github.jan.supabase.postgrest.from

class CategoryRepository {

    private val supabase = SupabaseConfig.client

    suspend fun getCategories(): Result<List<CategoryModel>> {
        return runCatching {
            supabase.from("categories")
                .select()
                .decodeList<CategoryModel>()
        }
    }
}