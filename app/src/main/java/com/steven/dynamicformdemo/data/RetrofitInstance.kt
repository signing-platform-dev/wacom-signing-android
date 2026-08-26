package com.steven.dynamicformdemo.data

import com.jakewharton.retrofit2.converter.kotlinx.serialization.asConverterFactory
import com.steven.dynamicformdemo.BuildConfig
import com.steven.dynamicformdemo.auth.AuthSessionManager
import com.steven.dynamicformdemo.evidence.ClientProvenanceHeaders
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import retrofit2.Retrofit

object RetrofitInstance {
    val BASE_URL = BuildConfig.API_BASE_URL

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

                    // Correlation/provenance only. The cloud must derive
                    // authoritative tenant/operator identity from the token,
                    // never from these client-reported headers.
                    ClientProvenanceHeaders.headers().forEach { (name, value) ->
                        if (value.isNotBlank()) {
                            requestBuilder.header(name, value)
                        }
                    }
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
