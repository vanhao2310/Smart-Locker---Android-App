package com.hust.smart_locker.ui.profile

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.ViewModelProvider
import com.hust.smart_locker.databinding.FragmentProfileBinding
import dagger.hilt.android.AndroidEntryPoint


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

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        observeUserInfo()

    }

    private fun observeUserInfo() {
        viewModel.userLiveData.observe(viewLifecycleOwner) { user ->
            binding.tvUserName.text = user.username
            binding.tvFullName.text = user.fullName
            binding.tvEmail.text = user.email
            binding.tvAvatarInitial.text = user.fullName[0].toString()
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
    }


}