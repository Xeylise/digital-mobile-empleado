package com.example.homework1.ui.fragments

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import coil.decode.SvgDecoder
import coil.load
import com.example.homework1.R
import com.example.homework1.databinding.FragmentValidatingBinding
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

class ValidatingFragment : Fragment() {

    private var _binding: FragmentValidatingBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentValidatingBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.logo.load("file:///android_asset/img/logo.svg") {
            decoderFactory(SvgDecoder.Factory())
        }

        lifecycleScope.launch {
            delay(2500)
            findNavController().navigate(R.id.action_validatingFragment_to_otpFragment)
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}