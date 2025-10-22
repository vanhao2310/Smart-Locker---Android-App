package com.hust.smart_locker.ui.history

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.recyclerview.widget.LinearLayoutManager
import com.hust.smart_locker.R
import com.hust.smart_locker.databinding.FragmentHistoryBinding
import com.hust.smart_locker.ui.adapter.HistoryAdapter
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class HistoryFragment : Fragment() {
    private val viewModel: HistoryViewModel by viewModels()
    private lateinit var binding: FragmentHistoryBinding
    private lateinit var historyAdapter: HistoryAdapter


    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        binding = FragmentHistoryBinding.inflate(layoutInflater)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        observerUserInfo()
        setUpRecyclerView()
        observeHistories()
        observeLoading()

        binding.btnFilterAll.setOnClickListener {
            historyAdapter.filter("ALL")
        }

        binding.btnFilterBorrow.setOnClickListener {
            historyAdapter.filter("BORROW")
        }
        binding.btnFilterReturn.setOnClickListener {
            historyAdapter.filter("RETURN")
        }
        binding.btnFilterUnlock.setOnClickListener {
            historyAdapter.filter("OPEN")
        }

        binding.swipeRefreshLayout.setOnRefreshListener {
            viewModel.refresh()
        }
    }

    private fun observeHistories() {
        viewModel.historiesLiveData.observe(viewLifecycleOwner) { histories ->
            historyAdapter.updateData(histories)
        }
    }

    private fun setUpRecyclerView() {
        historyAdapter = HistoryAdapter(emptyList())

        binding.rvHistory.apply {
            layoutManager = LinearLayoutManager(requireContext())
            adapter = historyAdapter
        }
    }

    private fun observerUserInfo() {
        viewModel.userLiveData.observe(viewLifecycleOwner){}
    }

    private fun observeLoading() {
        viewModel.isLoading.observe(viewLifecycleOwner) {
            binding.swipeRefreshLayout.isRefreshing = false
        }
    }

}