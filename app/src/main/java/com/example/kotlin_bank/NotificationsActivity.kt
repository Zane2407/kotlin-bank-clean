package com.example.kotlin_bank

import android.content.Intent
import android.os.Bundle
import android.widget.LinearLayout
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.Toolbar
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.kotlin_bank.adapters.NotificationAdapter
import com.example.kotlin_bank.network.ApiClient
import com.example.kotlin_bank.network.TokenStore
import kotlinx.coroutines.launch

class NotificationsActivity : AppCompatActivity() {
    private val adapter = NotificationAdapter { notification ->
        if (!notification.isRead) {
            lifecycleScope.launch {
                try {
                    ApiClient.service.markNotificationRead(notification.id)
                    loadNotifications()
                } catch (_: Exception) {
                    Toast.makeText(this@NotificationsActivity, "Failed to mark read.", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        ApiClient.init(applicationContext)
        if (!ensureLoggedIn()) {
            return
        }

        setContentView(R.layout.notification_bar)
        findViewById<Toolbar>(R.id.toolbar).title = "Notifications"

        val recycler = findViewById<RecyclerView>(R.id.notification_list)
        recycler.layoutManager = LinearLayoutManager(this)
        recycler.adapter = adapter

        setupBottomNav()
        loadNotifications()
    }

    private fun loadNotifications() {
        lifecycleScope.launch {
            try {
                val notifications = ApiClient.service.getNotifications()
                adapter.submitList(notifications)
            } catch (_: Exception) {
                Toast.makeText(this@NotificationsActivity, "Failed to load notifications.", Toast.LENGTH_SHORT).show()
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
        findViewById<LinearLayout>(R.id.navProfile).setOnClickListener {
            openActivity(AccountActivity::class.java)
        }
        findViewById<LinearLayout>(R.id.navNotifications).setOnClickListener { }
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
