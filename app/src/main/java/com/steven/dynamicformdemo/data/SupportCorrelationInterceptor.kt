package com.steven.dynamicformdemo.data

import okhttp3.Interceptor
import okhttp3.Response
import java.util.UUID

/**
 * Stage 5 correlation boundary for Android -> Cloud calls.
 *
 * This interceptor adds only an opaque support identifier. It never logs request
 * or response bodies, Authorization headers, form answers, PDFs or signature
 * evidence. The Cloud echoes the same valid identifier in X-Correlation-ID, so
 * operators can join Android-originated traffic to Cloud structured logs.
 */
class SupportCorrelationInterceptor : Interceptor {
    override fun intercept(chain: Interceptor.Chain): Response {
        val originalRequest = chain.request()
        val supplied = originalRequest.header(HEADER_NAME)
        val requestCorrelationId = if (isAcceptableCorrelationId(supplied)) {
            supplied!!
        } else {
            newCorrelationId()
        }

        val request = originalRequest.newBuilder()
            .header(HEADER_NAME, requestCorrelationId)
            .build()

        val response = chain.proceed(request)
        val returned = response.header(HEADER_NAME)
        SupportCorrelationState.record(
            if (isAcceptableCorrelationId(returned)) returned!! else requestCorrelationId
        )

        return response
    }

    companion object {
        const val HEADER_NAME = "X-Correlation-ID"
        private const val MIN_LENGTH = 8
        private const val MAX_LENGTH = 128

        fun isAcceptableCorrelationId(value: String?): Boolean {
            if (value.isNullOrBlank() || value.length !in MIN_LENGTH..MAX_LENGTH) {
                return false
            }

            return value.all { character ->
                character in 'A'..'Z' ||
                    character in 'a'..'z' ||
                    character in '0'..'9' ||
                    character == '.' ||
                    character == '_' ||
                    character == '-' ||
                    character == ':'
            }
        }

        fun newCorrelationId(): String = UUID.randomUUID().toString().replace("-", "")
    }
}

/**
 * Holds only the most recent opaque support code returned by Cloud. It is not
 * authentication state and must never be treated as proof of identity or access.
 */
object SupportCorrelationState {
    @Volatile
    private var lastCorrelationId: String? = null

    fun record(correlationId: String) {
        if (SupportCorrelationInterceptor.isAcceptableCorrelationId(correlationId)) {
            lastCorrelationId = correlationId
        }
    }

    fun latest(): String? = lastCorrelationId

    internal fun clearForTest() {
        lastCorrelationId = null
    }
}
