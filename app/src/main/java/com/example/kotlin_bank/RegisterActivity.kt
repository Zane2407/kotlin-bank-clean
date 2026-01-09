package com.example.kotlin_bank

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.kotlin_bank.models.OtpVerifyRequest
import com.example.kotlin_bank.models.RegisterRequest
import com.example.kotlin_bank.network.ApiClient
import com.example.kotlin_bank.network.ApiErrorParser
import com.example.kotlin_bank.network.TokenStore
import kotlinx.coroutines.launch
import retrofit2.HttpException

class RegisterActivity : AppCompatActivity() {
    private lateinit var nameInput: EditText
    private lateinit var emailInput: EditText
    private lateinit var phoneInput: EditText
    private lateinit var passwordInput: EditText
    private lateinit var confirmInput: EditText
    private lateinit var otpInput: EditText
    private lateinit var createButton: Button

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        ApiClient.init(applicationContext)
        setContentView(R.layout.sign_up)

        nameInput = findViewById(R.id.etUsername)
        emailInput = findViewById(R.id.etEmail)
        phoneInput = findViewById(R.id.etPhone)
        passwordInput = findViewById(R.id.etPassword)
        confirmInput = findViewById(R.id.etConfirmPassword)
        otpInput = findViewById(R.id.etOtp)
        createButton = findViewById(R.id.btnCreateAccount)

        findViewById<TextView>(R.id.tvGoSignIn).setOnClickListener {
            startActivity(Intent(this, LoginActivity::class.java))
            finish()
        }

        createButton.setOnClickListener { attemptRegister() }
    }

    private fun attemptRegister() {
        val fullName = nameInput.text.toString().trim()
        val email = emailInput.text.toString().trim()
        val phone = phoneInput.text.toString().trim()
        val password = passwordInput.text.toString().trim()
        val confirm = confirmInput.text.toString().trim()
        val otp = otpInput.text.toString().trim()

        if (fullName.isBlank() || email.isBlank() || phone.isBlank() || password.isBlank()) {
            Toast.makeText(this, "All fields except OTP are required.", Toast.LENGTH_SHORT).show()
            return
        }

        if (password != confirm) {
            Toast.makeText(this, "Passwords do not match.", Toast.LENGTH_SHORT).show()
            return
        }

        lifecycleScope.launch {
            createButton.isEnabled = false
            try {
                val response = ApiClient.service.register(
                    RegisterRequest(
                        fullName = fullName,
                        email = email,
                        phone = phone,
                        password = password
                    )
                )
                val token = response.accessToken
                if (token.isNullOrBlank()) {
                    Toast.makeText(this@RegisterActivity, "Registration failed.", Toast.LENGTH_SHORT).show()
                    return@launch
                }

                TokenStore.saveToken(this@RegisterActivity, token)
                if (otp.isNotBlank()) {
                    val otpResponse = ApiClient.service.verifyOtp(OtpVerifyRequest(phone, otp))
                    if (!otpResponse.success) {
                        Toast.makeText(
                            this@RegisterActivity,
                            otpResponse.message ?: "OTP verification failed.",
                            Toast.LENGTH_SHORT
                        ).show()
                        return@launch
                    }
                }

                startActivity(Intent(this@RegisterActivity, MainActivity::class.java))
                finish()
            } catch (e: HttpException) {
                Toast.makeText(this@RegisterActivity, ApiErrorParser.parse(e), Toast.LENGTH_SHORT).show()
            } catch (_: Exception) {
                Toast.makeText(this@RegisterActivity, "Registration failed.", Toast.LENGTH_SHORT).show()
            } finally {
                createButton.isEnabled = true
            }
        }
    }
}
