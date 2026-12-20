package com.example.hanif_3tia.data.api

import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

object RetrofitClient {
    const val PROJECT_URL = "https://oxdpimixdngxfadjuzqc.supabase.co"
    const val BASE_REST_URL = "$PROJECT_URL/rest/v1/"
    const val BASE_AUTH_URL = "$PROJECT_URL/auth/v1/"
    const val API_KEY = "sb_publishable_GGmarHD7d7sCayLi2wInLQ_KY5uBXoF"

    val authService: SupabaseAuthService by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_AUTH_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(SupabaseAuthService::class.java)
    }

    val apiService: BangboApiService by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_REST_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(BangboApiService::class.java)
    }
}
