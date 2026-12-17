package com.example.syncspace.network

import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Response
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.Body
import retrofit2.http.POST

interface SyncSpaceApiService {
    @POST("api/v1/auth/register")
    suspend fun register(@Body request: RegisterRequest): Response<AuthResponse>

    @POST("api/v1/auth/login")
    suspend fun login(@Body request: LoginRequest): Response<AuthResponse>
}

object RetrofitClient {
    private const val USE_MOCK = false

    private const val BASE_URL = "http://10.68.109.253:8080/"

    private val loggingInterceptor = HttpLoggingInterceptor().apply {
        level = HttpLoggingInterceptor.Level.BODY
    }

    private val httpClient = OkHttpClient.Builder()
        .addInterceptor(loggingInterceptor)
        .build()

    private val realApiService: SyncSpaceApiService by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(httpClient)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(SyncSpaceApiService::class.java)
    }

    private val mockApiService: SyncSpaceApiService = object : SyncSpaceApiService {
        override suspend fun register(request: RegisterRequest): Response<AuthResponse> {
            return Response.success(
                AuthResponse(
                    token = "mock-token",
                    userId = 1L,
                    name = request.name,
                    email = request.email
                )
            )
        }

        override suspend fun login(request: LoginRequest): Response<AuthResponse> {
            val derivedName = request.email.trim().substringBefore("@").ifBlank { "Username" }
            return Response.success(
                AuthResponse(
                    token = "mock-token",
                    userId = 1L,
                    name = derivedName,
                    email = request.email
                )
            )
        }
    }

    val apiService: SyncSpaceApiService
        get() = if (USE_MOCK) mockApiService else realApiService
}
