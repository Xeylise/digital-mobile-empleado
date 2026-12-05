package com.example.homework1.ui.fragments

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import coil.decode.SvgDecoder
import coil.load
import com.example.homework1.R
import com.example.homework1.databinding.FragmentLoginBinding
import com.example.homework1.ui.viewmodel.EmployeeViewModel
import kotlinx.coroutines.launch

class LoginFragment : Fragment() {

    private var _binding: FragmentLoginBinding? = null
    private val binding get() = _binding!!
    private val viewModel: EmployeeViewModel by activityViewModels()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentLoginBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.logo.load("file:///android_asset/img/logo.svg") {
            decoderFactory(SvgDecoder.Factory())
        }

        binding.btnTwitch.load("file:///android_asset/img/twitch.svg") {
            decoderFactory(SvgDecoder.Factory())
        }
        binding.btnGmail.load("file:///android_asset/img/gmail.svg") {
            decoderFactory(SvgDecoder.Factory())
        }
        binding.btnSteam.load("file:///android_asset/img/steam.svg") {
            decoderFactory(SvgDecoder.Factory())
        }
        binding.btnTelegram.load("file:///android_asset/img/telegram.svg") {
            decoderFactory(SvgDecoder.Factory())
        }

        binding.loginButton.setOnClickListener {
            val email = binding.emailEditText.text?.toString()?.trim().orEmpty()
            val password = binding.passwordEditText.text?.toString().orEmpty()

            if (email.isBlank() || password.isBlank()) {
                Toast.makeText(requireContext(), "Ingresa correo y contraseña de operador", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            viewLifecycleOwner.lifecycleScope.launch {
                val (ok, errMsg) = viewModel.loginEmployee(email, password)
                if (ok) {
                    findNavController().navigate(R.id.action_loginFragment_to_validatingFragment)
                } else {
                    Toast.makeText(requireContext(), errMsg.ifBlank { "Credenciales inválidas" }, Toast.LENGTH_LONG).show()
                }
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
