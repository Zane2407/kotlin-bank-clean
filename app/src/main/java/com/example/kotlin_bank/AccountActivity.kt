package com.example.kotlin_bank

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.kotlin_bank.models.UpdateProfileRequest
import com.example.kotlin_bank.network.ApiClient
import com.example.kotlin_bank.network.ApiErrorParser
import com.example.kotlin_bank.network.TokenStore
import kotlinx.coroutines.launch
import retrofit2.HttpException
import java.util.Locale

class AccountActivity : AppCompatActivity() {
    private lateinit var nameInput: EditText
    private lateinit var emailInput: EditText
    private lateinit var phoneInput: EditText
    private lateinit var updateButton: Button
    private lateinit var accountNumberView: TextView
    private lateinit var accountTypeView: TextView
    private lateinit var balanceView: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        ApiClient.init(applicationContext)
        if (!ensureLoggedIn()) {
            return
        }

        setContentView(R.layout.detail_acc)
        findViewById<TextView>(R.id.tvTitle).text = "Profile"

        nameInput = findViewById(R.id.etName)
        emailInput = findViewById(R.id.etEmail)
        phoneInput = findViewById(R.id.etPhone)
        updateButton = findViewById(R.id.btnEditInfo)
        accountNumberView = findViewById(R.id.tvAccountNumber)
        accountTypeView = findViewById(R.id.tvAccountType)
        balanceView = findViewById(R.id.tvBalance)

        updateButton.setOnClickListener { updateProfile() }
        setupBottomNav()
        loadProfile()
        loadAccounts()
    }

    private fun loadProfile() {
        lifecycleScope.launch {
            try {
                val profile = ApiClient.service.profile()
                nameInput.setText(profile.user.fullName)
                emailInput.setText(profile.user.email)
                phoneInput.setText(profile.user.phone)
            } catch (_: Exception) {
                Toast.makeText(this@AccountActivity, "Failed to load profile.", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun loadAccounts() {
        lifecycleScope.launch {
            try {
                val accounts = ApiClient.service.getAccounts()
                val first = accounts.firstOrNull()
                if (first != null) {
                    accountNumberView.text = first.accountNumber
                    accountTypeView.text = first.accountType
                    balanceView.text = String.format(Locale.US, "$%.2f", first.balance)
                } else {
                    Toast.makeText(this@AccountActivity, "No accounts found.", Toast.LENGTH_SHORT).show()
                }
            } catch (_: Exception) {
                Toast.makeText(this@AccountActivity, "Failed to load accounts.", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun updateProfile() {
        val fullName = nameInput.text.toString().trim()
        val email = emailInput.text.toString().trim()
        val phone = phoneInput.text.toString().trim()

        if (fullName.isBlank() && email.isBlank() && phone.isBlank()) {
            Toast.makeText(this, "Please update at least one field.", Toast.LENGTH_SHORT).show()
            return
        }

        val request = UpdateProfileRequest(
            fullName = fullName.ifBlank { null },
            email = email.ifBlank { null },
            phone = phone.ifBlank { null }
        )

        lifecycleScope.launch {
            updateButton.isEnabled = false
            try {
                val response = ApiClient.service.updateProfile(request)
                nameInput.setText(response.user.fullName)
                emailInput.setText(response.user.email)
                phoneInput.setText(response.user.phone)
                Toast.makeText(this@AccountActivity, "Profile updated.", Toast.LENGTH_SHORT).show()
            } catch (e: HttpException) {
                Toast.makeText(this@AccountActivity, ApiErrorParser.parse(e), Toast.LENGTH_SHORT).show()
            } catch (_: Exception) {
                Toast.makeText(this@AccountActivity, "Update failed.", Toast.LENGTH_SHORT).show()
            } finally {
                updateButton.isEnabled = true
            }
        }
    }

    private fun setupBottomNav() {
        findViewById<LinearLayout>(R.id.navHome).setOnClickListener {
            openActivity(MainActivity::class.java)
        }
        findViewById<LinearLayout>(R.id.navTransactions).setOnClickListener {
            openActivity(TransactionsActivity::class.java)
        }
        findViewById<LinearLayout>(R.id.navProfile).setOnClickListener { }
        findViewById<LinearLayout>(R.id.navNotifications).setOnClickListener {
            openActivity(NotificationsActivity::class.java)
        }
    }

    private fun openActivity(target: Class<*>) {
        startActivity(Intent(this, target))
    }

    private fun ensureLoggedIn(): Boolean {
        val token = TokenStore.getToken(this)
        if (token.isNullOrBlank()) {
            openActivity(LoginActivity::class.java)
            finish()
            return false
        }
        return true
    }
}
