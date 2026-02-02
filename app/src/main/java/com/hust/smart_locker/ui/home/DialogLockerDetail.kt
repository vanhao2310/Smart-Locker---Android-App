package com.hust.smart_locker.ui.home

import android.app.Dialog
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.os.Bundle
import android.view.View
import android.view.ViewGroup
import android.view.Window
import android.widget.Toast
import androidx.fragment.app.DialogFragment
import androidx.fragment.app.activityViewModels
import com.hust.smart_locker.R
import com.hust.smart_locker.data.models.Locker
import com.hust.smart_locker.databinding.DialogLockerDetailBinding
import dagger.hilt.android.AndroidEntryPoint
import androidx.core.graphics.drawable.toDrawable

@AndroidEntryPoint
class DialogLockerDetail : DialogFragment() {
    private lateinit var binding: DialogLockerDetailBinding
    private val viewModel: HomeViewModel by activityViewModels()

    override fun onCreateDialog(savedInstanceState: Bundle?): Dialog {
        val dialog = Dialog(requireContext())
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE)
        binding = DialogLockerDetailBinding.inflate(layoutInflater)
        dialog.setContentView(binding.root)
        dialog.window?.setBackgroundDrawable(Color.TRANSPARENT.toDrawable())
        dialog.window?.setLayout(
            ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.WRAP_CONTENT
        )
        val locker = arguments?.getParcelable<Locker>("locker")
        locker?.let { setupUI(it) }

        binding.btnClose.setOnClickListener { dismiss() }
        binding.btnCancelText.setOnClickListener { dismiss() }


        return dialog
    }

    private fun setupUI(locker: Locker) {
        binding.tvDialogTitle.text = "Tủ #${locker.id.takeLast(3)}"
        binding.tvLockerLocation.text = locker.location

        if (locker.connectionStatus.uppercase() == "CONNECTED") {
            when (locker.status.uppercase()) {
                "FREE" -> setupFreeLocker(locker)
                "IN_USE" -> setupInUseLocker(locker)
                else -> setupErrorLocker(locker)
            }
        } else {
            setupErrorLocker(locker)
        }
    }

    private fun setupErrorLocker(locker: Locker) {
        binding.badgeStatus.text = "Lỗi"
        binding.badgeStatusContainer.setBackgroundResource(R.drawable.bg_badge_status_error)
        binding.statusIndicator.setBackgroundResource(R.drawable.circle_status_error)

        // Hiển thị cảnh báo
        binding.errorMessageContainer.visibility = View.VISIBLE
        binding.tvErrorMessage.text = "Tủ đang gặp sự cố kỹ thuật. Vui lòng liên hệ bộ phận hỗ trợ."

        // Hiển thị nút disabled
        binding.btnDisabled.visibility = View.VISIBLE

        // Ẩn nút khác
        binding.btnPrimaryAction.visibility = View.GONE
        binding.secondaryButtonsRow.visibility = View.GONE
    }

    private fun setupInUseLocker(locker: Locker) {
        binding.badgeStatus.text = "Đang sử dụng"
        binding.badgeStatusContainer.setBackgroundResource(R.drawable.bg_badge_status_occupied)
        binding.statusIndicator.setBackgroundResource(R.drawable.circle_status_occupied)
        binding.borrowTimeContainer.visibility = View.VISIBLE

        viewModel.userLiveData.observe(this) { user ->
            if (user.id == locker.userUse) {
                binding.userInfoContainer.visibility = View.VISIBLE
                binding.secondaryButtonsRow.visibility = View.VISIBLE
                binding.btnDisabled.visibility = View.GONE

                binding.btnReturn.setOnClickListener {
                    viewModel.returnLocker(locker)
                    dismiss()
                }
                binding.btnUnlock.setOnClickListener {
                    viewModel.openLocker(locker)
                    dismiss()
                }
            } else {
                binding.secondaryButtonsRow.visibility = View.GONE
                binding.userInfoContainer.visibility = View.GONE
            }
        }

        // Ẩn hành động
        binding.btnPrimaryAction.visibility = View.GONE
        binding.errorMessageContainer.visibility = View.GONE
    }

    private fun setupFreeLocker(locker: Locker) {
        binding.badgeStatus.text = "Sẵn sàng"
        binding.badgeStatusContainer.setBackgroundResource(R.drawable.bg_badge_status_empty)
        binding.statusIndicator.setBackgroundResource(R.drawable.circle_status_empty)

        // Hiển thị nút mượn
        binding.btnPrimaryAction.visibility = View.VISIBLE
        binding.btnPrimaryAction.text = "Mượn tủ"
        binding.btnPrimaryAction.setOnClickListener {
            viewModel.borrowLocker(locker)
            dismiss()
        }

        // Ẩn các phần khác
        binding.secondaryButtonsRow.visibility = View.GONE
        binding.btnDisabled.visibility = View.GONE
        binding.errorMessageContainer.visibility = View.GONE
    }
}