package com.hust.smart_locker.ui.notification

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.recyclerview.widget.LinearLayoutManager
import com.hust.smart_locker.R
import com.hust.smart_locker.databinding.FragmentNotificationBinding
import com.hust.smart_locker.ui.adapter.NotificationAdapter
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class NotificationFragment : Fragment() {

    private val viewModel: NotificationViewModel by viewModels()
    private lateinit var binding: FragmentNotificationBinding
    private lateinit var notificationAdapter: NotificationAdapter


    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        binding = FragmentNotificationBinding.inflate(layoutInflater)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        observeUserInfo()
        setUpRecyclerView()
        observeNotifications()
        observeLoading()

        binding.btnFilterAll.setOnClickListener {
            notificationAdapter.filter(true)
        }
        binding.btnFilterUnread.setOnClickListener {
            notificationAdapter.filter(false)
        }
        binding.swipeRefreshLayout.setOnRefreshListener {
            viewModel.refresh()
        }
    }

    private fun observeLoading() {
        viewModel.isLoading.observe(viewLifecycleOwner) {
            binding.swipeRefreshLayout.isRefreshing = false
        }
    }

    private fun observeUserInfo() {
        viewModel.userLiveData.observe(viewLifecycleOwner) {}
    }

    private fun observeNotifications() {
        viewModel.notificationsLiveData.observe(viewLifecycleOwner) { notifications ->
            notificationAdapter.updateData(notifications)
        }
    }

    private fun setUpRecyclerView() {
        notificationAdapter = NotificationAdapter(emptyList()) { notification ->
            viewModel.updateNotificationStatus(notification.id, true)
        }

        binding.rvNotifications.apply {
            layoutManager = LinearLayoutManager(requireContext())
            adapter = notificationAdapter
        }
    }
}