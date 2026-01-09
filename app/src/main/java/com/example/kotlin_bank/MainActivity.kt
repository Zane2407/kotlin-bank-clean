package com.example.kotlin_bank

import android.content.Intent
import android.os.Bundle
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.kotlin_bank.models.AccountDto
import com.example.kotlin_bank.network.ApiClient
import com.example.kotlin_bank.network.TokenStore
import kotlinx.coroutines.launch
import java.util.Locale

class MainActivity : AppCompatActivity() {
    private var accounts: List<AccountDto> = emptyList()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        ApiClient.init(applicationContext)

        if (!ensureLoggedIn()) {
            return
        }

        setContentView(R.layout.mainpage)
        findViewById<TextView>(R.id.tvTitle).text = "Home"

        findViewById<LinearLayout>(R.id.actionTransfer).setOnClickListener {
            openActivity(TransactionsActivity::class.java)
        }
        findViewById<LinearLayout>(R.id.actionDeposit).setOnClickListener {
            openActivity(TransactionsActivity::class.java)
        }
        findViewById<LinearLayout>(R.id.actionWithdraw).setOnClickListener {
            openActivity(TransactionsActivity::class.java)
        }
        findViewById<LinearLayout>(R.id.actionHistory).setOnClickListener {
            openActivity(TransactionsActivity::class.java)
        }

        setupBottomNav()
        loadAccounts()
    }

    private fun setupBottomNav() {
        findViewById<LinearLayout>(R.id.navHome).setOnClickListener { }
        findViewById<LinearLayout>(R.id.navTransactions).setOnClickListener {
            openActivity(TransactionsActivity::class.java)
        }
        findViewById<LinearLayout>(R.id.navProfile).setOnClickListener {
            openActivity(AccountActivity::class.java)
        }
        findViewById<LinearLayout>(R.id.navNotifications).setOnClickListener {
            openActivity(NotificationsActivity::class.java)
        }
    }

    private fun loadAccounts() {
        lifecycleScope.launch {
            try {
                accounts = ApiClient.service.getAccounts()
                val first = accounts.firstOrNull()
                if (first != null) {
                    val balanceText = String.format(Locale.US, "$%.2f", first.balance)
                    findViewById<TextView>(R.id.tvTotalBalance).text = balanceText
                    findViewById<TextView>(R.id.tvAccountNumberHome).text =
                        "Account - ${first.accountNumber}"
                } else {
                    Toast.makeText(this@MainActivity, "No accounts found.", Toast.LENGTH_SHORT).show()
                }
            } catch (e: Exception) {
                Toast.makeText(this@MainActivity, "Failed to load accounts.", Toast.LENGTH_SHORT).show()
            }
        }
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

    private fun openActivity(target: Class<*>) {
        startActivity(Intent(this, target))
    }
}
