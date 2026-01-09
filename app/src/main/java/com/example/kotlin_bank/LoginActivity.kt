package com.example.kotlin_bank

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.kotlin_bank.models.LoginRequest
import com.example.kotlin_bank.models.OtpVerifyRequest
import com.example.kotlin_bank.network.ApiClient
import com.example.kotlin_bank.network.ApiErrorParser
import com.example.kotlin_bank.network.TokenStore
import kotlinx.coroutines.launch
import retrofit2.HttpException

class LoginActivity : AppCompatActivity() {
    private lateinit var phoneInput: EditText
    private lateinit var passwordInput: EditText
    private lateinit var otpInput: EditText
    private lateinit var signInButton: Button

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        ApiClient.init(applicationContext)
        setContentView(R.layout.sign_in)

        phoneInput = findViewById(R.id.etUsername)
        passwordInput = findViewById(R.id.etPassword)
        otpInput = findViewById(R.id.etOtp)
        signInButton = findViewById(R.id.btnSignIn)

        findViewById<TextView>(R.id.tvGoSignUp).setOnClickListener {
            startActivity(Intent(this, RegisterActivity::class.java))
        }

        signInButton.setOnClickListener { attemptLogin() }
    }

    private fun attemptLogin() {
        val phone = phoneInput.text.toString().trim()
        val password = passwordInput.text.toString().trim()
        val otp = otpInput.text.toString().trim()

        if (phone.isBlank() || password.isBlank()) {
            Toast.makeText(this, "Phone and password are required.", Toast.LENGTH_SHORT).show()
            return
        }

        lifecycleScope.launch {
            signInButton.isEnabled = false
            try {
                val response = ApiClient.service.login(LoginRequest(phone, password))
                val token = response.accessToken
                if (token.isNullOrBlank()) {
                    Toast.makeText(this@LoginActivity, "Login failed.", Toast.LENGTH_SHORT).show()
                    return@launch
                }

                TokenStore.saveToken(this@LoginActivity, token)
                if (otp.isNotBlank()) {
                    val otpResponse = ApiClient.service.verifyOtp(OtpVerifyRequest(phone, otp))
                    if (!otpResponse.success) {
                        Toast.makeText(
                            this@LoginActivity,
                            otpResponse.message ?: "OTP verification failed.",
                            Toast.LENGTH_SHORT
                        ).show()
                        return@launch
                    }
                }

                startActivity(Intent(this@LoginActivity, MainActivity::class.java))
                finish()
            } catch (e: HttpException) {
                Toast.makeText(this@LoginActivity, ApiErrorParser.parse(e), Toast.LENGTH_SHORT).show()
            } catch (_: Exception) {
                Toast.makeText(this@LoginActivity, "Login failed.", Toast.LENGTH_SHORT).show()
            } finally {
                signInButton.isEnabled = true
            }
        }
    }
}
