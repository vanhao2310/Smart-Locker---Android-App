package com.hust.smart_locker.ui.adapter

import android.os.Build
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.annotation.RequiresApi
import androidx.recyclerview.widget.RecyclerView
import com.hust.smart_locker.data.models.Notification
import com.hust.smart_locker.databinding.ItemNotificationBinding
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter

class NotificationAdapter(
    private var notifications: List<Notification>,
    private val onItemClick: (Notification) -> Unit
) : RecyclerView.Adapter<NotificationAdapter.NotificationViewHolder> () {

    private var displayList: List<Notification> = notifications

    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): NotificationViewHolder {
        val inflater = LayoutInflater.from(parent.context)
        val binding = ItemNotificationBinding.inflate(inflater, parent, false)
        return NotificationViewHolder(binding)
    }

    @RequiresApi(Build.VERSION_CODES.O)
    override fun onBindViewHolder(
        holder: NotificationViewHolder,
        position: Int
    ) {
        holder.bind(displayList[position])
    }

    override fun getItemCount(): Int = displayList.size

    fun updateData(newNotifications: List<Notification>) {
        notifications = newNotifications
        displayList = newNotifications
        notifyDataSetChanged()
    }

    fun filter(isRead: Boolean) {
        displayList = if (isRead) { //all
            notifications
        } else {    //chua doc
            notifications.filter { !it.isRead }
        }
        notifyDataSetChanged()
    }

    inner class NotificationViewHolder(
        private val binding: ItemNotificationBinding
    ) : RecyclerView.ViewHolder(binding.root) {
        @RequiresApi(Build.VERSION_CODES.O)
        fun bind(notification: Notification) {
            binding.tvNotificationTitle.text = notification.title
            binding.tvNotificationMessage.text = notification.content
            binding.tvTimestamp.text = formatDateTime(notification.time)

            binding.cardItem.setOnClickListener { onItemClick(notification) }

            if (notification.isRead) {
                binding.unreadDot.visibility = View.GONE
                binding.root.alpha = 0.65f
                binding.root.isClickable = false
            } else {
                binding.unreadDot.visibility = View.VISIBLE
                binding.root.alpha = 1f
                binding.root.isClickable = true
            }
        }

        @RequiresApi(Build.VERSION_CODES.O)
        fun formatDateTime(raw: String): String {
            val inputFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'")
            val outputFormatter = DateTimeFormatter.ofPattern("HH:mm - dd/MM/yyyy")

            val dateTime = LocalDateTime.parse(raw, inputFormatter)
            return dateTime.format(outputFormatter)
        }
    }
}
