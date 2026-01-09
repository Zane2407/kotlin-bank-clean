package com.example.kotlin_bank

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.Toolbar
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.kotlin_bank.adapters.TransactionAdapter
import com.example.kotlin_bank.models.AccountDto
import com.example.kotlin_bank.models.AmountRequest
import com.example.kotlin_bank.models.TransferRequest
import com.example.kotlin_bank.network.ApiClient
import com.example.kotlin_bank.network.ApiErrorParser
import com.example.kotlin_bank.network.TokenStore
import kotlinx.coroutines.launch
import retrofit2.HttpException

class TransactionsActivity : AppCompatActivity() {
    private val adapter = TransactionAdapter()
    private var accounts: List<AccountDto> = emptyList()

    private lateinit var recipientInput: EditText
    private lateinit var transferAmountInput: EditText
    private lateinit var depositAccountInput: EditText
    private lateinit var depositAmountInput: EditText
    private lateinit var withdrawAccountInput: EditText
    private lateinit var withdrawAmountInput: EditText
    private lateinit var transferButton: Button
    private lateinit var depositButton: Button
    private lateinit var withdrawButton: Button

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        ApiClient.init(applicationContext)
        if (!ensureLoggedIn()) {
            return
        }

        setContentView(R.layout.activity_transaction)
        findViewById<Toolbar>(R.id.toolbar).title = "Transactions"

        recipientInput = findViewById(R.id.etRecipient)
        transferAmountInput = findViewById(R.id.etTransferAmount)
        depositAccountInput = findViewById(R.id.etDepositAccount)
        depositAmountInput = findViewById(R.id.etDepositAmount)
        withdrawAccountInput = findViewById(R.id.etWithdrawAccount)
        withdrawAmountInput = findViewById(R.id.etWithdrawAmount)
        transferButton = findViewById(R.id.btnTransfer)
        depositButton = findViewById(R.id.btnDeposit)
        withdrawButton = findViewById(R.id.btnWithdraw)

        val recycler = findViewById<RecyclerView>(R.id.rvTransactions)
        recycler.layoutManager = LinearLayoutManager(this)
        recycler.adapter = adapter

        setupBottomNav()
        setupActions()
        loadAccounts()
        loadTransactions()
    }

    private fun setupActions() {
        transferButton.setOnClickListener { handleTransfer() }
        depositButton.setOnClickListener { handleDeposit() }
        withdrawButton.setOnClickListener { handleWithdraw() }
    }

    private fun loadAccounts() {
        lifecycleScope.launch {
            try {
                accounts = ApiClient.service.getAccounts()
                val first = accounts.firstOrNull()
                if (first != null) {
                    if (depositAccountInput.text.isNullOrBlank()) {
                        depositAccountInput.setText(first.accountNumber)
                    }
                    if (withdrawAccountInput.text.isNullOrBlank()) {
                        withdrawAccountInput.setText(first.accountNumber)
                    }
                }
            } catch (_: Exception) {
                Toast.makeText(this@TransactionsActivity, "Failed to load accounts.", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun loadTransactions() {
        lifecycleScope.launch {
            try {
                val transactions = ApiClient.service.getTransactions()
                adapter.submitList(transactions)
            } catch (_: Exception) {
                Toast.makeText(this@TransactionsActivity, "Failed to load transactions.", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun handleTransfer() {
        val targetAccount = recipientInput.text.toString().trim()
        val amount = transferAmountInput.text.toString().trim().toDoubleOrNull()
        val sourceAccountId = accounts.firstOrNull()?.id

        if (sourceAccountId == null) {
            Toast.makeText(this, "No account available for transfer.", Toast.LENGTH_SHORT).show()
            return
        }
        if (targetAccount.isBlank() || amount == null || amount <= 0) {
            Toast.makeText(this, "Recipient and amount are required.", Toast.LENGTH_SHORT).show()
            return
        }

        lifecycleScope.launch {
            transferButton.isEnabled = false
            try {
                ApiClient.service.transfer(
                    TransferRequest(
                        fromAccountId = sourceAccountId,
                        targetAccount = targetAccount,
                        amount = amount
                    )
                )
                Toast.makeText(this@TransactionsActivity, "Transfer completed.", Toast.LENGTH_SHORT).show()
                recipientInput.text.clear()
                transferAmountInput.text.clear()
                loadTransactions()
            } catch (e: HttpException) {
                Toast.makeText(this@TransactionsActivity, ApiErrorParser.parse(e), Toast.LENGTH_SHORT).show()
            } catch (_: Exception) {
                Toast.makeText(this@TransactionsActivity, "Transfer failed.", Toast.LENGTH_SHORT).show()
            } finally {
                transferButton.isEnabled = true
            }
        }
    }

    private fun handleDeposit() {
        val accountNumber = depositAccountInput.text.toString().trim()
        val amount = depositAmountInput.text.toString().trim().toDoubleOrNull()
        val account = accounts.firstOrNull { it.accountNumber == accountNumber }

        if (account == null) {
            Toast.makeText(this, "Account number not found.", Toast.LENGTH_SHORT).show()
            return
        }
        if (amount == null || amount <= 0) {
            Toast.makeText(this, "Deposit amount is required.", Toast.LENGTH_SHORT).show()
            return
        }

        lifecycleScope.launch {
            depositButton.isEnabled = false
            try {
                ApiClient.service.deposit(AmountRequest(accountId = account.id, amount = amount))
                Toast.makeText(this@TransactionsActivity, "Deposit completed.", Toast.LENGTH_SHORT).show()
                depositAccountInput.text.clear()
                depositAmountInput.text.clear()
                loadTransactions()
            } catch (e: HttpException) {
                Toast.makeText(this@TransactionsActivity, ApiErrorParser.parse(e), Toast.LENGTH_SHORT).show()
            } catch (_: Exception) {
                Toast.makeText(this@TransactionsActivity, "Deposit failed.", Toast.LENGTH_SHORT).show()
            } finally {
                depositButton.isEnabled = true
            }
        }
    }

    private fun handleWithdraw() {
        val accountNumber = withdrawAccountInput.text.toString().trim()
        val amount = withdrawAmountInput.text.toString().trim().toDoubleOrNull()
        val account = accounts.firstOrNull { it.accountNumber == accountNumber }

        if (account == null) {
            Toast.makeText(this, "Account number not found.", Toast.LENGTH_SHORT).show()
            return
        }
        if (amount == null || amount <= 0) {
            Toast.makeText(this, "Withdraw amount is required.", Toast.LENGTH_SHORT).show()
            return
        }

        lifecycleScope.launch {
            withdrawButton.isEnabled = false
            try {
                ApiClient.service.withdraw(AmountRequest(accountId = account.id, amount = amount))
                Toast.makeText(this@TransactionsActivity, "Withdraw completed.", Toast.LENGTH_SHORT).show()
                withdrawAccountInput.text.clear()
                withdrawAmountInput.text.clear()
                loadTransactions()
            } catch (e: HttpException) {
                Toast.makeText(this@TransactionsActivity, ApiErrorParser.parse(e), Toast.LENGTH_SHORT).show()
            } catch (_: Exception) {
                Toast.makeText(this@TransactionsActivity, "Withdraw failed.", Toast.LENGTH_SHORT).show()
            } finally {
                withdrawButton.isEnabled = true
            }
        }
    }

    private fun setupBottomNav() {
        findViewById<LinearLayout>(R.id.navHome).setOnClickListener {
            openActivity(MainActivity::class.java)
        }
        findViewById<LinearLayout>(R.id.navTransactions).setOnClickListener { }
        findViewById<LinearLayout>(R.id.navProfile).setOnClickListener {
            openActivity(AccountActivity::class.java)
        }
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
