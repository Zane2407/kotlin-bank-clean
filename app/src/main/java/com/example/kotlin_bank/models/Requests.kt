package com.example.kotlin_bank.models

import com.google.gson.annotations.SerializedName

data class LoginRequest(
    @SerializedName("phone") val phone: String,
    @SerializedName("password") val password: String
)

data class RegisterRequest(
    @SerializedName("full_name") val fullName: String,
    @SerializedName("email") val email: String,
    @SerializedName("phone") val phone: String,
    @SerializedName("password") val password: String
)

data class OtpVerifyRequest(
    @SerializedName("phone") val phone: String,
    @SerializedName("otp") val otp: String
)

data class UpdateProfileRequest(
    @SerializedName("full_name") val fullName: String? = null,
    @SerializedName("email") val email: String? = null,
    @SerializedName("phone") val phone: String? = null,
    @SerializedName("password") val password: String? = null
)

data class AmountRequest(
    @SerializedName("account_id") val accountId: Int,
    @SerializedName("amount") val amount: Double,
    @SerializedName("reference") val reference: String? = null
)

data class TransferRequest(
    @SerializedName("from_account_id") val fromAccountId: Int,
    @SerializedName("target_account") val targetAccount: String,
    @SerializedName("amount") val amount: Double,
    @SerializedName("reference") val reference: String? = null
)
