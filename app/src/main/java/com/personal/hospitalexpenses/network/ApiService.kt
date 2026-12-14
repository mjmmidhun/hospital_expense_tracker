package com.personal.hospitalexpenses.network

import retrofit2.Response
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Query

interface ApiService {
    @GET("exec")
    suspend fun getInitialData(
        @Query("token") token: String,
        @Query("action") action: String = "getInitialData"
    ): Response<ApiResponse>

    @POST("exec")
    suspend fun submitExpense(
        @Body payload: ExpensePayload
    ): Response<ApiResponse>

    @POST("exec")
    suspend fun addLookup(
        @Body payload: LookupPayload
    ): Response<ApiResponse>

    @POST("exec")
    suspend fun addFinanceSource(
        @Body payload: FinancePayload
    ): Response<ApiResponse>

    companion object {
        // Paste your Apps Script Web App URL here (ending before "exec").
        private const val BASE_URL = "https://script.google.com/macros/s/AKfycbzTKHcMbgq7v5uiOXtMZA87mzF1yMed1TKOBGBLSHdVoeJ7b7wz-NMVp-op3rj9CCYNmg/"

        fun create(): ApiService {
            return Retrofit.Builder()
                .baseUrl(BASE_URL)
                .addConverterFactory(GsonConverterFactory.create())
                .build()
                .create(ApiService::class.java)
        }
    }
}
