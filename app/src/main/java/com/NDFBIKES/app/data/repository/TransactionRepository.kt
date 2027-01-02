package com.ndfbikes.app.data.repository

import com.ndfbikes.app.data.model.TransactionRequest
import com.ndfbikes.app.data.remote.SupabaseConfig
import io.github.jan.supabase.postgrest.rpc
import io.github.jan.supabase.postgrest.postgrest

class TransactionRepository {

    private val supabase = SupabaseConfig.client

    suspend fun createTransaction(
        request: TransactionRequest
    ): Result<String> = runCatching {

        supabase.postgrest.rpc(
            function = "create_transaction",
            parameters = request
        ).decodeAs<String>()
    }
}