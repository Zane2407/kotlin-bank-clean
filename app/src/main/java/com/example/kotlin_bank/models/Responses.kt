package com.example.kotlin_bank.models

import com.google.gson.annotations.SerializedName

data class AuthResponse(
    @SerializedName("success") val success: Boolean,
    @SerializedName("message") val message: String? = null,
    @SerializedName("access_token") val accessToken: String? = null,
    @SerializedName("token_type") val tokenType: String? = null,
    @SerializedName("otp") val otp: String? = null,
    @SerializedName("otp_expires_in") val otpExpiresIn: Int? = null,
    @SerializedName("phone") val phone: String? = null,
    @SerializedName("user") val user: UserDto? = null
)

data class OtpVerifyResponse(
    @SerializedName("success") val success: Boolean,
    @SerializedName("message") val message: String? = null
)

data class ProfileResponse(
    @SerializedName("success") val success: Boolean,
    @SerializedName("user") val user: UserDto
)

data class UpdateProfileResponse(
    @SerializedName("success") val success: Boolean,
    @SerializedName("message") val message: String? = null,
    @SerializedName("user") val user: UserDto
)

data class UserDto(
    @SerializedName("id") val id: Int,
    @SerializedName("full_name") val fullName: String,
    @SerializedName("email") val email: String,
    @SerializedName("phone") val phone: String,
    @SerializedName("status") val status: String
)

data class AccountDto(
    @SerializedName("id") val id: Int,
    @SerializedName("user_id") val userId: Int,
    @SerializedName("account_number") val accountNumber: String,
    @SerializedName("account_type") val accountType: String,
    @SerializedName("balance") val balance: Double,
    @SerializedName("status") val status: String
)

data class TransactionDto(
    @SerializedName("id") val id: Int,
    @SerializedName("account_id") val accountId: Int,
    @SerializedName("target_account") val targetAccount: String? = null,
    @SerializedName("type") val type: String,
    @SerializedName("amount") val amount: Double,
    @SerializedName("status") val status: String,
    @SerializedName("reference") val reference: String? = null,
    @SerializedName("created_at") val createdAt: String? = null
)

data class NotificationDto(
    @SerializedName("id") val id: Int,
    @SerializedName("user_id") val userId: Int,
    @SerializedName("title") val title: String,
    @SerializedName("message") val message: String,
    @SerializedName("is_read") val isRead: Boolean,
    @SerializedName("created_at") val createdAt: String? = null
)
