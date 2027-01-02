
package com.ndfbikes.app.data.repository

import com.ndfbikes.app.data.model.CategoryInsertModel
import com.ndfbikes.app.data.model.CategoryModel
import com.ndfbikes.app.data.remote.SupabaseConfig
import io.github.jan.supabase.postgrest.from

class CategoryRepository {
    private val supabase = SupabaseConfig.client

    // Mengambil semua kategori
    suspend fun getCategories(): Result<List<CategoryModel>> {
        return runCatching {
            supabase.from("categories")
                .select()
                .decodeList<CategoryModel>()
        }
    }

    // Menambahkan kategori
    suspend fun addCategory(category: CategoryInsertModel): Result<Unit> {
        return runCatching {
            supabase.from("categories").insert(category)
        }
    }

    // Mengubah kategori
    suspend fun updateCategory(
        id: String,
        category: CategoryInsertModel
    ): Result<Unit> {
        return runCatching {
            supabase.from("categories")
                .update(category) {
                    filter {
                        eq("id", id)
                    }
                }
        }
    }

    // Menghapus kategori
    suspend fun deleteCategory(id: String): Result<Unit> {
        return runCatching {
            supabase.from("categories")
                .delete {
                    filter {
                        eq("id", id)
                    }
                }
        }
    }
}
