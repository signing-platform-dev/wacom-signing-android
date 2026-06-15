package com.steven.dynamicformdemo.data

import com.jakewharton.retrofit2.converter.kotlinx.serialization.asConverterFactory
import com.steven.dynamicformdemo.auth.AuthSessionManager
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import retrofit2.Retrofit

object RetrofitInstance {

    const val BASE_URL = "http://192.168.100.14:5054/"

    private val json = Json {
        ignoreUnknownKeys = true
    }

    private val httpClient: OkHttpClient by lazy {
        OkHttpClient.Builder()
            .addInterceptor { chain ->
                val originalRequest = chain.request()
                val requestBuilder = originalRequest.newBuilder()

                val token = AuthSessionManager.getToken()

                if (!token.isNullOrBlank()) {
                    requestBuilder.addHeader(
                        "Authorization",
                        "Bearer $token"
                    )
                }

                chain.proceed(requestBuilder.build())
            }
            .build()
    }

    val api: FormApiService by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(httpClient)
            .addConverterFactory(
                json.asConverterFactory("application/json".toMediaType())
            )
            .build()
            .create(FormApiService::class.java)
    }

    fun buildSubmissionPdfUrl(submissionId: String): String {
        return BASE_URL + "api/form-submissions/$submissionId/pdf"
    }
}