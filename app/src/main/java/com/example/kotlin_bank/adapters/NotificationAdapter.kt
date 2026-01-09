package com.example.kotlin_bank.adapters

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.kotlin_bank.R
import com.example.kotlin_bank.models.NotificationDto

class NotificationAdapter(
    private val onClick: (NotificationDto) -> Unit
) : RecyclerView.Adapter<NotificationAdapter.NotificationViewHolder>() {
    private val items = mutableListOf<NotificationDto>()

    fun submitList(notifications: List<NotificationDto>) {
        items.clear()
        items.addAll(notifications)
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): NotificationViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.notification_list_item, parent, false)
        return NotificationViewHolder(view, onClick)
    }

    override fun onBindViewHolder(holder: NotificationViewHolder, position: Int) {
        holder.bind(items[position])
    }

    override fun getItemCount(): Int = items.size

    class NotificationViewHolder(
        itemView: View,
        private val onClick: (NotificationDto) -> Unit
    ) : RecyclerView.ViewHolder(itemView) {
        private val title: TextView = itemView.findViewById(R.id.notification_title)
        private val timestamp: TextView = itemView.findViewById(R.id.notification_timestamp)

        fun bind(item: NotificationDto) {
            val displayText = if (item.title.isNotBlank()) {
                "${item.title}: ${item.message}"
            } else {
                item.message
            }
            title.text = displayText
            timestamp.text = item.createdAt?.take(10) ?: "Just now"
            itemView.setOnClickListener { onClick(item) }
        }
    }
}
