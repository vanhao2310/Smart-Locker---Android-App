package com.hust.smart_locker.ui.adapter

import android.os.Build
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.annotation.RequiresApi
import androidx.recyclerview.widget.RecyclerView
import com.hust.smart_locker.R
import com.hust.smart_locker.data.models.History
import com.hust.smart_locker.databinding.ItemHistoryBinding
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter

class HistoryAdapter(
    private var histories: List<History>
): RecyclerView.Adapter<HistoryAdapter.HistoryViewHolder>() {

    private var displayList: List<History> = histories

    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): HistoryViewHolder {
        val inflater = LayoutInflater.from(parent.context)
        val binding = ItemHistoryBinding.inflate(inflater, parent, false)
        return HistoryViewHolder(binding)
    }

    @RequiresApi(Build.VERSION_CODES.O)
    override fun onBindViewHolder(
        holder: HistoryAdapter.HistoryViewHolder,
        position: Int
    ) {
        holder.bind(displayList[position])
    }

    override fun getItemCount(): Int = displayList.size

    fun updateData(newHistories: List<History>) {
        histories = newHistories
        displayList = newHistories
        notifyDataSetChanged()
    }

    fun filter(type: String) {
        displayList = when (type) {
            "BORROW" -> histories.filter { it.action == "BORROW" }
            "RETURN" -> histories.filter { it.action == "RETURN" }
            "OPEN" -> histories.filter { it.action == "OPEN" }
            else -> histories
        }
        notifyDataSetChanged()
    }


    inner class HistoryViewHolder(
        private val binding: ItemHistoryBinding
    ): RecyclerView.ViewHolder(binding.root) {
        @RequiresApi(Build.VERSION_CODES.O)
        fun bind(history: History) {
            binding.tvLockerNumber.text = "Tủ: " + history.lockerId.takeLast(2)
            binding.tvTime.text = getTimeFromIso(history.time)
            binding.tvDate.text = getDateFromIso(history.time)
            binding.badgeAction.text = history.action
            
            // Set action icon and badge background
            if (history.action == "BORROW") {
                binding.ivActionIcon.setImageResource(R.drawable.ic_lock_open)
                binding.badgeAction.setBackgroundResource(R.drawable.bg_badge_action_borrow)
            } else if (history.action == "RETURN") {
                binding.ivActionIcon.setImageResource(R.drawable.ic_lock)
                binding.badgeAction.setBackgroundResource(R.drawable.bg_badge_action_return)
            } else {
                binding.ivActionIcon.setImageResource(R.drawable.ic_lock_open)
                binding.badgeAction.setBackgroundResource(R.drawable.bg_badge_action_unlock)
            }
            
            // Set method icon and text
            when (history.method) {
                "MOBILE_APP" -> {
                    binding.ivMethodIcon.setImageResource(R.drawable.ic_mobile)
                    binding.tvMethod.text = "Mobile"
                }
                "RFID_CARD" -> {
                    binding.ivMethodIcon.setImageResource(R.drawable.ic_card)
                    binding.tvMethod.text = "Rfid Card"
                }
                "ADMIN" -> {
                    binding.ivMethodIcon.setImageResource(R.drawable.ic_admin)
                    binding.tvMethod.text = "Admin"
                }
                else -> {
                    // Default fallback
                    binding.ivMethodIcon.setImageResource(R.drawable.ic_mobile)
                    binding.tvMethod.text = "Mobile"
                }
            }
        }


        @RequiresApi(Build.VERSION_CODES.O)
        private fun getDateFromIso(isoTime: String): String {
            return try {
                val instant = Instant.parse(isoTime)
                val vnZone = ZoneId.of("Asia/Ho_Chi_Minh")
                val dateTime = instant.atZone(vnZone)
                dateTime.format(DateTimeFormatter.ofPattern("dd/MM/yyyy"))
            } catch (e: Exception) {
                "--/--/----"
            }
        }

        @RequiresApi(Build.VERSION_CODES.O)
        private fun getTimeFromIso(isoTime: String): String {
            return try {
                val instant = Instant.parse(isoTime)
                val vnZone = ZoneId.of("Asia/Ho_Chi_Minh")
                val dateTime = instant.atZone(vnZone)
                dateTime.format(DateTimeFormatter.ofPattern("HH:mm"))
            } catch (e: Exception) {
                "--:--"
            }
        }
    }

}