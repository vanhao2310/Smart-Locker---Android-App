package com.hust.smart_locker.ui.home

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.fragment.app.viewModels
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.snackbar.Snackbar
import com.hust.smart_locker.R
import com.hust.smart_locker.databinding.FragmentHomeBinding
import com.hust.smart_locker.ui.adapter.LockerAdapter
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class HomeFragment : Fragment() {

    private val viewModel: HomeViewModel by activityViewModels()
    private lateinit var binding: FragmentHomeBinding
    private lateinit var lockerAdapter: LockerAdapter


    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        // Inflate the layout for this fragment
        binding = FragmentHomeBinding.inflate(layoutInflater)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        observeUserInfo()
        setupRecyclerView()
        observeLockers()

        binding.btnRefresh.setOnClickListener {
            viewModel.refresh()
        }
        binding.swipeRefreshLayout.setOnRefreshListener {
            viewModel.refresh()
        }

        observerEmptyLocker()
        observerUsingLocker()
        observerErrorLocker()
        observeLoading()
        observeActionMessage()

    }

    private fun setupRecyclerView() {
        lockerAdapter = LockerAdapter(emptyList()) { locker ->
            val dialog = DialogLockerDetail()
            val bundle = Bundle()
            bundle.putParcelable("locker", locker)
            dialog.arguments = bundle
            dialog.show(parentFragmentManager, "DialogLockerDetail")
        }

        binding.rvLockers.apply {
            layoutManager = GridLayoutManager(requireContext(), 3)
            adapter = lockerAdapter
        }
    }

    private fun observeLoading() {
        viewModel.isLoading.observe(viewLifecycleOwner) { loading ->
            binding.swipeRefreshLayout.isRefreshing = loading
        }
    }

    private fun observeLockers() {
        viewModel.lockersLiveData.observe(viewLifecycleOwner) { lockers ->
            lockerAdapter.updateData(lockers)
            binding.tvLockerCount.text = "${lockers.size}"
        }

    }

    private fun observeUserInfo() {
        viewModel.userLiveData.observe(viewLifecycleOwner) { user ->
            binding.tvGreeting.text = user?.fullName ?: "User"
        }
    }

    private fun observerUsingLocker() {
        viewModel.usingCount.observe(viewLifecycleOwner) { count ->
            binding.cardUsing.tvStatCount.text = count.toString()
        }
    }

    private fun observerEmptyLocker() {
        viewModel.emptyCount.observe(viewLifecycleOwner) { count ->
            binding.cardEmpty.tvStatCount.text = count.toString()
        }
    }

    private fun observerErrorLocker() {
        viewModel.errorCount.observe(viewLifecycleOwner) { count ->
            binding.cardError.tvStatCount.text = count.toString()
        }
    }

    private fun observeActionMessage() {
        viewModel.actionMessage.observe(viewLifecycleOwner) { message ->
            if (message.isNotEmpty()) {
                Toast.makeText(requireContext(), message, Toast.LENGTH_SHORT).show()
                viewModel.clearActionMessage()
            }
        }
    }

}
