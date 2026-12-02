package com.example.data.remote

import com.example.data.model.InventoryItemEntity
import com.example.data.model.TransactionEntity
import com.example.data.model.UserEntity
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Query

/**
 * Clean REST API contract ready to bind to a Node.js / Spring / Firebase Cloud Functions backend.
 */
interface AyamBackendApi {
    @POST("auth/otp/send")
    suspend fun sendOtp(@Query("mobile") mobile: String): Map<String, String>

    @POST("auth/otp/verify")
    suspend fun verifyOtp(
        @Query("mobile") mobile: String,
        @Query("otp") otp: String
    ): UserEntity

    @GET("inventory")
    suspend fun fetchInventory(): List<InventoryItemEntity>

    @POST("transactions")
    suspend fun syncTransaction(@Body transaction: TransactionEntity): TransactionEntity
}
