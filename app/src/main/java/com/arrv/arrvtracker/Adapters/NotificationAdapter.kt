package com.arrv.arrvtracker.Adapters

import android.graphics.Typeface
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.arrv.arrvtracker.Models.NotificationItem
import com.arrv.arrvtracker.R
import com.arrv.arrvtracker.databinding.ItemNotificationBinding

class NotificationAdapter(
    private val items: MutableList<NotificationItem>,
    private val onNotificationClick: (NotificationItem) -> Unit
) : RecyclerView.Adapter<NotificationAdapter.NotificationViewHolder>() {

    inner class NotificationViewHolder(
        val binding: ItemNotificationBinding
    ) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): NotificationViewHolder {

        val binding = ItemNotificationBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )

        return NotificationViewHolder(binding)
    }

    override fun onBindViewHolder(
        holder: NotificationViewHolder,
        position: Int
    ) {
        val item = items[position]
        val binding = holder.binding
        val isUnread = !item.isRead

        binding.txtNotificationTitle.text = item.title.orEmpty()
        binding.txtNotificationBody.text = item.body.orEmpty()
        binding.txtNotificationTime.text = item.timeAgo.orEmpty()

        binding.notificationContainer.setBackgroundResource(
            if (isUnread) R.color.notification_unread_bg
            else R.color.notification_read_bg
        )

        binding.viewUnread.visibility =
            if (isUnread) View.VISIBLE else View.GONE

        binding.txtNotificationTitle.setTextColor(
            holder.itemView.context.getColor(
                if (isUnread) R.color.notification_unread_text
                else R.color.notification_read_text
            )
        )

        binding.txtNotificationTitle.setTypeface(
            null,
            if (isUnread) Typeface.BOLD else Typeface.NORMAL
        )

        binding.root.setOnClickListener {
            onNotificationClick(item)
        }
    }

    override fun getItemCount(): Int = items.size

    fun updateList(newItems: List<NotificationItem>) {
        items.clear()
        items.addAll(newItems)
        notifyDataSetChanged()
    }

    // Update one notification after successful API response
    fun markAsRead(notificationId: Int) {
        val index = items.indexOfFirst { it.id == notificationId }

        if (index != -1) {
            items[index] = items[index].copy(isRead = true)
            notifyItemChanged(index)
        }
    }

    // Update all notifications after successful API response
    fun markAllAsRead() {
        items.indices.forEach { index ->
            items[index] = items[index].copy(isRead = true)
        }

        notifyDataSetChanged()
    }
}