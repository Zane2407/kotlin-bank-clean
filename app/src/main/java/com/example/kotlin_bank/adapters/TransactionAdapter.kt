package com.example.kotlin_bank.adapters

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.kotlin_bank.R
import com.example.kotlin_bank.models.TransactionDto
import java.util.Locale

class TransactionAdapter : RecyclerView.Adapter<TransactionAdapter.TransactionViewHolder>() {
    private val items = mutableListOf<TransactionDto>()

    fun submitList(transactions: List<TransactionDto>) {
        items.clear()
        items.addAll(transactions)
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): TransactionViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_transaction, parent, false)
        return TransactionViewHolder(view)
    }

    override fun onBindViewHolder(holder: TransactionViewHolder, position: Int) {
        holder.bind(items[position])
    }

    override fun getItemCount(): Int = items.size

    class TransactionViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val tvType: TextView = itemView.findViewById(R.id.tvType)
        private val tvDate: TextView = itemView.findViewById(R.id.tvDate)
        private val tvAmount: TextView = itemView.findViewById(R.id.tvAmount)

        fun bind(item: TransactionDto) {
            val typeLabel = when (item.type.lowercase(Locale.US)) {
                "deposit" -> "Deposit"
                "withdraw" -> "Withdraw"
                "transfer" -> "Transfer to ${item.targetAccount ?: "account"}"
                else -> item.type
            }

            val amountPrefix = when (item.type.lowercase(Locale.US)) {
                "deposit" -> "+"
                else -> "-"
            }

            tvType.text = typeLabel
            tvDate.text = item.createdAt?.take(10) ?: "N/A"
            tvAmount.text = String.format(Locale.US, "%s $%.2f", amountPrefix, item.amount)
        }
    }
}
