package com.example.kotlin_bank.network

import com.google.gson.Gson
import retrofit2.HttpException

data class ErrorResponse(
    val message: String? = null,
    val error: String? = null,
    val errors: Map<String, List<String>>? = null
)

object ApiErrorParser {
    private val gson = Gson()

    fun parse(exception: HttpException): String {
        val rawBody = exception.response()?.errorBody()?.string()
        if (rawBody.isNullOrBlank()) {
            return "Request failed (${exception.code()})"
        }

        return try {
            val parsed = gson.fromJson(rawBody, ErrorResponse::class.java)
            parsed.message
                ?: parsed.error
                ?: parsed.errors?.values?.firstOrNull()?.firstOrNull()
                ?: "Request failed (${exception.code()})"
        } catch (_: Exception) {
            "Request failed (${exception.code()})"
        }
    }
}
