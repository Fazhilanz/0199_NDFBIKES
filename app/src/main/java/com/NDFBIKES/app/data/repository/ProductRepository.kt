package com.ndfbikes.app.data.repository

import com.ndfbikes.app.data.model.ProductModel
import com.ndfbikes.app.data.remote.SupabaseConfig
import io.github.jan.supabase.postgrest.from

class ProductRepository {

    private val supabase = SupabaseConfig.client

    suspend fun getProducts(): Result<List<ProductModel>> {
        return runCatching {
            supabase
                .from("products")
                .select()
                .decodeList<ProductModel>()
        }
    }
}