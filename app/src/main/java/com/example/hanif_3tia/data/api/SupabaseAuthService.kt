package com.example.hanif_3tia.data.api

import com.example.hanif_3tia.data.model.AuthLoginRequest
import com.example.hanif_3tia.data.model.AuthResponse
import com.example.hanif_3tia.data.model.AuthSignUpRequest
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.Header
import retrofit2.http.POST

interface SupabaseAuthService {
    @POST("signup")
    suspend fun signUp(
        @Header("apikey") apiKey: String,
        @Body request: AuthSignUpRequest
    ): Response<AuthResponse>

    @POST("token?grant_type=password")
    suspend fun signInWithPassword(
        @Header("apikey") apiKey: String,
        @Body request: AuthLoginRequest
    ): Response<AuthResponse>
}
