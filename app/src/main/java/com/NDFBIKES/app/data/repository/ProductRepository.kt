package com.ndfbikes.app.data.repository

import com.ndfbikes.app.data.model.ProductInsertModel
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

    //tambah produk baru
    suspend fun addProduct(product: ProductInsertModel): Result<Unit>{
        return runCatching {
            supabase.from("products")
                .insert(product)
        }
    }
     suspend fun updateProduct(
         id: String,
         product: ProductInsertModel
     ): Result<Unit> {
         return runCatching {
             supabase.from("products")
                 .update(product) {
                     filter {
                         eq("id", id)
                     }
                 }
         }
     }
}

