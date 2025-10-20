package com.hust.smart_locker.ui.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import com.hust.smart_locker.R
import com.hust.smart_locker.data.models.Locker
import com.hust.smart_locker.databinding.ItemLockerBinding

class LockerAdapter(
    private var lockers: List<Locker>,
    private val onItemClick: (Locker) -> Unit
) : RecyclerView.Adapter<LockerAdapter.LockerViewHolder>() {

    inner class LockerViewHolder(private val binding: ItemLockerBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(locker: Locker) {
            binding.tvLockerNumber.text = locker.id.takeLast(2)
            binding.tvLockerLocation.text = locker.location

            if (locker.connectionStatus.uppercase() == "CONNECTED") {
                if (locker.status.uppercase() == "FREE") {
                        binding.tvLockerStatus.text = "Trống"
                        binding.tvLockerStatus.setTextColor(
                            ContextCompat.getColor(binding.root.context, R.color.status_empty_text)
                        )
                        binding.ivLockerIcon.setImageResource(R.drawable.ic_lock_open)
                        binding.viewLockerIconBg.setBackgroundResource(R.drawable.circle_status_empty)
                        binding.layoutLockerContent.setBackgroundResource(R.drawable.gradient_locker_empty)
                } else {
                        binding.tvLockerStatus.text = "Đang dùng"
                        binding.tvLockerStatus.setTextColor(
                            ContextCompat.getColor(
                                binding.root.context,
                                R.color.status_occupied_text
                            )
                        )
                        binding.ivLockerIcon.setImageResource(R.drawable.ic_lock)
                        binding.viewLockerIconBg.setBackgroundResource(R.drawable.circle_status_occupied)
                        binding.layoutLockerContent.setBackgroundResource(R.drawable.gradient_locker_occupied)
                }
            } else {
                binding.tvLockerStatus.text = "Lỗi"
                binding.tvLockerStatus.setTextColor(
                    ContextCompat.getColor(binding.root.context, R.color.status_error_text)
                )
                binding.ivLockerIcon.setImageResource(R.drawable.ic_lock)
                binding.viewLockerIconBg.setBackgroundResource(R.drawable.circle_status_error)
                binding.layoutLockerContent.setBackgroundResource(R.drawable.gradient_stat_card_error)
            }

            // Xử lý click
            binding.cardLocker.setOnClickListener {
                onItemClick(locker)
            }
        }
    }

    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): LockerViewHolder {
        val inflater = LayoutInflater.from(parent.context)
        val binding = ItemLockerBinding.inflate(inflater, parent, false)
        return LockerViewHolder(binding)
    }

    override fun onBindViewHolder(
        holder: LockerViewHolder,
        position: Int
    ) {
        holder.bind(lockers[position])
    }

    override fun getItemCount(): Int = lockers.size

    fun updateData(newLockers: List<Locker>) {
        lockers = newLockers
        notifyDataSetChanged()
    }
}