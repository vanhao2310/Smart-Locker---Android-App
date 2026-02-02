package com.hust.smart_locker.ui.profile

import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.annotation.RequiresApi
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import com.google.android.material.button.MaterialButton
import com.hust.smart_locker.databinding.FragmentProfileBinding
import com.hust.smart_locker.ui.authentication.AuthActivity
import dagger.hilt.android.AndroidEntryPoint
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter


@AndroidEntryPoint
class ProfileFragment : Fragment() {

    private val viewModel: ProfileViewModel by viewModels()

    private lateinit var binding: FragmentProfileBinding

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        binding = FragmentProfileBinding.inflate(layoutInflater)
        return binding.root
    }

    @RequiresApi(Build.VERSION_CODES.O)
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        observeUserInfo()
        observeLogout()
        observeCard()
        observeCardRegistrationRequest()
        observeCardError()
        observeLockCardResult()
        observeLoading()
        setupLogoutButton()
        setupRequestCardButton()
        setupLockCardButton()
        setupRefresh()

    }

    private fun setupLogoutButton() {
        binding.btnLogout.setOnClickListener {
            viewModel.logout()
        }
    }

    private fun setupRequestCardButton() {
        binding.btnRequestCard.setOnClickListener {
            viewModel.registerCard()
        }
    }

    private fun setupLockCardButton() {
        binding.btnLockCard.setOnClickListener {
            val currentCard = viewModel.card.value
            if (currentCard != null) {
                // Toggle lock status
                val newLockStatus = !(currentCard.isLocked ?: false)
                viewModel.lockCard(newLockStatus)
            }
        }
    }

    private fun setupRefresh() {
        binding.swipeRefreshLayout.setOnRefreshListener {
            viewModel.refresh()
        }
    }

    private fun observeLoading() {
        viewModel.isLoadingCard.observe(viewLifecycleOwner) { loading ->
            binding.swipeRefreshLayout.isRefreshing = loading
        }
    }

    private fun observeUserInfo() {
        viewModel.userLiveData.observe(viewLifecycleOwner) { user ->
            // Kiểm tra null để tránh crash khi user bị xóa (ví dụ: khi logout)
            if (user != null) {
                binding.tvUserName.text = user.username
                binding.tvFullName.text = user.fullName
                binding.tvEmail.text = user.email
                if (user.fullName.isNotEmpty()) {
                    binding.tvAvatarInitial.text = user.fullName[0].toString()
                }
            }
        }
    }

    private fun observeLogout() {
        viewModel.logoutResult.observe(viewLifecycleOwner) { success ->
            if (success) {
                // Chuyển về màn hình đăng nhập
                val intent = Intent(requireContext(), AuthActivity::class.java)
                intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                startActivity(intent)
                requireActivity().finish()
            }
        }
    }

    @RequiresApi(Build.VERSION_CODES.O)
    private fun observeCard() {
        viewModel.card.observe(viewLifecycleOwner) { card ->
            if (card != null) {
                // User has a card - show card view
                binding.cardView.visibility = View.VISIBLE
                binding.layoutNoCard.visibility = View.GONE

                // Set card data
                binding.tvCardId.text = card.cardId
                binding.tvCardUserName.text = viewModel.userLiveData.value?.fullName ?: ""
                binding.tvCardIssueDate.text = formatDate(card.issueDate)
                binding.tvCardExpiryDate.text = formatDate(card.expiryDate)
                binding.tvCardStatus.text = when (card.status) {
                    "ACTIVE" -> "Đang hoạt động"
                    "INACTIVE" -> "Không hoạt động"
                    else -> card.status
                }
                
                // Update lock button based on isLocked status
                val isLocked = card.isLocked ?: false
                val lockButton = binding.btnLockCard as MaterialButton
                if (isLocked) {
                    lockButton.text = "Mở khóa thẻ"
                    lockButton.setIcon(requireContext().getDrawable(com.hust.smart_locker.R.drawable.ic_lock_open))
                    lockButton.backgroundTintList = requireContext().getColorStateList(com.hust.smart_locker.R.color.green_600)
                } else {
                    lockButton.text = "Khóa thẻ"
                    lockButton.setIcon(requireContext().getDrawable(com.hust.smart_locker.R.drawable.ic_lock))
                    lockButton.backgroundTintList = requireContext().getColorStateList(com.hust.smart_locker.R.color.primary_red_600)
                }
            } else {
                // User doesn't have a card - show no card message
                binding.cardView.visibility = View.GONE
                binding.layoutNoCard.visibility = View.VISIBLE
            }
        }
    }

    private fun observeCardRegistrationRequest() {
        viewModel.cardRegistrationRequest.observe(viewLifecycleOwner) { request ->
            if (request != null) {
                binding.layoutRequestStatus.visibility = View.VISIBLE
                val statusText = when (request.processStatus) {
                    "REQUEST" -> {
                        binding.btnRequestCard.isEnabled = false
                        "Đang chờ xử lý yêu cầu mở thẻ"
                    }
                    "APPROVED" -> {
                        binding.btnRequestCard.isEnabled = true
                        "Yêu cầu đã được chấp nhận"
                    }
                    "REJECTED" -> {
                        binding.btnRequestCard.isEnabled = true
                        "Yêu cầu đã bị từ chối"
                    }
                    else -> {
                        binding.btnRequestCard.isEnabled = true
                        "Trạng thái: ${request.processStatus}"
                    }
                }
                binding.tvRequestStatus.text = statusText
            } else {
                binding.layoutRequestStatus.visibility = View.GONE
                binding.btnRequestCard.isEnabled = true
            }
        }
    }

    private fun observeCardError() {
        viewModel.cardError.observe(viewLifecycleOwner) { error ->
            if (error != null) {
                // Show error message with longer duration for better visibility
                Toast.makeText(requireContext(), error, Toast.LENGTH_LONG).show()
            }
        }
    }

    private fun observeLockCardResult() {
        viewModel.lockCardResult.observe(viewLifecycleOwner) { result ->
            result.onSuccess { card ->
                val message = if (card.isLocked == true) {
                    "Đã khóa thẻ thành công"
                } else {
                    "Đã mở khóa thẻ thành công"
                }
                Toast.makeText(requireContext(), message, Toast.LENGTH_SHORT).show()
            }.onFailure { e ->
                // Error is already handled by observeCardError
            }
        }
    }

    @RequiresApi(Build.VERSION_CODES.O)
    private fun formatDate(isoDate: String): String {
        return try {
            val instant = Instant.parse(isoDate)
            val vnZone = ZoneId.of("Asia/Ho_Chi_Minh")
            val dateTime = instant.atZone(vnZone)
            dateTime.format(DateTimeFormatter.ofPattern("dd/MM/yyyy"))
        } catch (e: Exception) {
            isoDate
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
    }


}