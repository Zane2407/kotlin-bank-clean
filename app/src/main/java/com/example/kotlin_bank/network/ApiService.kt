package com.example.kotlin_bank.network

import com.example.kotlin_bank.models.AccountDto
import com.example.kotlin_bank.models.AuthResponse
import com.example.kotlin_bank.models.LoginRequest
import com.example.kotlin_bank.models.NotificationDto
import com.example.kotlin_bank.models.OtpVerifyRequest
import com.example.kotlin_bank.models.OtpVerifyResponse
import com.example.kotlin_bank.models.ProfileResponse
import com.example.kotlin_bank.models.RegisterRequest
import com.example.kotlin_bank.models.TransactionDto
import com.example.kotlin_bank.models.TransferRequest
import com.example.kotlin_bank.models.UpdateProfileRequest
import com.example.kotlin_bank.models.UpdateProfileResponse
import com.example.kotlin_bank.models.AmountRequest
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.PATCH
import retrofit2.http.POST
import retrofit2.http.Path
import retrofit2.http.Query

interface ApiService {
    @POST("register")
    suspend fun register(@Body request: RegisterRequest): AuthResponse

    @POST("login")
    suspend fun login(@Body request: LoginRequest): AuthResponse

    @POST("otp/verify")
    suspend fun verifyOtp(@Body request: OtpVerifyRequest): OtpVerifyResponse

    @GET("me")
    suspend fun profile(): ProfileResponse

    @PATCH("me")
    suspend fun updateProfile(@Body request: UpdateProfileRequest): UpdateProfileResponse

    @GET("accounts")
    suspend fun getAccounts(): List<AccountDto>

    @GET("transactions")
    suspend fun getTransactions(@Query("account_id") accountId: Int? = null): List<TransactionDto>

    @POST("transactions/deposit")
    suspend fun deposit(@Body request: AmountRequest): TransactionDto

    @POST("transactions/withdraw")
    suspend fun withdraw(@Body request: AmountRequest): TransactionDto

    @POST("transactions/transfer")
    suspend fun transfer(@Body request: TransferRequest): TransactionDto

    @GET("notifications")
    suspend fun getNotifications(): List<NotificationDto>

    @PATCH("notifications/{id}/read")
    suspend fun markNotificationRead(@Path("id") notificationId: Int): NotificationDto
}
