package com.hust.smart_locker.ui.authentication

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.R
import androidx.navigation.fragment.findNavController
import com.hust.smart_locker.databinding.ActivityAuthBinding
import com.hust.smart_locker.databinding.FragmentLoginBinding
import com.hust.smart_locker.ui.main.MainActivity
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class LoginFragment : Fragment() {

    private val viewModel: AuthenticationViewModel by viewModels()
    private lateinit var binding: FragmentLoginBinding



    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        binding = FragmentLoginBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {

        binding.btnLogin.setOnClickListener {
            binding.progressBar.visibility = View.VISIBLE
            val userName = binding.etUsername.text.toString()
            val password = binding.etPassword.text.toString()
            viewModel.login(userName, password)
        }

        observeLogin()
        observeLoading()

        super.onViewCreated(view, savedInstanceState)
    }

    private fun observeLoading() {
        viewModel.isLoading.observe(viewLifecycleOwner) { loading ->
            binding.progressBar.visibility = if (loading) View.VISIBLE else View.GONE
        }
    }

    private fun observeLogin() {
        viewModel.loginResult.observe(viewLifecycleOwner) { result ->
            result.onSuccess {
                Toast.makeText(context, "Welcome ${it.fullName}", Toast.LENGTH_SHORT).show()
                val intent = Intent(requireContext(), MainActivity::class.java)
                startActivity(intent)
                requireActivity().finish()
            }.onFailure { e ->
                Toast.makeText(context, e.message ?: "Đăng nhập lỗi", Toast.LENGTH_SHORT).show()
                //cập nhật trạng thái lỗi lên màn hình
                val msg = e.message
                binding.tvLoginStatus.text = msg
                binding.tvLoginStatus.visibility = View.VISIBLE
                binding.progressBar.visibility = View.GONE
            }

        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
    }
}